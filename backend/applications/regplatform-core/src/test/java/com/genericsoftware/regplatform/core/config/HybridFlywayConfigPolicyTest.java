package com.genericsoftware.regplatform.core.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.Location;
import org.flywaydb.core.api.configuration.FluentConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.health.Status;

/**
 * Regression: the programmatic per-tenant Flyway (and the Spring-managed one) must receive the configured outOfOrder,
 * validation and clean-protection values. {@code spring.flyway.*} never reaches a Java-created Flyway on its own.
 */
class HybridFlywayConfigPolicyTest {

    private static final DataSource DS = mock(DataSource.class);

    private static FlywayPolicyProperties props(Boolean outOfOrder, Boolean validate, Boolean baseline) {
        return new FlywayPolicyProperties(outOfOrder, validate, null, baseline, "000",
                List.of("classpath:db/migration"), "flyway_schema_history");
    }

    private static HybridFlywayConfig migrator(EffectiveFlywayPolicy policy, TenantMigrationHealthIndicator status) {
        HybridTenantProperties tenants = new HybridTenantProperties();
        tenants.setEnabled(true);
        Map<String, HybridTenantProperties.TenantConnectionConfig> map = new LinkedHashMap<>();
        for (String id : List.of("dev", "test")) {
            HybridTenantProperties.TenantConnectionConfig c = new HybridTenantProperties.TenantConnectionConfig();
            c.setUrl("jdbc:postgresql://db:5432/pv_1_42_abcd1234");
            c.setSchema(id.equals("dev") ? "regplatform_dev" : "test");
            c.setUsername("u");
            c.setPassword("p");
            map.put(id, c);
        }
        tenants.setTenants(map);
        return new HybridFlywayConfig(tenants, policy, status);
    }

    @Test
    void customTenantMigratorReceivesExplicitOutOfOrderValidateAndCleanDisabled() {
        EffectiveFlywayPolicy policy = EffectiveFlywayPolicy.resolve(props(true, true, true), false, null);

        FluentConfiguration cfg =
                migrator(policy, new TenantMigrationHealthIndicator(true)).configureTenantFlyway(DS, "regplatform_dev");

        assertThat(cfg.isOutOfOrder()).isTrue();
        assertThat(cfg.isValidateOnMigrate()).isTrue();
        assertThat(cfg.isCleanDisabled()).isTrue();
        assertThat(cfg.isBaselineOnMigrate()).isTrue();
        assertThat(cfg.getBaselineVersion().getVersion()).isEqualTo("000");
        assertThat(cfg.getSchemas()).containsExactly("regplatform_dev");
        assertThat(cfg.getTable()).isEqualTo("flyway_schema_history");
        assertThat(cfg.getLocations()).extracting(Location::getDescriptor).containsExactly("classpath:db/migration");
    }

    @Test
    void persistentDefaultIsOutOfOrderWithValidationOnAndStillExitsOnFailure() {
        EffectiveFlywayPolicy policy = EffectiveFlywayPolicy.resolve(props(null, null, true), false, null);

        FluentConfiguration cfg =
                migrator(policy, new TenantMigrationHealthIndicator(true)).configureTenantFlyway(DS, "test");

        assertThat(cfg.isOutOfOrder()).isTrue();
        assertThat(cfg.isValidateOnMigrate()).isTrue();
        assertThat(cfg.isCleanDisabled()).isTrue();
        assertThat(cfg.isBaselineOnMigrate()).isTrue();
        assertThat(policy.exitOnFailure()).isTrue();
    }

    @Test
    void persistentEnvironmentRejectsDisabledValidation() {
        assertThatThrownBy(() -> EffectiveFlywayPolicy.resolve(props(null, false, true), false, null))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("validate-on-migrate=false");
    }

