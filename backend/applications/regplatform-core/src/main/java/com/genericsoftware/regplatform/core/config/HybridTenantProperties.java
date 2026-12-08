package com.genericsoftware.regplatform.core.config;

import com.zaxxer.hikari.HikariConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.Map;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for hybrid multi-tenant architecture.
 *
 * <p>
 * Supports both shared database (multiple schemas) and dedicated database (per-tenant) deployments. Connection pools
 * are automatically shared when tenants use the same database URL and credentials.
 *
 * <p>
 * Example configuration:
 *
 * <pre>
 * app:
 *   multi-tenant:
 *     enabled: true
 *     tenants:
 *       client1:
 *         url: jdbc:postgresql://localhost:5432/shared_db
 *         schema: tenant_client1
 *         username: shared_user
 *         password: shared_pass
 *       client2:
 *         url: jdbc:postgresql://localhost:5432/shared_db
 *         schema: tenant_client2
 *         username: shared_user
 *         password: shared_pass
 *       client3:
 *         url: jdbc:postgresql://other-host:5432/dedicated_db
 *         schema: public
 *         username: client3_user
 *         password: client3_pass
 * </pre>
 *
 * @since 2025-01-22
 */
@Data
@Validated
@ConfigurationProperties(prefix = "app.multi-tenant")
public class HybridTenantProperties {

    /** Whether multi-tenant mode is enabled. */
    private boolean enabled = false;

    /** Map of tenant ID to connection configuration. */
    @Valid
    @NotEmpty
    private Map<String, TenantConnectionConfig> tenants;

    /**
     * Connection configuration for a single tenant.
     *
     * <p>
     * Each tenant can have its own database URL, schema, and credentials. Tenants sharing the same URL and credentials
     * will automatically share a HikariCP connection pool.
     */
    @Data
    public static class TenantConnectionConfig {

        /** JDBC URL for this tenant's database. */
        @NotBlank
        private String url;

        /** PostgreSQL schema name for this tenant. */
        @NotBlank
        private String schema;

        /** Database username. */
        @NotBlank
        private String username;

        /** Database password. */
        @NotBlank
        private String password;

        /** JDBC driver class name. Defaults to PostgreSQL driver. */
        private String driverClassName = "org.postgresql.Driver";

        /** Optional company name for logging and display purposes. */
        private String company;

        /** Hikari-specific connection pool settings. */
        @Valid
        private HikariProperties hikari = new HikariProperties();
    }

    /**
     * HikariCP connection pool configuration.
     *
     * <p>
     * Provides reasonable defaults suitable for most production deployments.
     */
    @Data
    public static class HikariProperties {

        /** Maximum number of connections in the pool. */
        @Min(1)
        private int maximumPoolSize = 10;

        /** Minimum number of idle connections maintained in the pool. */
        @Min(0)
        private int minimumIdle = 5;

        /** Maximum time (ms) to wait for a connection from the pool. */
        @Min(1000)
        private long connectionTimeout = 30000;

        /** Maximum time (ms) a connection can sit idle in the pool. */
        @Min(10000)
        private long idleTimeout = 600000;

        /** Maximum lifetime (ms) of a connection in the pool. */
        @Min(30000)
        private long maxLifetime = 1800000;

        /** Name of the connection pool (for logging and JMX). */
        private String poolName;

        /**
         * Converts these properties to a HikariConfig object.
         *
         * @param poolName the name to assign to this pool
         * @return configured HikariConfig instance
         */
        public HikariConfig toHikariConfig(String poolName) {
            HikariConfig config = new HikariConfig();
            config.setMaximumPoolSize(maximumPoolSize);
            config.setMinimumIdle(minimumIdle);
            config.setConnectionTimeout(connectionTimeout);
            config.setIdleTimeout(idleTimeout);
            config.setMaxLifetime(maxLifetime);
            config.setPoolName(poolName != null && !poolName.isBlank() ? poolName : this.poolName);
            return config;
        }
    }
}
