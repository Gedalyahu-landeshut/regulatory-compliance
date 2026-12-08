package com.genericsoftware.regplatform.core.testcontainers.postgres;

import org.jetbrains.annotations.NotNull;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

import com.genericsoftware.regplatform.core.config.PostgresIntegrationTest;

/**
 * ApplicationContextInitializer that configures PostgreSQL datasource properties from PostgresContainer before the
 * Spring application context is fully initialized.
 * <p>
 * 🎯 ZERO BOILERPLATE SOLUTION: - Automatically configures datasource properties from PostgresContainer singleton -
 * Runs BEFORE application context initialization (unlike TestExecutionListener) - Eliminates need
 * for @DynamicPropertySource in every test class - Works with all Spring test types (@DataJpaTest, @SpringBootTest,
 * etc.)
 * <p>
 * 🚀 PERFORMANCE OPTIMIZED: - Leverages PostgresContainer singleton for optimal performance - Properties configured
 * once before application context starts - No runtime overhead during test execution
 * <p>
 * 🔧 TIMING ADVANTAGE: - Runs during ApplicationContext initialization, not after - Properties are available when
 * DataSource auto-configuration runs - Ensures correct container URLs are used instead of defaults
 * <p>
 * This initializer is triggered by Spring's context loading mechanism and runs before the application context is fully
 * initialized, ensuring datasource properties are available when the DataSourceAutoConfiguration is being processed.
 * 
 * @see PostgresIntegrationTest
 * @see PostgresContainer
 * @see ApplicationContextInitializer
 */
@Slf4j
public class PostgresApplicationContextInitializer
        implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final String POSTGRES_PROPERTY_SOURCE_NAME = "postgres-test-properties";

    /**
     * Initialize the application context with datasource properties from PostgresContainer. This method is called early
     * in the Spring context lifecycle, before beans are created.
     * 
     * @param applicationContext The configurable application context
     */
    @Override
    public void initialize(@NotNull ConfigurableApplicationContext applicationContext) {
        log.debug("🔧 Initializing PostgreSQL datasource properties automatically via ApplicationContextInitializer");
        ConfigurableEnvironment environment = applicationContext.getEnvironment();

        // Get the shared PostgreSQL container instance
        PostgresContainer container = PostgresContainer.getInstance();

        // Prepare datasource properties from the container
        Map<String, Object> postgresProperties = new HashMap<>();
        postgresProperties.put("spring.datasource.url", container.getJdbcUrl());
        postgresProperties.put("spring.datasource.username", container.getUsername());
        postgresProperties.put("spring.datasource.password", container.getPassword());
        postgresProperties.put("spring.datasource.driver-class-name", container.getDriverClassName());

        // JPA/Hibernate configuration for PostgreSQL
        postgresProperties.put("spring.jpa.database-platform", "org.hibernate.dialect.PostgreSQLDialect");
        // Use 'create' instead of 'create-drop' to avoid shutdown race conditions with
        // TestContainers
        postgresProperties.put("spring.jpa.hibernate.ddl-auto", "create");
        postgresProperties.put("spring.jpa.show-sql", "false");
        // Disable schema export on shutdown to prevent connection errors
        postgresProperties.put("spring.jpa.properties.jakarta.persistence.schema-generation.database.action", "create");

        // Add properties to the environment with high priority (first in the list)
        MapPropertySource postgresPropertySource =
                new MapPropertySource(POSTGRES_PROPERTY_SOURCE_NAME, postgresProperties);
        environment.getPropertySources().addFirst(postgresPropertySource);

        log.info("🎯 PostgreSQL datasource properties initialized automatically from shared container at: {}",
                PostgresContainer.getDatabaseUrl());
        log.debug("   - JDBC URL: {}", container.getJdbcUrl());
        log.debug("   - Database: {}", container.getDatabaseName());
        log.debug("   - Username: {}", container.getUsername());
    }
}