    @Test
    void explicitOutOfOrderOffSwitchIsHonouredAndDescribedInTheStartupLog() {
        EffectiveFlywayPolicy policy = EffectiveFlywayPolicy.resolve(props(false, null, true), false, null);

        assertThat(policy.outOfOrder()).isFalse();
        assertThat(policy.validateOnMigrate()).isTrue();
        assertThat(policy.describe()).contains("outOfOrder=false", "validateOnMigrate=true", "cleanDisabled=true")
                .doesNotContain("password");
    }

    @Test
    void managedPreviewDefaultsToOutOfOrderValidationOnAndNoBaseline() {
        EffectiveFlywayPolicy policy = EffectiveFlywayPolicy.resolve(props(null, null, true), true, null);

        FluentConfiguration cfg =
                migrator(policy, new TenantMigrationHealthIndicator(true)).configureTenantFlyway(DS, "regplatform_dev");

        assertThat(cfg.isOutOfOrder()).isTrue();
        assertThat(cfg.isValidateOnMigrate()).isTrue();
        assertThat(cfg.isCleanDisabled()).isTrue();
        assertThat(cfg.isBaselineOnMigrate()).isFalse();
        assertThat(policy.exitOnFailure()).isFalse();
    }

    @Test
    void managedPreviewHonoursExplicitOutOfOrderOff() {
        EffectiveFlywayPolicy policy = EffectiveFlywayPolicy.resolve(props(false, null, null), true, null);
        assertThat(policy.outOfOrder()).isFalse();
    }

    @Test
    void managedPreviewRejectsDisabledValidation() {
        assertThatThrownBy(() -> EffectiveFlywayPolicy.resolve(props(null, false, null), true, null))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("validate-on-migrate=false");
    }

    @Test
    void cleanCanNeverBeEnabled() {
        FlywayPolicyProperties p = new FlywayPolicyProperties(null, null, false, null, null, null, null);
        assertThatThrownBy(() -> EffectiveFlywayPolicy.resolve(p, false, null))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("clean-disabled=false");
    }

    @Test
    void springManagedFlywayGetsTheSamePolicyThroughTheCustomizer() {
        EffectiveFlywayPolicy policy = EffectiveFlywayPolicy.resolve(props(true, true, false), false, null);
        FluentConfiguration cfg = Flyway.configure().cleanDisabled(false).outOfOrder(false);

        new FlywayPolicyConfig().effectiveFlywayPolicyCustomizer(policy).customize(cfg);

        assertThat(cfg.isOutOfOrder()).isTrue();
        assertThat(cfg.isValidateOnMigrate()).isTrue();
        assertThat(cfg.isCleanDisabled()).isTrue();
        assertThat(cfg.isBaselineOnMigrate()).isFalse();
    }

    @Test
    void failureKeepsReadinessDownWithBoundedErrorAndStaysUpInManagedPreview() {
        EffectiveFlywayPolicy policy = EffectiveFlywayPolicy.resolve(props(null, null, null), true, null);
        TenantMigrationHealthIndicator status = new TenantMigrationHealthIndicator(true);
        HybridFlywayConfig migrator = failingFor("test", policy, status);

        assertThat(status.health().getStatus()).isEqualTo(Status.OUT_OF_SERVICE);
        migrator.migrateTenantSchemas(null);

        assertThat(status.getState()).isEqualTo(TenantMigrationHealthIndicator.State.FAILED);
        assertThat(status.health().getStatus()).isEqualTo(Status.DOWN);
        assertThat(status.health().getDetails()).containsEntry("tenantsSucceeded", 1).containsEntry("tenantsFailed", 1);
        assertThat(status.getError()).contains("tenant 'test'").contains("Migration V20261019.1 failed")
                .doesNotContain("s3cr3t").doesNotContain("pv_1_42_abcd1234");
    }

    @Test
    void failureAbortsStartupOutsideManagedPreviewAndStillReportsDown() {
        EffectiveFlywayPolicy policy = EffectiveFlywayPolicy.resolve(props(null, null, null), false, null);
        TenantMigrationHealthIndicator status = new TenantMigrationHealthIndicator(true);

        assertThatThrownBy(() -> failingFor("dev", policy, status).migrateTenantSchemas(null))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("1 tenant(s)");
        assertThat(status.health().getStatus()).isEqualTo(Status.DOWN);
    }

