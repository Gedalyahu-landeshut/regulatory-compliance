package com.genericsoftware.regplatform.core.testcontainers.postgres;

import org.testcontainers.containers.PostgreSQLContainer;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.locks.ReentrantLock;

/**
 * Singleton PostgreSQL 17 TestContainer shared across all integration tests.
 * <p>
 * This container automatically: - Starts PostgreSQL 17 with default settings - Exposes database connection properties
 * (URL, username, password) - Uses singleton pattern for performance improvement (starts only once for all tests) -
 * Thread-safe initialization with ReentrantLock
 * <p>
 * Modern usage with @PostgresIntegrationTest:
 * 
 * <pre>
 * &#64;PostgresIntegrationTest // Automatic database configuration!
 * class YourRepositoryTest {
 *     &#64;Autowired
 *     YourRepository repository; // Auto-configured with PostgreSQL
 * }
 * </pre>
 */
@Slf4j
public class PostgresContainer extends PostgreSQLContainer<PostgresContainer> {

    private static final String POSTGRES_IMAGE = "postgres:17";
    private static final String DATABASE_NAME = "testdb";
    private static final String USERNAME = "testuser";
    private static final String PASSWORD = "testpass";

    // Singleton instance management
    private static volatile PostgresContainer instance;
    private static volatile boolean isStarting = false;
    private static final ReentrantLock LOCK = new ReentrantLock();

    private PostgresContainer() {
        super(POSTGRES_IMAGE);
        configure();
    }

    /**
     * Get the shared PostgreSQL container instance. Thread-safe lazy initialization - container starts only once.
     * 
     * @return The shared PostgresContainer instance
     */
    public static PostgresContainer getInstance() {
        if (instance == null || !instance.isRunning()) {
            LOCK.lock();
            try {
                if (instance == null && !isStarting) {
                    isStarting = true;
                    log.info("🚀 Starting shared PostgreSQL 17 container (this happens only once for all tests)...");

                    instance = new PostgresContainer();
                    instance.start();

                    // Register shutdown hook for cleanup
                    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                        log.info("🛑 Stopping shared PostgreSQL container on JVM shutdown...");
                        if (instance != null && instance.isRunning()) {
                            instance.stop();
                            log.info("✅ Shared PostgreSQL container stopped successfully");
                        } else {
                            log.debug("ℹ️  PostgreSQL container was already stopped or null");
                        }
                    }, "postgres-container-shutdown"));

                    log.info("✅ Shared PostgreSQL 17 container started successfully at: {}", instance.getJdbcUrl());
                    log.info("🗃️  Database: {} | User: {} | Port: {}", DATABASE_NAME, USERNAME,
                            instance.getMappedPort(POSTGRESQL_PORT));
                    log.info("⚡ This container will be reused across all test classes for maximum performance!");

                    isStarting = false;
                } else if (instance != null && !instance.isRunning() && !isStarting) {
                    isStarting = true;
                    log.warn("🔄 PostgreSQL container was stopped. Restarting it...");

                    instance.start();

                    log.info("✅ PostgreSQL container restarted successfully at: {}", instance.getJdbcUrl());
                    isStarting = false;
                }
            } finally {
                LOCK.unlock();
            }
        }
        return instance;
    }

    /**
     * Get container JDBC URL for logging/debugging purposes.
     * 
     * @return PostgreSQL JDBC URL or null if not started
     */
    public static String getDatabaseUrl() {
        return instance != null ? instance.getJdbcUrl() : null;
    }

    protected void configure() {
        withDatabaseName(DATABASE_NAME).withUsername(USERNAME).withPassword(PASSWORD)
                // Add environment variables that PostgreSQL container needs
                .withEnv("POSTGRES_USER", USERNAME).withEnv("POSTGRES_PASSWORD", PASSWORD)
                .withEnv("POSTGRES_DB", DATABASE_NAME);
        // Use default readiness strategy from PostgreSQLContainer
    }

    /**
     * Get the database name.
     * 
     * @return Database name
     */
    public String getDatabaseName() {
        return DATABASE_NAME;
    }

    /**
     * Get the database username.
     * 
     * @return Database username
     */
    public String getUsername() {
        return USERNAME;
    }

    /**
     * Get the database password.
     * 
     * @return Database password
     */
    public String getPassword() {
        return PASSWORD;
    }
}
