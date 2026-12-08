package com.genericsoftware.regplatform.core.util;

import com.genericsoftware.regplatform.core.security.CustomJwtAuthenticationToken;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Centralized utility for accessing Spring Security context information.
 * <p>
 * Provides consistent, thread-safe access to authentication details across the application. Includes fallback
 * mechanisms for scenarios where security context may not be available (e.g., async processing, system operations).
 */
@Slf4j
public final class SecurityContextHelper {

    public static final String DEFAULT_SYSTEM_USER = "system";

    private SecurityContextHelper() {
        // Utility class - prevent instantiation
    }

    /**
     * Gets the current authenticated username with "system" as fallback.
     *
     * @return current username or "system" if no authentication context available
     */
    public static String getCurrentUsername() {
        return getCurrentUsernameOrDefault(DEFAULT_SYSTEM_USER);
    }

    /**
     * Gets the current authenticated username with custom fallback.
     *
     * @param defaultUser fallback username when no authentication context available
     * @return current username or provided default
     */
    public static String getCurrentUsernameOrDefault(String defaultUser) {
        Authentication authentication = getCurrentAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            if (username != null && !username.trim().isEmpty()) {
                log.debug("Retrieved username from authentication: {}", username);
                return username;
            }
        }
        log.debug("No authenticated user found, using default: {}", defaultUser);
        return defaultUser;
    }

    /**
     * Gets the current Spring Security Authentication object.
     * 
     * @return current Authentication or null if not available
     */
    public static Authentication getCurrentAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * Checks if the current context has an authenticated user.
     * 
     * @return true if user is authenticated, false otherwise
     */
    public static boolean isAuthenticated() {
        Authentication authentication = getCurrentAuthentication();
        return authentication != null && authentication.isAuthenticated();
    }

    /**
     * Checks if the current authenticated user has the specified role.
     * 
     * @param role the role to check (without ROLE_ prefix)
     * @return true if user has the role, false otherwise
     */
    public static boolean hasRole(String role) {
        Authentication authentication = getCurrentAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        String roleWithPrefix = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(roleWithPrefix));
    }

    /**
     * Gets the current username for audit logging purposes. Includes additional context information for system
     * operations.
     *
     * @param operationContext additional context for the operation (e.g., "bulk-import", "scheduled-task")
     * @return username with context or system identifier
     */
    public static String getCurrentUsernameForAudit(String operationContext) {
        String username = getCurrentUsername();
        if (DEFAULT_SYSTEM_USER.equals(username) && operationContext != null) {
            return operationContext + "-" + DEFAULT_SYSTEM_USER;
        }
        return username;
    }

    /**
     * Gets the current authenticated user's email from the JWT {@code email} claim.
     *
     * @return the current user's email, or {@code null} if not available (e.g. system operations, no email claim)
     */
    public static String getCurrentUserEmail() {
        Authentication authentication = getCurrentAuthentication();
        if (authentication instanceof CustomJwtAuthenticationToken jwtToken) {
            return jwtToken.getEmail();
        }
        return null;
    }

    /**
     * Gets the current tenant ID from JWT token for multi-tenant database routing.
     *
     * <p>
     * Extracts the {@code tenant_id} claim from the JWT token of the current authenticated user. Used by
     * {@link com.genericsoftware.regplatform.core.tenant.TenantInterceptor} and
     * {@link com.genericsoftware.regplatform.core.config.MultiTenantRoutingDataSource}.
     *
     * <p>
     * <b>Multi-Tenant Pattern:</b> Tenant resolution happens at request interception, not here. This method is
     * primarily for diagnostic/logging purposes.
     *
     * @return tenant ID from JWT claim, or null if not available
     * @since 2.0
     */
    public static String getCurrentTenantId() {
        Authentication authentication = getCurrentAuthentication();
        if (authentication instanceof CustomJwtAuthenticationToken jwtToken) {
            return jwtToken.getToken().getClaimAsString("tenant_id");
        }
        return null;
    }
}
