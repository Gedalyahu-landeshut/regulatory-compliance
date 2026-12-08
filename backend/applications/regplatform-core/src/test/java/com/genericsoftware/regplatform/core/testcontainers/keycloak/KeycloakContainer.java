package com.genericsoftware.regplatform.core.testcontainers.keycloak;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Singleton Keycloak TestContainer with pre-configured realm import shared across all integration tests.
 * <p>
 * This container automatically: - Starts Keycloak with development settings - Imports the dev-realm.json configuration
 * - Exposes the correct port for OAuth2 integration - Uses singleton pattern for 80 % performance improvement (starts
 * only once for all tests) - Thread-safe initialization with ReentrantLock
 * <p>
 * Modern usage with @KeycloakBatchH2IntegrationTest:
 * 
 * <pre>
 * &#64;WebMvcTest(YourController.class)
 * &#64;KeycloakBatchH2IntegrationTest // Automatic OAuth2 configuration!
 * class YourTest {
 *     &#64;Autowired
 *     KeycloakAuthHelper authHelper; // Auto-injected
 * }
 * </pre>
 */
@Slf4j
public class KeycloakContainer extends GenericContainer<KeycloakContainer> {

    private static final String KEYCLOAK_IMAGE = "quay.io/keycloak/keycloak:26.0";
    private static final int KEYCLOAK_PORT = 8080;
    private static final String REALM_FILE = "dev-realm.json";

    // Singleton instance management
    private static volatile KeycloakContainer instance;
    private static volatile boolean isStarting = false;
    private static final ReentrantLock LOCK = new ReentrantLock();

    private KeycloakContainer() {
        this(KEYCLOAK_IMAGE);
    }

    private KeycloakContainer(String dockerImageName) {
        super(dockerImageName);
        configure();
    }

    /**
     * Get the shared Keycloak container instance. Thread-safe lazy initialization - container starts only once.
     * 
     * @return The shared KeycloakContainer instance
     */
    public static KeycloakContainer getInstance() {
        if (instance == null || !instance.isRunning()) {
            LOCK.lock();
            try {
                if (instance == null && !isStarting) {
                    isStarting = true;
                    log.info("🚀 Starting shared Keycloak container (this happens only once for all tests)...");

                    instance = new KeycloakContainer();
                    instance.start();

                    // Register shutdown hook for cleanup
                    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                        log.info("🛑 Stopping shared Keycloak container on JVM shutdown...");
                        if (instance != null && instance.isRunning()) {
                            instance.stop();
                            log.info("✅ Shared Keycloak container stopped successfully");
                        } else {
                            log.debug("ℹ️  Keycloak container was already stopped or null");
                        }
                    }, "keycloak-container-shutdown"));

                    log.info("✅ Shared Keycloak container started successfully at: {}", instance.getKeycloakBaseUrl());
                    log.info("🏛️  Dev realm available at: {}", instance.getIssuerUri());
                    log.info("⚡ This container will be reused across all test classes for maximum performance!");

                    isStarting = false;
                } else if (instance != null && !instance.isRunning() && !isStarting) {
                    isStarting = true;
                    log.warn("🔄 Keycloak container was stopped. Restarting it...");

                    instance.start();

                    log.info("✅ Keycloak container restarted successfully at: {}", instance.getKeycloakBaseUrl());
                    isStarting = false;
                }
            } finally {
                LOCK.unlock();
            }
        }
        return instance;
    }

    /**
     * Get container base URL for logging/debugging purposes.
     * 
     * @return Keycloak base URL or null if not started
     */
    public static String getBaseUrl() {
        return instance != null ? instance.getKeycloakBaseUrl() : null;
    }

    protected void configure() {
        withExposedPorts(KEYCLOAK_PORT)
                // Keycloak admin configuration
                .withEnv("KEYCLOAK_ADMIN", "admin").withEnv("KEYCLOAK_ADMIN_PASSWORD", "admin")

                // Import realm configuration - copy to /opt/keycloak/data/import/
                .withClasspathResourceMapping(REALM_FILE, "/opt/keycloak/data/import/" + REALM_FILE,
                        org.testcontainers.containers.BindMode.READ_ONLY)

                // Development mode configuration with realm import
                .withCommand("start-dev", "--import-realm")

                // Wait for Keycloak to be ready - use a more generic startup condition
                .waitingFor(Wait.forLogMessage(".*Running the server in development mode.*", 1)
                        .withStartupTimeout(Duration.ofMinutes(3)));
    }

    /**
     * Get the base URL for the Keycloak instance.
     * 
     * @return Base URL (e.g., "http://localhost:32768")
     */
    public String getKeycloakBaseUrl() {
        if (!isRunning()) {
            throw new IllegalStateException("Keycloak container is not running. Cannot get base URL.");
        }
        return "http://" + getHost() + ":" + getMappedPort(KEYCLOAK_PORT);
    }

    /**
     * Get the issuer URI for the dev-realm.
     * 
     * @return Issuer URI for OAuth2 configuration
     */
    public String getIssuerUri() {
        return getKeycloakBaseUrl() + "/realms/dev-realm";
    }

    /**
     * Get the JWK Set URI for JWT validation.
     * 
     * @return JWK Set URI
     */
    public String getJwkSetUri() {
        return getIssuerUri() + "/protocol/openid-connect/certs";
    }

    /**
     * Get the token endpoint URL for obtaining access tokens.
     * 
     * @return Token endpoint URL
     */
    public String getTokenEndpoint() {
        return getIssuerUri() + "/protocol/openid-connect/token";
    }
}
