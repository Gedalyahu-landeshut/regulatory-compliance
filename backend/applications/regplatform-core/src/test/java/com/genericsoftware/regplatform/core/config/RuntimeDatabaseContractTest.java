package com.genericsoftware.regplatform.core.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.PropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;
import org.springframework.core.io.FileSystemResource;

/**
 * Evaluates the real {@code application.yaml} + {@code application-multitenant.yaml} (the main files; the test
 * classpath shadows {@code application.yaml}) with the environment variables a deployment sets, to pin the contract
 * between the trusted preview templates and the application, and to prove persistent defaults are unchanged.
 */
class RuntimeDatabaseContractTest {

    private static final String HOST = "genericorg-dev.postgres-cluster.svc.cluster.local";

    /** The exact environment the trusted managed-preview template must provide (secret values are placeholders). */
    private static Map<String, Object> managedTemplateEnv(String dbName) {
        Map<String, Object> env = new HashMap<>();
        env.put("SPRING_PROFILES_ACTIVE", "multitenant");
        env.put("PREVIEW_DB_MANAGED", "true");
        env.put("DB_HOST", HOST);
        env.put("DB_PORT", "5432");
        env.put("DB_NAME", dbName);
        env.put("DB_USERNAME", "pv_1_42_abcd1234_app");
        env.put("DB_PASSWORD", "x");
        env.put("SPRING_DATASOURCE_URL", "jdbc:postgresql://" + HOST + ":5432/" + dbName);
        env.put("SPRING_DATASOURCE_USERNAME", "pv_1_42_abcd1234_app");
        env.put("SPRING_DATASOURCE_PASSWORD", "x");
        env.put("SPRING_FLYWAY_ENABLED", "false");
        return env;
    }

    private static StandardEnvironment environment(Map<String, Object> envVars) throws IOException {
        StandardEnvironment env = new StandardEnvironment();
        MutablePropertySources sources = env.getPropertySources();
        sources.remove(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME);
        sources.remove(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME);
        sources.addFirst(new SystemEnvironmentPropertySource("templateEnv", envVars));
        YamlPropertySourceLoader loader = new YamlPropertySourceLoader();
        for (String file : new String[] {"application-multitenant.yaml", "application.yaml"}) {
            for (PropertySource<?> ps : loader.load(file, new FileSystemResource("src/main/resources/" + file))) {
                sources.addLast(ps);
            }
        }
        return env;
    }

    private static EffectiveFlywayPolicy policy(StandardEnvironment env) {
        FlywayPolicyProperties props = Binder.get(env).bind("spring.flyway", FlywayPolicyProperties.class)
                .orElseThrow(IllegalStateException::new);
        boolean managed = env.getProperty("app.preview.db-managed", Boolean.class, false);
        return EffectiveFlywayPolicy.resolve(props, managed, null);
    }

    @Test
    void managedTemplateEnvironmentPassesTheGuardAndGetsThePreviewPolicy() throws IOException {
        StandardEnvironment env = environment(managedTemplateEnv("pv_1_42_abcd1234"));

        assertThat(ManagedPreviewDatabaseGuard.check(env)).isEmpty();
        EffectiveFlywayPolicy policy = policy(env);
        assertThat(policy.outOfOrder()).isTrue();
        assertThat(policy.validateOnMigrate()).isTrue();
        assertThat(policy.baselineOnMigrate()).isFalse();
        assertThat(policy.exitOnFailure()).isFalse();
        assertThat(policy.locations()).containsExactly("classpath:db/migration");
        assertThat(env.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("none");
    }

    @Test
    void managedPreviewOnSharedDatabaseFails() throws IOException {
        assertThat(ManagedPreviewDatabaseGuard.check(environment(managedTemplateEnv("pr_dynamic")))).isNotEmpty();
    }

    @Test
    void managedPreviewWithoutDatasourceOverrideFallsBackToRegplatformAndFails() throws IOException {
        Map<String, Object> vars = managedTemplateEnv("pv_1_42_abcd1234");
        vars.remove("SPRING_DATASOURCE_URL");
        vars.remove("SPRING_DATASOURCE_USERNAME");
        assertThat(ManagedPreviewDatabaseGuard.check(environment(vars)))
                .anyMatch(v -> v.startsWith("spring.datasource.url points to database 'regplatform'"))
                .anyMatch(v -> v.startsWith("spring.datasource.username uses the 'postgres'"));
    }

    @Test
    void managedPreviewRejectsTheLegacyValidationOffFlag() throws IOException {
        Map<String, Object> vars = managedTemplateEnv("pv_1_42_abcd1234");
        vars.put("SPRING_FLYWAY_VALIDATE_ON_MIGRATE", "false");
        StandardEnvironment env = environment(vars);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> policy(env)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void persistentEnvironmentGetsTheSamePolicyFromConfigurationDefaults() throws IOException {
        // genericorg-saka/regplatform-backend: multitenant profile, regplatform_dev, no flyway env overrides at all.
        StandardEnvironment env = environment(persistentEnv());

        assertThat(ManagedPreviewDatabaseGuard.check(env)).isEmpty();
        EffectiveFlywayPolicy policy = policy(env);
        assertThat(policy.outOfOrder()).isTrue();
        assertThat(policy.validateOnMigrate()).isTrue();
        assertThat(policy.baselineOnMigrate()).isTrue();
        assertThat(policy.baselineVersion()).isEqualTo("000");
        assertThat(policy.exitOnFailure()).isTrue();
        assertThat(policy.managedPreview()).isFalse();
    }

    @Test
    void persistentEnvironmentCanKeepOutOfOrderOffOnlyThroughTheExplicitSwitch() throws IOException {
        Map<String, Object> vars = persistentEnv();
        vars.put("FLYWAY_OUT_OF_ORDER", "false");

        EffectiveFlywayPolicy policy = policy(environment(vars));

        assertThat(policy.outOfOrder()).isFalse();
        assertThat(policy.validateOnMigrate()).isTrue();
    }

    @Test
    void persistentEnvironmentRejectsTheLegacyValidationOffFlag() throws IOException {
        Map<String, Object> vars = persistentEnv();
        vars.put("SPRING_FLYWAY_VALIDATE_ON_MIGRATE", "false");
        StandardEnvironment env = environment(vars);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> policy(env)).isInstanceOf(IllegalStateException.class);
    }

    private static Map<String, Object> persistentEnv() {
        Map<String, Object> vars = new HashMap<>();
        vars.put("DB_HOST", HOST);
        vars.put("DB_PORT", "5432");
        vars.put("DB_NAME", "regplatform_dev");
        vars.put("DB_USERNAME", "regplatform_dev_user");
        vars.put("DB_PASSWORD", "x");
        return vars;
    }
}
