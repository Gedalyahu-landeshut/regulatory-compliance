package com.genericsoftware.regplatform.core.tenant;

import lombok.extern.slf4j.Slf4j;

/**
 * Thread-local storage for current tenant ID in multi-tenant mode.
 *
 * <p>
 * Manages tenant context for database routing throughout the request lifecycle. Uses {@link InheritableThreadLocal} to
 * propagate tenant ID to child threads spawned during async operations.
 *
 * <p>
 * <b>Lifecycle:</b>
 * 
 * <pre>
 * 1. TenantInterceptor.preHandle()  → setTenantId("acme")
 * 2. Controller/Service/Repository  → getTenantId() returns "acme"
 * 3. TenantInterceptor.afterCompletion() → clear() (guaranteed in finally)
 * </pre>
 *
 * <p>
 * <b>Thread Safety:</b> Each thread has independent tenant context. Child threads inherit parent's tenant ID via
 * InheritableThreadLocal.
 *
 * @since 2.0
 */
@Slf4j
public final class TenantContext {

    /**
     * Thread-local storage for tenant ID. InheritableThreadLocal propagates value to @Async spawned threads.
     */
    private static final InheritableThreadLocal<String> CURRENT_TENANT = new InheritableThreadLocal<>();

    /**
     * Private constructor to prevent instantiation.
     */
    private TenantContext() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Sets the tenant ID for the current thread.
     *
     * <p>
     * Called by {@link com.genericsoftware.regplatform.core.tenant.TenantInterceptor} after extracting tenant from JWT
     * claims.
     *
     * @param tenantId the tenant identifier (must not be null)
     * @throws IllegalArgumentException if tenantId is null or blank
     */
    public static void setTenantId(String tenantId) {
        if (tenantId == null || tenantId.isBlank()) {
            throw new IllegalArgumentException("Tenant ID must not be null or blank");
        }
        CURRENT_TENANT.set(tenantId);
        log.debug("Tenant context set to: {}", tenantId);
    }

    /**
     * Gets the tenant ID for the current thread.
     *
     * <p>
     * Called by {@link com.genericsoftware.regplatform.core.config.MultiTenantRoutingDataSource} to determine which
     * database to route to.
     *
     * @return the current tenant ID, or null if not set
     */
    public static String getTenantId() {
        return CURRENT_TENANT.get();
    }

    /**
     * Clears the tenant context for the current thread.
     *
     * <p>
     * Called by {@link com.genericsoftware.regplatform.core.tenant.TenantInterceptor} in afterCompletion() to prevent
     * memory leaks and cross-request contamination.
     *
     * <p>
     * <b>CRITICAL:</b> Must be called in finally block to guarantee cleanup even if request processing throws
     * exceptions.
     */
    public static void clear() {
        String tenantId = CURRENT_TENANT.get();
        CURRENT_TENANT.remove();
        if (tenantId != null) {
            log.debug("Tenant context cleared for: {}", tenantId);
        }
    }
}
