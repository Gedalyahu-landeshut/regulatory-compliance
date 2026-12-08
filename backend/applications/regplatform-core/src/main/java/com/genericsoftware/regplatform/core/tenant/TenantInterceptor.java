package com.genericsoftware.regplatform.core.tenant;

import com.genericsoftware.regplatform.core.config.HybridRoutingDataSource;
import com.genericsoftware.regplatform.core.config.ManagedPreviewProperties;
import com.genericsoftware.regplatform.core.exception.TenantNotFoundException;
import com.genericsoftware.regplatform.core.security.CustomJwtAuthenticationToken;
import com.genericsoftware.regplatform.core.security.KeycloakTokenValidator;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptor that extracts tenant ID from JWT claims and populates thread-local tenant context.
 *
 * <p>
 * Executes before controller methods to establish tenant context for schema-based routing. The interceptor is
 * registered via {@link com.genericsoftware.regplatform.core.config.WebMvcConfig} for all {@code /v1/**} API endpoints.
 *
 * <p>
 * <b>Request Lifecycle:</b>
 *
 * <pre>
 * 1. preHandle()  → Extract tenant_id from JWT, validate, set TenantContext
 * 2. Controller   → Business logic executes with tenant context
 * 3. Repository   → HybridRoutingDataSource sets search_path to tenant schema
 * 4. afterCompletion() → Clear TenantContext (guaranteed cleanup)
 * </pre>
 *
 * <p>
 * <b>Fail-Fast Validation:</b> Throws {@link TenantNotFoundException} if:
 *
 * <ul>
 * <li>Authentication is not {@link CustomJwtAuthenticationToken}
 * <li>JWT token missing {@code tenant_id} claim
 * <li>Tenant ID not configured in application YAML
 * </ul>
 *
 * <p>
 * <b>Thread Safety:</b> Uses {@link TenantContext} thread-local storage to isolate tenant context between concurrent
 * requests.
 *
 * @since 2.0
 * @see TenantContext
 * @see HybridRoutingDataSource
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "app.multi-tenant.enabled", havingValue = "true")
public class TenantInterceptor implements HandlerInterceptor {

    private static final String TENANT_CLAIM = "tenant_id";

    private final HybridRoutingDataSource routingDataSource;
    private final Optional<KeycloakTokenValidator> tokenValidator;
    private final String previewDefaultTenant;

    /**
     * Creates tenant interceptor with optional token introspection and the managed-preview default tenant.
     *
     * @param routingDataSource the hybrid routing datasource for tenant validation
     * @param tokenValidator optional Keycloak token validator (only present if introspection enabled)
     * @param previewProperties managed preview settings; their default tenant applies only in managed preview mode
     * ({@code PREVIEW_DB_MANAGED=true}) and only to tokens without a {@code tenant_id} claim
     */
    @Autowired
    public TenantInterceptor(HybridRoutingDataSource routingDataSource,
            @Autowired(required = false) KeycloakTokenValidator tokenValidator,
            @Autowired(required = false) ManagedPreviewProperties previewProperties) {
        this.routingDataSource = routingDataSource;
        this.tokenValidator = Optional.ofNullable(tokenValidator);
        this.previewDefaultTenant = previewProperties != null ? previewProperties.effectiveDefaultTenant() : null;

        if (previewDefaultTenant != null) {
            if (!routingDataSource.isTenantConfigured(previewDefaultTenant)) {
                throw new IllegalStateException(
                        "PREVIEW_DEFAULT_TENANT '" + previewDefaultTenant + "' is not a configured tenant");
            }
            log.warn("Managed preview: tokens without a '{}' claim use default tenant '{}'", TENANT_CLAIM,
                    previewDefaultTenant);
        }

        if (this.tokenValidator.isPresent()) {
            log.info("Token introspection enabled - sessions will be validated with Keycloak on every request");
        } else {
            log.info("Token introspection disabled - JWT expiration will be the only session validation");
        }
    }

    /**
     * Extracts tenant ID from JWT claims before controller execution.
     *
     * <p>
     * <b>Extraction Logic:</b>
     * <ol>
     * <li>Get {@link Authentication} from {@link SecurityContextHolder}</li>
     * <li>Verify authentication is {@link CustomJwtAuthenticationToken}</li>
     * <li><b>(Optional)</b> Validate token is still active on Keycloak server via introspection</li>
     * <li>Extract {@code tenant_id} claim from JWT</li>
     * <li>Validate tenant is configured in datasources</li>
     * <li>Set tenant context via {@link TenantContext#setTenantId(String)}</li>
     * </ol>
     *
     * <p>
     * <b>Validation Rules:</b>
     * <ul>
     * <li>Missing JWT authentication → 400 Bad Request</li>
     * <li><b>(Optional)</b> Inactive token on Keycloak → 401 Unauthorized (session terminated)</li>
     * <li>Missing tenant_id claim → 400 Bad Request</li>
     * <li>Unconfigured tenant ID → 400 Bad Request</li>
     * </ul>
     *
     * <p>
     * <b>Token Introspection:</b> When enabled via {@code app.security.token-introspection.enabled=true}, every request
     * validates the JWT token with Keycloak's introspection endpoint. This catches:
     * <ul>
     * <li>Sessions terminated by admin</li>
     * <li>User logged out from another device</li>
     * <li>Manually revoked tokens</li>
     * <li>Session expired on Keycloak server (before JWT exp)</li>
     * </ul>
     *
     * @param request current HTTP request
     * @param response current HTTP response
     * @param handler chosen handler to execute
     * @return true to continue processing, false to abort
     * @throws TenantNotFoundException if tenant resolution or validation fails
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Validate authentication type
        if (!(authentication instanceof CustomJwtAuthenticationToken jwtToken)) {
            log.error("Invalid authentication type: {}. Expected CustomJwtAuthenticationToken",
                    authentication != null ? authentication.getClass().getSimpleName() : "null");
            throw new TenantNotFoundException("exception.tenant.authentication.invalid",
                    authentication != null ? authentication.getClass().getSimpleName() : "null");
        }

        // Token introspection: Validate token is still active on Keycloak server
        if (tokenValidator.isPresent()) {
            String rawToken = tokenValidator.get().extractToken(request);

            if (rawToken != null && !tokenValidator.get().isTokenActive(rawToken)) {
                log.warn("Token introspection failed for user '{}' - session may have been terminated",
                        jwtToken.getUsername());
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"error\":\"Session expired or terminated\"}");
                response.setContentType("application/json");
                return false;
            }
        }

        // Extract tenant_id claim from JWT
        String tenantId = jwtToken.getToken().getClaimAsString(TENANT_CLAIM);
        if ((tenantId == null || tenantId.isBlank()) && previewDefaultTenant != null) {
            // Managed isolated preview only (synthetic data, one dedicated database).
            log.debug("No '{}' claim for user '{}'; using managed-preview default tenant '{}'", TENANT_CLAIM,
                    jwtToken.getUsername(), previewDefaultTenant);
            tenantId = previewDefaultTenant;
        }
        if (tenantId == null || tenantId.isBlank()) {
            log.error("Missing required JWT claim '{}' for user: {}", TENANT_CLAIM, jwtToken.getUsername());
            throw new TenantNotFoundException("exception.tenant.claim.missing", TENANT_CLAIM);
        }

        // Validate tenant is configured
        if (!routingDataSource.isTenantConfigured(tenantId)) {
            log.error("Tenant '{}' is not configured in datasources for user: {}", tenantId, jwtToken.getUsername());
            throw new TenantNotFoundException("exception.tenant.not.configured", tenantId);
        }

        // Set tenant context for current thread
        TenantContext.setTenantId(tenantId);
        log.debug("Resolved tenant '{}' for user '{}' from JWT claim", tenantId, jwtToken.getUsername());

        return true;
    }

    /**
     * Clears tenant context after request completion.
     *
     * <p>
     * <b>CRITICAL:</b> This method is guaranteed to execute even if controller throws exceptions, ensuring thread-local
     * storage cleanup and preventing:
     * <ul>
     * <li>Memory leaks in thread pools</li>
     * <li>Cross-request tenant contamination</li>
     * <li>Incorrect tenant routing in subsequent requests</li>
     * </ul>
     *
     * @param request current HTTP request
     * @param response current HTTP response
     * @param handler the handler that was executed
     * @param ex any exception thrown during handler execution (may be null)
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
            Exception ex) {

        TenantContext.clear();
    }
}
