package com.genericsoftware.regplatform.core.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

class ManagedPreviewDatabaseGuardTest {

    private static final String DB = "pv_1_42_abcd1234";

    /** A compliant managed preview environment, mirroring the multitenant profile with the trusted template env. */
    private static MockEnvironment managed(String dbName) {
        String url = "jdbc:postgresql://genericorg-dev.postgres-cluster.svc.cluster.local:5432/" + dbName;
        MockEnvironment env = new MockEnvironment().withProperty("app.preview.db-managed", "true")
                .withProperty("app.preview.database-name", dbName).withProperty("app.multi-tenant.enabled", "true")
                .withProperty("spring.flyway.enabled", "false").withProperty("spring.jpa.hibernate.ddl-auto", "none")
                .withProperty("spring.datasource.url", url).withProperty("spring.datasource.username", "pv_role")
                .withProperty("spring.quartz.datasource.url", url)
                .withProperty("spring.quartz.datasource.username", "pv_role");
        for (String t : List.of("dev", "test")) {
            env.withProperty("app.multi-tenant.tenants." + t + ".url", url)
                    .withProperty("app.multi-tenant.tenants." + t + ".schema", t)
                    .withProperty("app.multi-tenant.tenants." + t + ".username", "pv_role")
                    .withProperty("app.multi-tenant.tenants." + t + ".password", "secret-value");
        }
        return env;
    }

    @Test
    void compliantManagedPreviewPasses() {
        assertThat(ManagedPreviewDatabaseGuard.check(managed(DB))).isEmpty();
    }

    @Test
    void notManagedIsNotChecked() {
        MockEnvironment env =
                new MockEnvironment().withProperty("spring.datasource.url", "jdbc:postgresql://h:5432/pr_dynamic");
        assertThat(ManagedPreviewDatabaseGuard.check(env)).isEmpty();
    }

    @Test
    void sharedPrDynamicAsAssignedDatabaseFails() {
        assertThat(ManagedPreviewDatabaseGuard.check(managed("pr_dynamic")))
                .anyMatch(v -> v.contains("'pr_dynamic' is a protected/shared database"));
    }

    @Test
    void emptyAssignedDatabaseFails() {
        assertThat(ManagedPreviewDatabaseGuard.check(managed(""))).anyMatch(v -> v.contains("no assigned database"));
    }

    @Test
    void quartzFallbackToAnotherDatabaseFails() {
        MockEnvironment env = managed(DB).withProperty("spring.quartz.datasource.url",
                "jdbc:postgresql://genericorg-dev.postgres-cluster.svc.cluster.local:5432/pr_dynamic");
        assertThat(ManagedPreviewDatabaseGuard.check(env)).containsExactly(
                "spring.quartz.datasource.url points to database 'pr_dynamic' instead of the assigned '" + DB + "'");
    }

    @Test
    void tenantPointingElsewhereFails() {
        MockEnvironment env = managed(DB).withProperty("app.multi-tenant.tenants.test.url",
                "jdbc:postgresql://genericorg-dev.postgres-cluster.svc.cluster.local:5432/regplatform_dev");
        assertThat(ManagedPreviewDatabaseGuard.check(env))
                .anyMatch(v -> v.startsWith("app.multi-tenant.tenants.test.url points to database 'regplatform_dev'"));
    }

    @Test
    void auxiliaryJdbcPropertyIsCheckedAndNoCredentialsAreEchoed() {
        MockEnvironment env = managed(DB).withProperty("app.some.aux.url",
                "jdbc:postgresql://genericorg-dev.postgres-cluster.svc.cluster.local:5432/regplatform?password=leak");
        List<String> violations = ManagedPreviewDatabaseGuard.check(env);
        assertThat(violations).anyMatch(v -> v.startsWith("app.some.aux.url points to database 'regplatform'"));
        assertThat(String.join("\n", violations)).doesNotContain("leak").doesNotContain("secret-value");
    }

    @Test
    void secondServerFails() {
        MockEnvironment env = managed(DB).withProperty("spring.datasource.url", "jdbc:postgresql://other:5432/" + DB);
        assertThat(ManagedPreviewDatabaseGuard.check(env)).anyMatch(v -> v.contains("more than one server"));
    }

    @Test
    void postgresDefaultUserAndMixedUsersFail() {
        MockEnvironment env = managed(DB).withProperty("spring.quartz.datasource.username", "postgres");
        assertThat(ManagedPreviewDatabaseGuard.check(env))
                .anyMatch(v -> v.startsWith("spring.quartz.datasource.username uses the 'postgres'"));
        env = managed(DB).withProperty("spring.datasource.username", "pr_dynamic_user");
        assertThat(ManagedPreviewDatabaseGuard.check(env)).anyMatch(v -> v.contains("more than one database user"));
    }

    @Test
    void schemaMutationAndSpringFlywayAndSingleTenantModeFail() {
        MockEnvironment env = managed(DB).withProperty("spring.jpa.hibernate.ddl-auto", "update")
                .withProperty("spring.flyway.enabled", "true").withProperty("app.multi-tenant.enabled", "false");
        assertThat(ManagedPreviewDatabaseGuard.check(env)).anyMatch(v -> v.contains("ddl-auto=update"))
                .anyMatch(v -> v.startsWith("spring.flyway.enabled must be false"))
                .anyMatch(v -> v.startsWith("app.multi-tenant.enabled must be true"));
    }

    @Test
    void defaultTenantOutsideManagedModeFails() {
        MockEnvironment env = new MockEnvironment().withProperty("app.preview.default-tenant", "dev");
        assertThat(ManagedPreviewDatabaseGuard.check(env)).singleElement().asString()
                .contains("only allowed for managed isolated previews");
        assertThat(ManagedPreviewDatabaseGuard.check(managed(DB).withProperty("app.preview.default-tenant", "dev")))
                .isEmpty();
    }

    @Test
    void sanitizeRemovesUrlsAndSecretsAndBoundsLength() {
        String raw = "boom jdbc:postgresql://h:5432/db?password=x password=hunter2 " + "y".repeat(2000);
        String clean = TenantMigrationHealthIndicator.sanitize(raw);
        assertThat(clean).doesNotContain("hunter2").doesNotContain("h:5432").contains("jdbc:<redacted>")
                .hasSize(TenantMigrationHealthIndicator.MAX_ERROR_LENGTH);
    }
}
