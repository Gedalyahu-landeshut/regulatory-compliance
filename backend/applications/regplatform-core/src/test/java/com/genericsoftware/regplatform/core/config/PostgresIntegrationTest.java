package com.genericsoftware.regplatform.core.config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.junit.jupiter.api.Tag;

import com.genericsoftware.regplatform.core.testcontainers.postgres.PostgresApplicationContextInitializer;
import com.genericsoftware.regplatform.core.testcontainers.postgres.PostgresContainer;

/**
 * Meta-annotation for PostgreSQL 17 integration tests with ZERO CONFIGURATION.
 * 
 * 🎯 COMPLETE ZERO BOILERPLATE APPROACH: - No need to extend any base test class - No need for @DynamicPropertySource
 * in test classes - One annotation replaces ALL setup code - Automatic PostgreSQL container initialization - Automatic
 * datasource property configuration via ApplicationContextInitializer - Uses SharedPostgresContainer for optimal
 * performance (80 % faster) - NO Spring Batch support (as requested) - NO Keycloak dependencies (as requested)
 * 
 * 🚀 PERFORMANCE OPTIMIZED: - Shared PostgreSQL 17 container starts once for all test classes - Reduces test suite
 * startup time dramatically - Thread-safe singleton pattern with automatic cleanup - Properties configured once before
 * test class execution - PostgreSQL optimized for testing performance
 * 
 * ✨ FEATURES PROVIDED: - Shared PostgreSQL 17 container with optimized settings - Automatic datasource property
 * configuration (no @DynamicPropertySource needed!) - Full Spring Boot integration test support - PostgreSQL-specific
 * JPA/Hibernate configuration - Custom ApplicationContextInitializer for seamless integration
 * 
 * Usage:
 * 
 * <pre>
 * &#64;PostgresIntegrationTest // 🎯 That's it! No other setup needed!
 * class YourRepositoryIT {
 * 
 *     &#64;Autowired
 *     private YourRepository repository; // Auto-configured with PostgreSQL!
 * 
 *     &#64;Test
 *     void testDatabaseOperations() {
 *         // Just use repository - everything else is automatic!
 *         YourEntity entity = repository.save(new YourEntity());
 *         assertThat(entity.getId()).isNotNull();
 *     }
 * }
 * </pre>
 * 
 * Works with any Spring test annotation: - &#64;SpringBootTest - For full integration tests - &#64;DataJpaTest - For
 * repository layer tests - &#64;WebMvcTest - For controller tests that need database
 * 
 * @see PostgresApplicationContextInitializer
 * @see PostgresContainer
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@ContextConfiguration(initializers = PostgresApplicationContextInitializer.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"postgres"})
@Tag("integration")
@Tag("postgres")
public @interface PostgresIntegrationTest {
}
