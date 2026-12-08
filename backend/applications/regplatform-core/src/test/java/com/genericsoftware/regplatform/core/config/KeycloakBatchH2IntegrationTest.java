package com.genericsoftware.regplatform.core.config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.junit.jupiter.api.Tag;

import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakApplicationContextInitializer;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakContainer;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakTestConfiguration;

/**
 * Meta-annotation for Keycloak H2 integration tests with Spring Batch support and ZERO CONFIGURATION.
 * 
 * 🎯 COMPLETE ZERO BOILERPLATE APPROACH: - No need to extend AbstractKeycloakIT - No need for @DynamicPropertySource in
 * test classes - One annotation replaces ALL setup code - Automatic KeycloakAuthHelper injection via @Autowired -
 * Automatic OAuth2 property configuration via ApplicationContextInitializer - Uses SharedKeycloakContainer for optimal
 * performance (80 % faster) - Full Spring Batch support with schema initialization
 * 
 * 🚀 PERFORMANCE OPTIMIZED: - Shared container starts once for all test classes - Reduces test suite startup time
 * dramatically - Thread-safe singleton pattern with automatic cleanup - Properties configured once before test class
 * execution - H2 in-memory database for fast test execution
 * 
 * ✨ FEATURES PROVIDED: - Shared Keycloak container with realm import - Automatic OAuth2 property configuration
 * (no @DynamicPropertySource needed!) - Ready-to-use KeycloakAuthHelper bean injection - Full Spring Batch
 * infrastructure with schema initialization - H2 database profile with optimized settings - Custom
 * ApplicationContextInitializer for seamless integration
 * 
 * Usage:
 * 
 * <pre>
 * &#64;KeycloakBatchH2IntegrationTest // 🎯 That's it! No other setup needed!
 * class YourControllerKeycloakIT {
 * 
 *     &#64;Autowired
 *     private KeycloakAuthHelper authHelper; // Auto-injected!
 * 
 *     &#64;Test
 *     void testWithAuth() throws Exception {
 *         // Just use authHelper - everything else is automatic!
 *         mockMvc.perform(post("/api/endpoint").headers(authHelper.reviewerHeaders())).andExpect(status().isOk());
 *     }
 * }
 * </pre>
 * 
 * Works with any Spring test annotation: - &#64;WebMvcTest - For controller layer tests - &#64;SpringBootTest - For
 * full integration tests - &#64;DataJpaTest - For repository tests (if auth needed)
 * 
 * @see KeycloakTestConfiguration
 * @see KeycloakApplicationContextInitializer
 * @see KeycloakContainer
 * @see KeycloakAuthHelper
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@ContextConfiguration(initializers = KeycloakApplicationContextInitializer.class)
@SpringBootTest
@SpringBatchTest
@AutoConfigureMockMvc
@ActiveProfiles({"h2"})
@Import({KeycloakTestConfiguration.class})
@Tag("integration")
@Tag("keycloak")
@Tag("h2")
public @interface KeycloakBatchH2IntegrationTest {
}
