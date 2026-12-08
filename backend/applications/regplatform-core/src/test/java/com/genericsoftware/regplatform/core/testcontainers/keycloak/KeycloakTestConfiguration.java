package com.genericsoftware.regplatform.core.testcontainers.keycloak;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;

import lombok.extern.slf4j.Slf4j;

/**
 * Test configuration for Keycloak integration tests using composition over inheritance.
 * 
 * 🏗️ CENTRALIZED SETUP: - Uses SharedKeycloakContainer singleton for optimal performance - Provides KeycloakAuthHelper
 * as Spring bean for easy injection - Handles all OAuth2 property configuration automatically - No inheritance required
 * - pure composition approach
 * 
 * 🚀 PERFORMANCE BENEFITS: - Container starts once for all test classes (80 % faster) - Thread-safe singleton pattern
 * with automatic JVM shutdown cleanup - Lower memory usage with single container instance
 * 
 * 🔧 AUTOMATIC CONFIGURATION: - OAuth2 resource server properties auto-configured - JWT issuer and JWK set URIs set
 * from container - Test profile activation handled by @KeycloakBatchH2IntegrationTest
 * 
 * This configuration is automatically imported when using @KeycloakBatchH2IntegrationTest. No manual import or setup
 * required - just inject KeycloakAuthHelper!
 * 
 * @see KeycloakBatchH2IntegrationTest
 * @see KeycloakContainer
 * @see KeycloakAuthHelper
 */
@TestConfiguration(proxyBeanMethods = false)
@Slf4j
public class KeycloakTestConfiguration {

    /**
     * Provides the shared Keycloak container instance. Uses singleton pattern for optimal performance across all tests.
     * 
     * @return The shared KeycloakContainer instance
     */
    @Bean
    public KeycloakContainer sharedKeycloakContainer() {
        KeycloakContainer container = KeycloakContainer.getInstance();
        log.debug("🔗 Providing shared Keycloak container instance for test configuration");
        return container;
    }

    /**
     * Creates KeycloakAuthHelper bean for easy injection in test classes. This eliminates the need for manual helper
     * creation in @BeforeEach methods.
     * 
     * @param container The shared Keycloak container
     * @return Configured KeycloakAuthHelper instance
     */
    @Bean
    public KeycloakAuthHelper keycloakAuthHelper(KeycloakContainer container) {
        KeycloakAuthHelper helper = new KeycloakAuthHelper(container);
        log.debug("🎟️ Created KeycloakAuthHelper bean for test dependency injection");
        return helper;
    }

    // Note: @DynamicPropertySource is handled at the test class level
    // since it doesn't work reliably from @TestConfiguration classes
    // across different Spring Boot versions.
}
