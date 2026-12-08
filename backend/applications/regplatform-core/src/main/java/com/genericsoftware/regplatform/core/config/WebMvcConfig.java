package com.genericsoftware.regplatform.core.config;

import com.genericsoftware.regplatform.core.tenant.TenantInterceptor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC configuration for multi-tenant request interceptors.
 *
 * <p>
 * Registers {@link TenantInterceptor} to extract tenant ID from JWT claims and populate thread-local tenant context for
 * database routing.
 *
 * <p>
 * <b>Interceptor Scope:</b> Applied to {@code /v1/**} API endpoints only. Excludes actuator, swagger, and other
 * non-tenant paths.
 *
 * <p>
 * <b>Conditional Activation:</b> Only enabled when {@code app.multi-tenant.enabled=true}. In single-tenant mode, this
 * configuration is not loaded.
 *
 * <p>
 * <b>Execution Order:</b>
 * 
 * <pre>
 * 1. Spring Security filters (JWT validation, authentication)
 * 2. TenantInterceptor.preHandle() (extract tenant, set context)
 * 3. Controller method execution
 * 4. TenantInterceptor.afterCompletion() (clear context)
 * </pre>
 *
 * @see TenantInterceptor
 * @see WebMvcConfigurer
 * @since 2.0
 */
@Slf4j
@Configuration
@ConditionalOnProperty(name = "app.multi-tenant.enabled", havingValue = "true")
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final TenantInterceptor tenantInterceptor;

    /**
     * Registers tenant interceptor for API endpoints.
     *
     * <p>
     * <b>Path Patterns:</b>
     * <ul>
     * <li><b>Included:</b> {@code /v1/**} - All versioned API endpoints</li>
     * <li><b>Excluded:</b> {@code /actuator/**} - Health checks, metrics</li>
     * <li><b>Excluded:</b> {@code /swagger-ui/**} - API documentation</li>
     * <li><b>Excluded:</b> {@code /v3/api-docs/**} - OpenAPI spec</li>
     * </ul>
     *
     * <p>
     * <b>Order:</b> Default order (0) ensures execution after security filters.
     *
     * @param registry the interceptor registry for adding interceptors
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        log.info("Registering TenantInterceptor for /v1/** API endpoints");

        registry.addInterceptor(tenantInterceptor).addPathPatterns("/v1/**").excludePathPatterns("/actuator/**",
                "/swagger-ui/**", "/v3/api-docs/**");
    }
}
