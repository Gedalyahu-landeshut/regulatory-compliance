package com.genericsoftware.regplatform.core.config;

import com.genericsoftware.regplatform.core.tenant.TenantContext;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;
import java.util.logging.Logger;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;

/**
 * Hybrid routing datasource that supports both schema-based and database-based multi-tenancy.
 *
 * <p>
 * Routes database connections based on the current tenant context. Each tenant can have:
 *
 * <ul>
 * <li>Shared database with dedicated schema (efficient for many small tenants)
 * <li>Dedicated database (isolation for premium/large tenants)
 * </ul>
 *
 * <p>
 * Connection pools are automatically shared when tenants use the same database URL and credentials, optimizing resource
 * utilization.
 *
 * <p>
 * For each connection request:
 *
 * <ol>
 * <li>Retrieves current tenant ID from {@link TenantContext}
 * <li>Selects appropriate datasource (may be shared with other tenants)
 * <li>Executes {@code SET search_path TO tenant_schema} to isolate data
 * <li>Returns the configured connection
 * </ol>
 *
 * @since 2025-01-22
 */
@Slf4j
public class HybridRoutingDataSource implements DataSource {

    private final Map<String, HybridTenantProperties.TenantConnectionConfig> tenantConfigs;
    private final Map<String, DataSource> tenantDataSourceMap;
    private final DataSource defaultDataSource;

    /**
     * Creates a new hybrid routing datasource.
     *
     * @param tenantConfigs map of tenant ID to connection configuration
     * @param tenantDataSourceMap map of tenant ID to datasource (may be shared)
     * @param defaultDataSource fallback datasource for startup/non-tenant contexts
     */
    public HybridRoutingDataSource(Map<String, HybridTenantProperties.TenantConnectionConfig> tenantConfigs,
            Map<String, DataSource> tenantDataSourceMap, DataSource defaultDataSource) {
        this.tenantConfigs = tenantConfigs;
        this.tenantDataSourceMap = tenantDataSourceMap;
        this.defaultDataSource = defaultDataSource;
    }

    /**
     * Gets a database connection for the current tenant.
     *
     * <p>
     * If no tenant context is set (e.g., during application startup), returns a connection from the default datasource
     * without setting search_path.
     *
     * @return database connection with search_path configured for the current tenant
     * @throws SQLException if connection cannot be obtained or search_path cannot be set
     */
    @Override
    public Connection getConnection() throws SQLException {
        String tenantId = TenantContext.getTenantId();

        // Startup case: no tenant context set
        if (tenantId == null || tenantId.isBlank()) {
            log.debug("No tenant context, using default datasource");
            return defaultDataSource.getConnection();
        }

        // Get tenant configuration
        HybridTenantProperties.TenantConnectionConfig config = tenantConfigs.get(tenantId);
        if (config == null) {
            log.error("Tenant configuration not found: {}", tenantId);
            throw new SQLException("Tenant not configured: " + tenantId);
        }

        // Get datasource (may be shared with other tenants)
        DataSource ds = tenantDataSourceMap.get(tenantId);
        if (ds == null) {
            log.error("Datasource not found for tenant: {}", tenantId);
            throw new SQLException("Datasource not configured for tenant: " + tenantId);
        }

        // Get connection from pool
        Connection conn = ds.getConnection();

        // Set schema for tenant isolation
        try (Statement stmt = conn.createStatement()) {
            String schema = config.getSchema();
            stmt.execute("SET search_path TO " + schema);
            log.debug("Set search_path to '{}' for tenant '{}'", schema, tenantId);
        } catch (SQLException e) {
            // Clean up connection on failure
            try {
                conn.close();
            } catch (SQLException closeEx) {
                log.warn("Failed to close connection after search_path error", closeEx);
            }
            throw e;
        }

        return conn;
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        // Not supported - use getConnection() which derives credentials from tenant config
        throw new UnsupportedOperationException("getConnection(username, password) not supported in multi-tenant mode");
    }

    /**
     * Checks if a tenant is configured in this datasource.
     *
     * @param tenantId the tenant identifier to check
     * @return true if tenant is configured, false otherwise
     */
    public boolean isTenantConfigured(String tenantId) {
        return tenantConfigs.containsKey(tenantId);
    }

    /**
     * Gets the schema name for a specific tenant.
     *
     * @param tenantId the tenant identifier
     * @return the schema name, or null if tenant not configured
     */
    public String getTenantSchema(String tenantId) {
        HybridTenantProperties.TenantConnectionConfig config = tenantConfigs.get(tenantId);
        return config != null ? config.getSchema() : null;
    }

    @Override
    public PrintWriter getLogWriter() throws SQLException {
        return defaultDataSource.getLogWriter();
    }

    @Override
    public void setLogWriter(PrintWriter out) throws SQLException {
        defaultDataSource.setLogWriter(out);
    }

    @Override
    public void setLoginTimeout(int seconds) throws SQLException {
        defaultDataSource.setLoginTimeout(seconds);
    }

    @Override
    public int getLoginTimeout() throws SQLException {
        return defaultDataSource.getLoginTimeout();
    }

    @Override
    public Logger getParentLogger() {
        return Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (iface.isInstance(this)) {
            return iface.cast(this);
        }
        throw new SQLException(
                "DataSource of type " + getClass().getName() + " cannot be unwrapped as " + iface.getName());
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) {
        return iface.isInstance(this);
    }
}
