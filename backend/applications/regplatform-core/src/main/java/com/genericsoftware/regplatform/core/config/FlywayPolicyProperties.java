package com.genericsoftware.regplatform.core.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Raw Flyway settings, bound once from the standard {@code spring.flyway.*} keys.
 *
 * <p>
 * These are the same keys (and environment variables, e.g. {@code SPRING_FLYWAY_OUT_OF_ORDER},
 * {@code SPRING_FLYWAY_VALIDATE_ON_MIGRATE}) that Spring Boot's own Flyway auto-configuration reads. Binding them here
 * as well lets the programmatic per-tenant migrator ({@link HybridFlywayConfig}) receive exactly the same values: an
 * application property never reaches a Java-created {@code Flyway.configure()} on its own, and
 * {@code spring.flyway.enabled=false} disables only the Spring-managed instance, not the tenant migrator.
 *
 * <p>
 * Nullable fields mean "not configured"; {@link EffectiveFlywayPolicy#resolve} turns them into one explicit policy
 * (with environment-dependent defaults) that every Flyway instance in the application uses.
 *
 * @param outOfOrder {@code spring.flyway.out-of-order}; unset means true (every environment; FLYWAY_OUT_OF_ORDER=false
 * is the only switch)
 * @param validateOnMigrate {@code spring.flyway.validate-on-migrate}; unset means true, false fails startup
 * @param cleanDisabled {@code spring.flyway.clean-disabled}; must not be false (clean is always disabled)
 * @param baselineOnMigrate {@code spring.flyway.baseline-on-migrate}; ignored (forced false) for managed previews
 * @param baselineVersion {@code spring.flyway.baseline-version}
 * @param locations {@code spring.flyway.locations}
 * @param table {@code spring.flyway.table}
 */
@ConfigurationProperties(prefix = "spring.flyway")
public record FlywayPolicyProperties(Boolean outOfOrder, Boolean validateOnMigrate, Boolean cleanDisabled,
        Boolean baselineOnMigrate, String baselineVersion, List<String> locations, String table) {
}