    @Test
    void successMarksReadinessUp() {
        EffectiveFlywayPolicy policy = EffectiveFlywayPolicy.resolve(props(null, null, null), true, null);
        TenantMigrationHealthIndicator status = new TenantMigrationHealthIndicator(true);
        HybridFlywayConfig migrator = new HybridFlywayConfig(tenants(), policy, status) {
            @Override
            void migrateTenantSchema(String tenantId, HybridTenantProperties.TenantConnectionConfig config) {
                // no-op success
            }
        };

        migrator.migrateTenantSchemas(null);

        assertThat(status.health().getStatus()).isEqualTo(Status.UP);
        assertThat(status.health().getDetails()).containsEntry("state", "SUCCEEDED").containsEntry("tenantsSucceeded",
                2);
    }

    @Test
    void notApplicableWhenMultiTenantDisabled() {
        assertThat(new TenantMigrationHealthIndicator(false).health().getStatus()).isEqualTo(Status.UP);
    }

    private static HybridTenantProperties tenants() {
        HybridTenantProperties tenants = new HybridTenantProperties();
        Map<String, HybridTenantProperties.TenantConnectionConfig> map = new LinkedHashMap<>();
        map.put("dev", new HybridTenantProperties.TenantConnectionConfig());
        map.put("test", new HybridTenantProperties.TenantConnectionConfig());
        tenants.setTenants(map);
        return tenants;
    }

    private static HybridFlywayConfig failingFor(String failingTenant, EffectiveFlywayPolicy policy,
            TenantMigrationHealthIndicator status) {
        return new HybridFlywayConfig(tenants(), policy, status) {
            @Override
            void migrateTenantSchema(String tenantId, HybridTenantProperties.TenantConnectionConfig config) {
                if (tenantId.equals(failingTenant)) {
                    throw new IllegalStateException(
                            "Migration V20261019.1 failed on "
                                    + "jdbc:postgresql://db:5432/pv_1_42_abcd1234?user=x&password=s3cr3t",
                            new RuntimeException("password=s3cr3t"));
                }
            }
        };
    }

    // ---- temporary legacy shared-preview exception (validation off only on pr_dynamic) ----------------------------

    private static FlywayPolicyProperties props(Boolean validate, Boolean cleanDisabled) {
        return new FlywayPolicyProperties(null, validate, cleanDisabled, null, "000", List.of("classpath:db/migration"),
                "flyway_schema_history");
    }

