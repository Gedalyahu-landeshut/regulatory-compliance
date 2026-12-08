package com.genericsoftware.regplatform.core.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.flyway.FlywayConfigurationCustomizer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Binds the Flyway and managed-preview settings once and exposes the resulting {@link EffectiveFlywayPolicy}.
 *
 * <p>
 * The same policy object reaches both migration paths:
 *
 * <ul>
 * <li>the Spring-managed Flyway (active only when {@code spring.flyway.enabled=true}) through a
 * {@link FlywayConfigurationCustomizer};</li>
 * <li>every programmatic per-tenant Flyway in {@link HybridFlywayConfig} (active when
 * {@code app.multi-tenant.enabled=true}, regardless of {@code spring.flyway.enabled}).</li>
 * </ul>
 */
@Slf4j
@Configuration
@EnableConfigurationProperties({FlywayPolicyProperties.class, ManagedPreviewProperties.class})
public class FlywayPolicyConfig {

    /**
     * Resolves the effective Flyway policy.
     *
     * @param properties raw {@code spring.flyway.*} values
     * @param preview managed preview settings
     * @param exitOnFailure raw {@code app.flyway.exit-on-failure} ({@code APP_FLYWAY_EXIT_ON_FAILURE}), may be unset
     * @param previewMode raw {@code app.preview.mode} ({@code PREVIEW_MODE}); only {@code shared-legacy} is known
     * @return the policy shared by every Flyway instance
     */
    @Bean
    public EffectiveFlywayPolicy effectiveFlywayPolicy(FlywayPolicyProperties properties,
            ManagedPreviewProperties preview, @Value("${app.flyway.exit-on-failure:#{null}}") Boolean exitOnFailure,
            @Value("${app.preview.mode:}") String previewMode) {
        EffectiveFlywayPolicy policy = EffectiveFlywayPolicy.resolve(properties, preview.dbManaged(), exitOnFailure,
                previewMode, preview.databaseName());
        log.info("Effective Flyway policy: {}", policy.describe());
        if (policy.legacySharedPreview()) {
            log.warn(EffectiveFlywayPolicy.LEGACY_WARNING);
        }
        if (!policy.outOfOrder()) {
            log.warn(
                    "Flyway outOfOrder=false (FLYWAY_OUT_OF_ORDER): migrations that arrive with a version lower than the "
                            + "latest applied one will fail validation. This switch only keeps an unverified environment "
                            + "blocked; never use it to hide a failure.");
        }
        return policy;
    }

    /**
     * Applies the effective policy to the Spring-managed Flyway instance.
     *
     * @param policy the effective policy
     * @return customizer for Spring Boot's Flyway auto-configuration
     */
    @Bean
    public FlywayConfigurationCustomizer effectiveFlywayPolicyCustomizer(EffectiveFlywayPolicy policy) {
        return configuration -> {
            policy.verifyTarget(configuration.getDataSource());
            policy.applyPolicy(configuration);
        };
    }
}
