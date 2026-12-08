package com.genericsoftware.regplatform.core.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.annotation.PreDestroy;
import java.util.HashMap;
import java.util.Map;
import javax.sql.DataSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Spring configuration for hybrid multi-tenant architecture.
 *
 * <p>
 * Creates a single {@link HybridRoutingDataSource} that routes connections to tenant-specific schemas. Connection pools
 * are intelligently shared when multiple tenants use the same database URL and credentials, optimizing resource
 * utilization.
 *
 * <p>
 * Example: If 10 tenants share the same PostgreSQL instance with different schemas but same credentials, only 1
 * HikariCP pool is created and shared among all 10 tenants.
 *
 * <p>
 * Activated when {@code app.multi-tenant.enabled=true}.
 *
 * @since 2025-01-22
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(HybridTenantProperties.class)
@ConditionalOnProperty(name = "app.multi-tenant.enabled", havingValue = "true")
public class HybridMultiTenantConfig {

    private final HybridTenantProperties properties;

    /** Tracks created HikariCP pools for cleanup on shutdown. */
    private final Map<String, HikariDataSource> createdPools = new HashMap<>();

    /**
     * Creates the primary datasource bean with intelligent pool sharing.
     *
     * <p>
     * Pool sharing algorithm:
     *
     * <ol>
     * <li>Generate pool key from (url, username, password)
     * <li>Reuse existing pool if key matches (same database + credentials)
     * <li>Create new pool only if no match found
     * </ol>
     *
     * <p>
     * The default datasource is created from the first configured tenant for startup/bootstrap operations.
     *
     * @return configured HybridRoutingDataSource
     */
    @Bean
    @Primary
    public DataSource dataSource() {
        log.info("Initializing hybrid multi-tenant datasource");

        Map<String, DataSource> poolCache = new HashMap<>();
        Map<String, DataSource> tenantDataSourceMap = new HashMap<>();
        Map<String, HybridTenantProperties.TenantConnectionConfig> tenantConfigs = properties.getTenants();

        if (tenantConfigs == null || tenantConfigs.isEmpty()) {
            throw new IllegalStateException("Multi-tenant mode enabled but no tenants configured. "
                    + "Please configure app.multi-tenant.tenants in application.yaml");
        }

        tenantConfigs.forEach((tenantId, config) -> {
            // Generate pool key from database credentials
            String poolKey = createPoolKey(config.getUrl(), config.getUsername(), config.getPassword());

            // Reuse existing pool if credentials match, otherwise create new pool
            DataSource ds = poolCache.computeIfAbsent(poolKey, key -> createHikariDataSource(config, poolKey));

            tenantDataSourceMap.put(tenantId, ds);

            log.info("Tenant '{}' mapped to pool '{}' (schema: {}, company: {})", tenantId, poolKey, config.getSchema(),
                    config.getCompany() != null ? config.getCompany() : "N/A");
        });

        log.info("Created {} HikariCP pool(s) for {} tenant(s)", poolCache.size(), tenantConfigs.size());

        // Use first tenant as default datasource for startup/bootstrap
        String firstTenantId = tenantConfigs.keySet().iterator().next();
        DataSource defaultDataSource = tenantDataSourceMap.get(firstTenantId);

        return new HybridRoutingDataSource(tenantConfigs, tenantDataSourceMap, defaultDataSource);
    }

    /**
     * Creates a unique pool key from database connection parameters.
     *
     * <p>
     * Tenants with identical keys will share the same HikariCP connection pool.
     *
     * @param url JDBC URL
     * @param username database username
     * @param password database password
     * @return unique pool identifier
     */
    private String createPoolKey(String url, String username, String password) {
        int hash = (url + ":" + username + ":" + password).hashCode();
        return "hybrid-pool-" + Integer.toHexString(Math.abs(hash));
    }

    /**
     * Creates a new HikariCP datasource with tenant-specific configuration.
     *
     * @param config tenant connection configuration
     * @param poolKey unique pool identifier
     * @return configured HikariDataSource
     */
    private HikariDataSource createHikariDataSource(HybridTenantProperties.TenantConnectionConfig config,
            String poolKey) {

        log.debug("Creating new HikariCP pool: {}", poolKey);

        HikariConfig hikariConfig = config.getHikari().toHikariConfig(poolKey);
        hikariConfig.setJdbcUrl(config.getUrl());
        hikariConfig.setUsername(config.getUsername());
        hikariConfig.setPassword(config.getPassword());
        hikariConfig.setDriverClassName(config.getDriverClassName());

        // Connection pool validation
        hikariConfig.setConnectionTestQuery("SELECT 1");
        hikariConfig.setAutoCommit(true);

        HikariDataSource dataSource = new HikariDataSource(hikariConfig);

        // Track for cleanup
        createdPools.put(poolKey, dataSource);

        log.info("Created HikariCP pool '{}' (url: {}, max-pool-size: {})", poolKey, config.getUrl(),
                config.getHikari().getMaximumPoolSize());

        return dataSource;
    }

    /**
     * Closes all HikariCP pools on application shutdown.
     *
     * <p>
     * Ensures graceful cleanup of database connections.
     */
    @PreDestroy
    public void destroy() {
        log.info("Shutting down {} HikariCP pool(s)", createdPools.size());
        createdPools.forEach((poolKey, dataSource) -> {
            try {
                dataSource.close();
                log.debug("Closed HikariCP pool: {}", poolKey);
            } catch (Exception e) {
                log.error("Error closing HikariCP pool: {}", poolKey, e);
            }
        });
        createdPools.clear();
    }
}