    private static DataSource targeting(String database) throws SQLException {
        DataSource ds = mock(DataSource.class);
        Connection c = mock(Connection.class);
        Statement st = mock(Statement.class);
        ResultSet rs = mock(ResultSet.class);
        when(ds.getConnection()).thenReturn(c);
        when(c.createStatement()).thenReturn(st);
        when(st.executeQuery(anyString())).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getString(1)).thenReturn(database);
        return ds;
    }

    private static EffectiveFlywayPolicy legacy() {
        return EffectiveFlywayPolicy.resolve(props(false, null), false, null, "shared-legacy", "pr_dynamic");
    }

    @Test
    void legacySharedPreviewOnPrDynamicMayDisableValidationButNeverClean() {
        EffectiveFlywayPolicy policy = legacy();
        assertThat(policy.legacySharedPreview()).isTrue();
        assertThat(policy.validateOnMigrate()).isFalse();
        FluentConfiguration c = policy.applyAll(Flyway.configure().dataSource(DS));
        assertThat(c.isValidateOnMigrate()).isFalse();
        assertThat(c.isCleanDisabled()).isTrue();
        assertThat(policy.describe()).contains("legacySharedPreview=true");
        assertThat(EffectiveFlywayPolicy.LEGACY_WARNING).isEqualTo("LEGACY SHARED PREVIEW MODE "
                + "(PREVIEW_MODE=shared-legacy, database pr_dynamic): Flyway validateOnMigrate=false. Ignored, missing "
                + "or modified migrations are NOT detected. This exists only until the preview is switched to a "
                + "managed isolated database.");
    }

    @Test
    void legacyMarkerWithAnotherDatabaseFailsStartup() {
        for (String db : List.of("regplatform_dev", "regplatform", "prod", "pr_dynamic_x", "", "PR_DYNAMIC")) {
            assertThatThrownBy(
                    () -> EffectiveFlywayPolicy.resolve(props(false, null), false, null, "shared-legacy", db)).as(db)
                    .isInstanceOf(IllegalStateException.class).hasMessageContaining("DB_NAME=pr_dynamic");
        }
        assertThatThrownBy(() -> EffectiveFlywayPolicy.resolve(props(false, null), false, null, "shared-legacy", null))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void legacyMarkerInManagedPreviewFailsStartup() {
        assertThatThrownBy(
                () -> EffectiveFlywayPolicy.resolve(props(false, null), true, null, "shared-legacy", "pr_dynamic"))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("PREVIEW_DB_MANAGED");
    }

    @Test
    void unknownPreviewModeFailsStartup() {
        assertThatThrownBy(() -> EffectiveFlywayPolicy.resolve(props(null, null), false, null, "legacy", "pr_dynamic"))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("not a known preview mode");
    }

    @Test
    void disabledValidationWithoutTheMarkerStillFailsEvenOnPrDynamic() {
        assertThatThrownBy(() -> EffectiveFlywayPolicy.resolve(props(false, null), false, null, null, "pr_dynamic"))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("validate-on-migrate=false");
    }

    @Test
    void legacyMarkerNeverAllowsClean() {
        assertThatThrownBy(
                () -> EffectiveFlywayPolicy.resolve(props(false, false), false, null, "shared-legacy", "pr_dynamic"))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("clean-disabled");
    }

    @Test
    void legacyMarkerWithValidationLeftOnKeepsValidating() {
        EffectiveFlywayPolicy policy =
                EffectiveFlywayPolicy.resolve(props(null, null), false, null, "shared-legacy", "pr_dynamic");
        assertThat(policy.validateOnMigrate()).isTrue();
        assertThat(policy.legacySharedPreview()).isFalse();
    }

    @Test
    void legacyExceptionVerifiesTheActualTargetDatabase() throws SQLException {
        EffectiveFlywayPolicy policy = legacy();
        policy.verifyTarget(targeting("pr_dynamic"));
        assertThatThrownBy(() -> policy.verifyTarget(targeting("regplatform_dev")))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("'regplatform_dev', not pr_dynamic");
        DataSource broken = mock(DataSource.class);
        when(broken.getConnection()).thenThrow(new SQLException("down"));
        assertThatThrownBy(() -> policy.verifyTarget(broken)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void normalPolicyNeverOpensAConnectionToVerify() {
        DataSource ds = mock(DataSource.class);
        EffectiveFlywayPolicy.resolve(props(null, null), false, null).verifyTarget(ds);
        verifyNoInteractions(ds);
    }

    @Test
    void springManagedFlywayRefusesAWrongTargetInLegacyMode() throws SQLException {
        var customizer = new FlywayPolicyConfig().effectiveFlywayPolicyCustomizer(legacy());
        FluentConfiguration wrong = Flyway.configure().dataSource(targeting("regplatform"));
        assertThatThrownBy(() -> customizer.customize(wrong)).isInstanceOf(IllegalStateException.class);
        FluentConfiguration right = Flyway.configure().dataSource(targeting("pr_dynamic"));
        customizer.customize(right);
        assertThat(right.isValidateOnMigrate()).isFalse();
        assertThat(right.isCleanDisabled()).isTrue();
    }
}
