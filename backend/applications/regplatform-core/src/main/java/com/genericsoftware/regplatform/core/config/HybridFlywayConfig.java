package com.genericsoftware.regplatform.core.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.configuration.FluentConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

/**
 * Flyway configuration for hybrid multi-tenant architecture.
 *
 * <p>
 * Executes database migrations for each configured tenant schema when the application starts. Each tenant's schema is
 * migrated independently using the migration scripts from the configured Flyway locations.
 *
 * <p>
 * Migration strategy:
 *
 * <ol>
 * <li>Wait for application to be fully started ({@link ApplicationReadyEvent}); Spring Boot publishes
 * {@code ReadinessState.ACCEPTING_TRAFFIC} only after this listener returns</li>
 * <li>For each tenant, create a temporary datasource connection</li>
 * <li>Run Flyway migrations targeting the tenant's schema, with the shared {@link EffectiveFlywayPolicy}</li>
 * <li>Close the temporary connection</li>
 * <li>Report the result through {@link TenantMigrationHealthIndicator} (part of the readiness group)</li>
 * </ol>
 *
 * <p>
 * Activated when {@code app.multi-tenant.enabled=true}.
 *
 * <p>
 * <b>Note:</b> {@code spring.flyway.enabled=false} disables only Spring Boot's FlywayAutoConfiguration, not this
 * migrator. Out-of-order, validation, clean protection, baseline, locations and table all come from the single
 * {@link EffectiveFlywayPolicy}; nothing here reads {@code spring.flyway.*} directly.
 *
 * @since 2025-01-22
 */
@Slf4j
@Configuration
@ConditionalOnProperty(name = "app.multi-tenant.enabled", havingValue = "true")
public class HybridFlywayConfig {

    private final HybridTenantProperties properties;
    private final EffectiveFlywayPolicy policy;
    private final TenantMigrationHealthIndicator migrationStatus;

    /**
     * Creates the tenant migrator.
     *
     * @param properties tenant connection settings
     * @param policy the effective Flyway policy shared with the Spring-managed instance
     * @param migrationStatus readiness reporting for tenant migrations
     */
    public HybridFlywayConfig(HybridTenantProperties properties, EffectiveFlywayPolicy policy,
            TenantMigrationHealthIndicator migrationStatus) {
        this.properties = properties;
        this.policy = policy;
        this.migrationStatus = migrationStatus;
    }

    /**
     * Executes Flyway migrations for all tenant schemas after application startup.
     *
     * <p>
     * Uses {@link ApplicationReadyEvent} to ensure all Spring beans are initialized before migration. Each tenant is
     * migrated sequentially to avoid connection pool exhaustion. One tenant failing does not stop the others. When any
     * tenant fails, the readiness indicator stays DOWN with a bounded error; if the policy's {@code exitOnFailure} is
     * set (the default outside managed previews) startup is aborted as well.
     *
     * @param event application ready event (unused, triggers method execution)
     */
    @EventListener(ApplicationReadyEvent.class)
    public void migrateTenantSchemas(ApplicationReadyEvent event) {
        log.info("Starting Flyway migrations for {} tenant(s) ({})", properties.getTenants().size(), policy.describe());
        migrationStatus.markMigrating();

        int successCount = 0;
        int failureCount = 0;
        List<String> errors = new ArrayList<>();

        for (var entry : properties.getTenants().entrySet()) {
            String tenantId = entry.getKey();
            HybridTenantProperties.TenantConnectionConfig config = entry.getValue();

            try {
                migrateTenantSchema(tenantId, config);
                successCount++;
            } catch (Exception e) {
                log.error("Failed to migrate schema for tenant '{}': {}", tenantId, e.getMessage(), e);
                errors.add("tenant '" + tenantId + "': " + rootCauseSummary(e));
                failureCount++;
            }
        }

        if (failureCount > 0) {
            log.error("Flyway migration completed with errors: {} succeeded, {} failed", successCount, failureCount);
            migrationStatus.markFailed(successCount, failureCount, String.join("; ", errors));
            if (policy.exitOnFailure()) {
                throw new IllegalStateException(String
                        .format("Flyway migration failed for %d tenant(s). Check logs for details.", failureCount));
            }
            log.error("Tenant migrations failed; the application stays up but readiness is DOWN "
                    + "(app.flyway.exit-on-failure=false)");
            return;
        }

        migrationStatus.markSucceeded(successCount);
        log.info("Flyway migrations completed successfully for all {} tenant(s)", successCount);
    }

    /**
     * Builds the Flyway configuration for one tenant schema from the effective policy.
     *
     * @param dataSource the migration datasource
     * @param schema the tenant schema
     * @return the Flyway configuration (not yet loaded)
     */
    FluentConfiguration configureTenantFlyway(DataSource dataSource, String schema) {
        return policy.applyAll(Flyway.configure().dataSource(dataSource).schemas(schema));
    }

    /**
     * Migrates a single tenant's schema using Flyway.
     *
     * <p>
     * Creates a dedicated temporary datasource for the migration to avoid interfering with the application's connection
     * pool.
     *
     * @param tenantId tenant identifier (for logging)
     * @param config tenant connection configuration
     */
    void migrateTenantSchema(String tenantId, HybridTenantProperties.TenantConnectionConfig config) {

        log.info("Migrating tenant '{}' (schema: {}, company: {})", tenantId, config.getSchema(),
                config.getCompany() != null ? config.getCompany() : "N/A");

        DataSource migrationDataSource = null;

        try {
            // Create temporary datasource for migration
            migrationDataSource = createMigrationDataSource(config);
            policy.verifyTarget(migrationDataSource);

            // Configure and execute Flyway
            Flyway flyway = configureTenantFlyway(migrationDataSource, config.getSchema()).load();

            var result = flyway.migrate();

            log.info("Successfully migrated tenant '{}': {} migrations applied (schema version: {})", tenantId,
                    result.migrationsExecuted,
                    result.targetSchemaVersion != null ? result.targetSchemaVersion : "baseline");

        } finally {
            // Clean up temporary datasource
            if (migrationDataSource instanceof HikariDataSource hikariDataSource) {
                hikariDataSource.close();
                log.debug("Closed migration datasource for tenant '{}'", tenantId);
            }
        }
    }

    private static String rootCauseSummary(Throwable e) {
        Throwable root = e;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        String top = e.getClass().getSimpleName() + ": " + e.getMessage();
        return root == e ? top : top + " (cause " + root.getClass().getSimpleName() + ": " + root.getMessage() + ")";
    }

    /**
     * Creates a temporary datasource for Flyway migrations.
     *
     * <p>
     * Uses minimal connection pool settings since migrations are short-lived operations.
     *
     * @param config tenant connection configuration
     * @return configured HikariDataSource
     */
    private DataSource createMigrationDataSource(HybridTenantProperties.TenantConnectionConfig config) {

        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(config.getUrl());
        hikariConfig.setUsername(config.getUsername());
        hikariConfig.setPassword(config.getPassword());
        hikariConfig.setDriverClassName(config.getDriverClassName());

        // Minimal pool for migration
        hikariConfig.setMaximumPoolSize(2);
        hikariConfig.setMinimumIdle(1);
        hikariConfig.setConnectionTimeout(30000);
        hikariConfig.setPoolName("flyway-migration-pool");

        return new HikariDataSource(hikariConfig);
    }
}
