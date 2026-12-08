package com.genericsoftware.regplatform.core.config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.junit.jupiter.api.Tag;

import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakApplicationContextInitializer;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakTestConfiguration;
import com.genericsoftware.regplatform.core.testcontainers.postgres.PostgresApplicationContextInitializer;
import com.genericsoftware.regplatform.core.testcontainers.postgres.PostgresContainer;

/**
 * Meta-annotation for Keycloak + PostgreSQL 17 controller integration tests with ZERO CONFIGURATION.
 *
 * <p>
 * Combines both Keycloak authentication and PostgreSQL 17 database for comprehensive end-to-end REST API testing with
 * real authentication and persistent data layer.
 * </p>
 *
 * 🎯 COMPLETE ZERO BOILERPLATE APPROACH: - No need to extend any base test class - No need for @DynamicPropertySource
 * in test classes - One annotation replaces ALL setup code - Automatic KeycloakAuthHelper injection via @Autowired -
 * Automatic OAuth2 property configuration via ApplicationContextInitializer - Uses SharedKeycloakContainer +
 * SharedPostgresContainer for optimal performance - NO Spring Batch support (not needed for controller tests)
 *
 * 🚀 PERFORMANCE OPTIMIZED: - Shared Keycloak and PostgreSQL containers start once for all test classes - Reduces test
 * suite startup time dramatically - Thread-safe singleton pattern with automatic cleanup - Properties configured once
 * before test class execution - PostgreSQL 17 optimized for testing performance
 *
 * ✨ FEATURES PROVIDED: - Shared Keycloak container with realm import - Shared PostgreSQL 17 container with optimized
 * settings - Automatic OAuth2 property configuration (no @DynamicPropertySource needed!) - Ready-to-use
 * KeycloakAuthHelper bean injection - Full Spring Boot integration test support with MockMvc - PostgreSQL-specific
 * JPA/Hibernate configuration - Custom ApplicationContextInitializers for seamless integration
 *
 * Usage:
 *
 * <pre>
 * &#64;KeycloakPostgresIntegrationTest // 🎯 That's it! No other setup needed!
 * class YourControllerIT {
 *
 *     &#64;Autowired
 *     private MockMvc mockMvc;
 *
 *     &#64;Autowired
 *     private KeycloakAuthHelper authHelper; // Auto-injected!
 *
 *     &#64;Test
 *     void testUploadDocumentWithAuth() throws Exception {
 *         // Just use mockMvc + authHelper - everything else is automatic!
 *         mockMvc.perform(multipart("/v1/documents").file(file).headers(authHelper.sysadminHeaders()))
 *                 .andExpect(status().isCreated());
 *     }
 * }
 * </pre>
 *
 * @see KeycloakTestConfiguration
 * @see KeycloakApplicationContextInitializer
 * @see PostgresApplicationContextInitializer
 * @see PostgresContainer
 * @see KeycloakAuthHelper
 * @since 1.0
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@ContextConfiguration(
        initializers = {KeycloakApplicationContextInitializer.class, PostgresApplicationContextInitializer.class})
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"postgres"})
@Import({KeycloakTestConfiguration.class})
@Tag("integration")
@Tag("keycloak")
@Tag("postgres")
@Tag("controller")
public @interface KeycloakPostgresIntegrationTest {
}
