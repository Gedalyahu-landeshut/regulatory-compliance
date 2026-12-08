package com.genericsoftware.regplatform.core.testcontainers.keycloak;

import org.jetbrains.annotations.NotNull;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;

/**
 * ApplicationContextInitializer that configures OAuth2 properties from KeycloakContainer before the Spring application
 * context is fully initialized.
 * <p>
 * 🎯 ZERO BOILERPLATE SOLUTION: - Automatically configures OAuth2 properties from KeycloakContainer singleton - Runs
 * BEFORE application context initialization (unlike TestExecutionListener) - Eliminates need for @DynamicPropertySource
 * in every test class - Works with all Spring test types (@WebMvcTest, @SpringBootTest, etc.)
 * <p>
 * 🚀 PERFORMANCE OPTIMIZED: - Leverages KeycloakContainer singleton for optimal performance - Properties configured
 * once before application context starts - No runtime overhead during test execution
 * <p>
 * 🔧 TIMING ADVANTAGE: - Runs during ApplicationContext initialization, not after - Properties are available when
 * OAuth2 auto-configuration runs - Ensures correct container URLs are used instead of defaults
 * <p>
 * This initializer is triggered by Spring's context loading mechanism and runs before the application context is fully
 * initialized, ensuring OAuth2 properties are available when the OAuth2ResourceServerAutoConfiguration is being
 * processed.
 * 
 * @see KeycloakBatchH2IntegrationTest
 * @see KeycloakContainer
 * @see ApplicationContextInitializer
 */
@Slf4j
public class KeycloakApplicationContextInitializer
        implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final String KEYCLOAK_PROPERTY_SOURCE_NAME = "keycloak-test-properties";

    /**
     * Initialize the application context with OAuth2 properties from KeycloakContainer. This method is called early in
     * the Spring context lifecycle, before beans are created.
     * 
     * @param applicationContext The configurable application context
     */
    @Override
    public void initialize(@NotNull ConfigurableApplicationContext applicationContext) {
        log.debug("🔧 Initializing OAuth2 properties automatically via ApplicationContextInitializer");
        ConfigurableEnvironment environment = applicationContext.getEnvironment();

        // Get the shared Keycloak container instance
        KeycloakContainer container = KeycloakContainer.getInstance();

        // Prepare OAuth2 properties from the container
        Map<String, Object> keycloakProperties = new HashMap<>();
        keycloakProperties.put("spring.security.oauth2.resourceserver.jwt.issuer-uri", container.getIssuerUri());
        keycloakProperties.put("spring.security.oauth2.resourceserver.jwt.jwk-set-uri", container.getJwkSetUri());

        // Add properties to the environment with high priority (first in the list)
        MapPropertySource keycloakPropertySource =
                new MapPropertySource(KEYCLOAK_PROPERTY_SOURCE_NAME, keycloakProperties);
        environment.getPropertySources().addFirst(keycloakPropertySource);

        log.info("🎯 OAuth2 properties initialized automatically from shared Keycloak container at: {}",
                KeycloakContainer.getBaseUrl());
        log.debug("   - Issuer URI: {}", container.getIssuerUri());
        log.debug("   - JWK Set URI: {}", container.getJwkSetUri());
    }
}
