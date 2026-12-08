package com.genericsoftware.regplatform.core.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import java.util.Properties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.quartz.QuartzProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;

/**
 * Quartz Scheduler Configuration.
 *
 * <p>
 * Configures Quartz with JDBC Job Store for persistent job storage and clustering support. This enables Quartz to
 * survive application restarts and run in clustered environments.
 *
 * <p>
 * In multi-tenant mode, Quartz uses a dedicated datasource pointing to the {@code public} schema on the example
 * database (belfast.example.com:5433/regplatform). All Quartz tables ({@code qrtz_*}) are stored there, shared across all
 * tenants. This follows the industry-standard shared scheduler pattern used by major SaaS platforms.
 *
 * <p>
 * This datasource is completely separate from {@link HybridRoutingDataSource} to ensure scheduled jobs can access their
 * metadata regardless of tenant context. Jobs store tenant ID in their JobDataMap and set
 * {@link com.genericsoftware.regplatform.core.tenant.TenantContext} when executing to route to the correct tenant schema.
 *
 * @since 1.0
 */
@Configuration
@ConditionalOnProperty(name = "spring.quartz.job-store-type", havingValue = "jdbc")
public class QuartzConfiguration {

    @Value("${spring.quartz.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.quartz.datasource.username}")
    private String datasourceUsername;

    @Value("${spring.quartz.datasource.password}")
    private String datasourcePassword;

    @Value("${spring.quartz.datasource.driver-class-name:org.postgresql.Driver}")
    private String driverClassName;

    /**
     * Creates a dedicated datasource for Quartz pointing to example database public schema.
     *
     * <p>
     * This datasource connects to {@code belfast.example.com:5433/regplatform} with {@code search_path} set to
     * {@code public}. All Quartz metadata ({@code qrtz_*} tables) is stored here, shared across all tenants.
     *
     * <p>
     * This is completely separate from {@link HybridRoutingDataSource} to ensure Quartz background threads can access
     * job metadata without requiring a tenant context.
     *
     * @return dedicated HikariDataSource for Quartz (example public schema)
     */
    @Bean(name = "quartzDataSource")
    public DataSource quartzDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(datasourceUrl);
        config.setUsername(datasourceUsername);
        config.setPassword(datasourcePassword);
        config.setDriverClassName(driverClassName);

        // Quartz-specific pool settings
        config.setMaximumPoolSize(5);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);
        config.setPoolName("quartz-pool");

        // Force search_path to public schema for all connections
        config.setConnectionInitSql("SET search_path TO public");

        return new HikariDataSource(config);
    }

    /**
     * Configures and creates the Quartz SchedulerFactoryBean.
     *
     * <p>
     * Key features:
     *
     * <ul>
     * <li>JDBC Job Store with PostgreSQL dialect
     * <li>Dedicated datasource pointing to example public schema (shared across all tenants)
     * <li>Cluster aware scheduling
     * <li>Graceful shutdown with job completion waiting
     * <li>Spring bean factory integration for dependency injection
     * </ul>
     *
     * <p>
     * The datasource is injected by qualifier: in multi-tenant mode the routing datasource is {@code @Primary}, and
     * Spring resolves a {@code @Primary} candidate before a parameter-name match, so without the qualifier Quartz would
     * silently use the tenant routing pool (whose pooled connections can carry a tenant {@code search_path}) instead of
     * this dedicated {@code public}-schema pool.
     *
     * @param quartzDataSource the dedicated datasource for Quartz JDBC tables (public schema of DB_NAME)
     * @param quartzProperties Quartz configuration properties
     * @return configured SchedulerFactoryBean
     */
    @Bean
    public SchedulerFactoryBean schedulerFactoryBean(@Qualifier("quartzDataSource") DataSource quartzDataSource,
            QuartzProperties quartzProperties) {
        SchedulerFactoryBean factory = new SchedulerFactoryBean();

        // Use dedicated Quartz datasource (public schema)
        factory.setDataSource(quartzDataSource);

        // Use Spring bean factory for job instantiation and dependency injection
        factory.setApplicationContextSchedulerContextKey("applicationContext");

        // Merge provided properties with defaults
        Properties mergedProperties = new Properties();
        mergedProperties.putAll(quartzProperties.getProperties());
        factory.setQuartzProperties(mergedProperties);

        // Wait for jobs to complete before shutting down
        factory.setWaitForJobsToCompleteOnShutdown(true);

        // Enabled overwrite existing triggers
        factory.setOverwriteExistingJobs(true);

        return factory;
    }
}
