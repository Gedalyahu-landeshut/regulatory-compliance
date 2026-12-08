package com.genericsoftware.regplatform.core.config;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import javax.sql.DataSource;
import org.flywaydb.core.api.configuration.FluentConfiguration;

/**
 * The single, explicit Flyway policy applied to every Flyway instance in the application: the Spring-managed instance
 * (via a {@code FlywayConfigurationCustomizer}) and every programmatic per-tenant instance in
 * {@link HybridFlywayConfig}.
 *
 * <p>
 * One policy for every environment: {@code outOfOrder=true}, {@code validateOnMigrate=true},
 * {@code cleanDisabled=true}. Persistent environments get it through configuration defaults, not per-environment
 * divergence. Out-of-order is what makes timestamped migrations that merge in a different order than they were
 * generated get applied instead of silently ignored; validation is what makes any ignored, failed or checksum-changed
 * migration fail startup instead of being skipped. The only switch is {@code FLYWAY_OUT_OF_ORDER=false}
 * ({@code spring.flyway.out-of-order}), to keep an environment whose schema history is not yet verified consistent
 * blocked; it must never be used to hide a failure.
 *
 * <p>
 * Environment differences:
 *
 * <table>
 * <caption>Effective values</caption>
 * <tr>
 * <th>Setting</th>
 * <th>Persistent environments (default)</th>
 * <th>Managed isolated preview ({@code PREVIEW_DB_MANAGED=true})</th>
 * </tr>
 * <tr>
 * <td>outOfOrder</td>
 * <td>{@code spring.flyway.out-of-order}, default <b>true</b></td>
 * <td>{@code spring.flyway.out-of-order}, default <b>true</b></td>
 * </tr>
 * <tr>
 * <td>validateOnMigrate</td>
 * <td colspan="2">always true; an explicit false fails startup</td>
 * </tr>
 * <tr>
 * <td>cleanDisabled</td>
 * <td colspan="2">always true; an explicit false fails startup</td>
 * </tr>
 * <tr>
 * <td>baselineOnMigrate</td>
 * <td>{@code spring.flyway.baseline-on-migrate} (as configured today)</td>
 * <td>always false: a fresh preview database installs from the first migration, and a non-empty schema without history
 * fails instead of being silently baselined</td>
 * </tr>
 * <tr>
 * <td>exitOnFailure</td>
 * <td>{@code app.flyway.exit-on-failure}, default true (startup fails, as before)</td>
 * <td>{@code app.flyway.exit-on-failure}, default false (the pod stays up with readiness DOWN and a bounded error)</td>
 * </tr>
 * </table>
 *
 * <p>
 * <b>Temporary legacy exception.</b> The legacy shared previews all migrate the one shared {@code pr_dynamic} database,
 * where one PR's applied timestamped migration is "missing" for every other PR; with validation on they would break
 * each other. Only there, and only when {@code PREVIEW_MODE=shared-legacy} is set, {@code validateOnMigrate=false} is
 * accepted: the configured database ({@code DB_NAME}) must be exactly {@code pr_dynamic}, managed preview mode must be
 * off, and {@link #verifyTarget(DataSource)} checks the actual connection's {@code current_database()} before any
 * migration. Every other combination still fails startup. Clean stays disabled. This exists only until those previews
 * are switched to managed isolated databases.
 *
 * @param outOfOrder whether a pending migration with a lower version than the latest applied one is applied
 * @param validateOnMigrate whether checksums and resolved/applied migrations are validated before migrating
 * @param baselineOnMigrate whether a non-empty schema without a history table is baselined
 * @param baselineVersion baseline version used when baselining
 * @param locations migration locations (identical for every Flyway instance)
 * @param table schema history table name
 * @param exitOnFailure whether a tenant migration failure aborts application startup
 * @param managedPreview whether managed isolated preview mode is active
 * @param legacySharedPreview whether the temporary legacy shared-preview exception (validation off on pr_dynamic) is
 * active
 */
public record EffectiveFlywayPolicy(boolean outOfOrder, boolean validateOnMigrate, boolean baselineOnMigrate,
        String baselineVersion, List<String> locations, String table, boolean exitOnFailure, boolean managedPreview,
        boolean legacySharedPreview) {

    /** Clean is never allowed, in any environment. */
    public static final boolean CLEAN_DISABLED = true;

    static final String DEFAULT_LOCATION = "classpath:db/migration";
    static final String DEFAULT_TABLE = "flyway_schema_history";
    static final String DEFAULT_BASELINE_VERSION = "0";

    /** {@code PREVIEW_MODE} value of the legacy shared previews. */
    public static final String LEGACY_SHARED_MODE = "shared-legacy";
    /** The only database the legacy exception may target. */
    public static final String LEGACY_SHARED_DATABASE = "pr_dynamic";
    /** Startup warning while the legacy exception is active. */
    public static final String LEGACY_WARNING = "LEGACY SHARED PREVIEW MODE (PREVIEW_MODE=shared-legacy, database "
            + "pr_dynamic): Flyway validateOnMigrate=false. Ignored, missing or modified migrations are NOT detected. "
            + "This exists only until the preview is switched to a managed isolated database.";

    /**
     * Resolves the effective policy from the configured values.
     *
     * @param properties raw {@code spring.flyway.*} values
     * @param managedPreview whether {@code PREVIEW_DB_MANAGED=true}
     * @param exitOnFailure raw {@code app.flyway.exit-on-failure}, or {@code null} when unset
     * @return the effective policy
     * @throws IllegalStateException if the configuration contradicts the policy (clean enabled, or validation disabled)
     */
    public static EffectiveFlywayPolicy resolve(FlywayPolicyProperties properties, boolean managedPreview,
            Boolean exitOnFailure) {
        return resolve(properties, managedPreview, exitOnFailure, null, null);
    }

    /**
     * Resolves the effective policy, including the temporary legacy shared-preview exception.
     *
     * @param properties raw {@code spring.flyway.*} values
     * @param managedPreview whether {@code PREVIEW_DB_MANAGED=true}
     * @param exitOnFailure raw {@code app.flyway.exit-on-failure}, or {@code null} when unset
     * @param previewMode raw {@code app.preview.mode} ({@code PREVIEW_MODE}), or {@code null}/blank when unset
     * @param databaseName the configured database ({@code DB_NAME}), or {@code null}
     * @return the effective policy
     * @throws IllegalStateException if the configuration contradicts the policy
     */
    public static EffectiveFlywayPolicy resolve(FlywayPolicyProperties properties, boolean managedPreview,
            Boolean exitOnFailure, String previewMode, String databaseName) {
        FlywayPolicyProperties p =
                properties != null ? properties : new FlywayPolicyProperties(null, null, null, null, null, null, null);

        if (Boolean.FALSE.equals(p.cleanDisabled())) {
            throw new IllegalStateException("spring.flyway.clean-disabled=false is not allowed: Flyway clean must stay "
                    + "disabled in every environment. Remove SPRING_FLYWAY_CLEAN_DISABLED.");
        }
        String mode = previewMode != null ? previewMode.trim() : "";
        boolean legacyMarker = LEGACY_SHARED_MODE.equals(mode);
        if (!mode.isEmpty() && !legacyMarker) {
            throw new IllegalStateException(
                    "PREVIEW_MODE=" + mode + " is not a known preview mode (only " + LEGACY_SHARED_MODE + " exists).");
        }
        if (legacyMarker && managedPreview) {
            throw new IllegalStateException("PREVIEW_MODE=" + LEGACY_SHARED_MODE + " cannot be combined with "
                    + "PREVIEW_DB_MANAGED=true: managed isolated previews always validate.");
        }
        String db = databaseName != null ? databaseName.trim() : "";
        if (legacyMarker && !LEGACY_SHARED_DATABASE.equals(db)) {
            throw new IllegalStateException("PREVIEW_MODE=" + LEGACY_SHARED_MODE + " is allowed only with DB_NAME="
                    + LEGACY_SHARED_DATABASE + " (configured: '" + db + "').");
        }
        boolean legacy = legacyMarker && Boolean.FALSE.equals(p.validateOnMigrate());
        if (Boolean.FALSE.equals(p.validateOnMigrate()) && !legacy) {
            throw new IllegalStateException("spring.flyway.validate-on-migrate=false is not allowed in any "
                    + "environment: remove SPRING_FLYWAY_VALIDATE_ON_MIGRATE. Validation is what turns an ignored, "
                    + "failed or modified migration into a startup failure.");
        }

        boolean outOfOrder = p.outOfOrder() == null || p.outOfOrder();
        boolean validate = !legacy;
        boolean baseline = !managedPreview && p.baselineOnMigrate() != null && p.baselineOnMigrate();
        String baselineVersion =
                p.baselineVersion() != null && !p.baselineVersion().isBlank() ? p.baselineVersion().trim()
                        : DEFAULT_BASELINE_VERSION;
        List<String> locations = p.locations() != null && !p.locations().isEmpty() ? List.copyOf(p.locations())
                : List.of(DEFAULT_LOCATION);
        String table = p.table() != null && !p.table().isBlank() ? p.table().trim() : DEFAULT_TABLE;
        boolean exit = exitOnFailure != null ? exitOnFailure : !managedPreview;

        return new EffectiveFlywayPolicy(outOfOrder, validate, baseline, baselineVersion, locations, table, exit,
                managedPreview, legacy);
    }

    /**
     * Verifies, on the actual connection, that a migration with validation off targets {@code pr_dynamic}. A no-op
     * unless the legacy exception is active.
     *
     * @param dataSource the datasource the Flyway instance will migrate
     * @throws IllegalStateException if the target is not {@code pr_dynamic} or cannot be read
     */
    public void verifyTarget(DataSource dataSource) {
        if (!legacySharedPreview) {
            return;
        }
        String actual;
        try (Connection c = dataSource.getConnection();
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("select current_database()")) {
            actual = rs.next() ? rs.getString(1) : null;
        } catch (SQLException e) {
            throw new IllegalStateException("Legacy shared preview: cannot read the migration target database; "
                    + "refusing to migrate with validation off.", e);
        }
        if (!LEGACY_SHARED_DATABASE.equals(actual)) {
            throw new IllegalStateException("Legacy shared preview: the migration target database is '" + actual
                    + "', not " + LEGACY_SHARED_DATABASE + "; refusing to migrate with validation off.");
        }
    }

    /**
     * Applies the ordering, validation, clean-protection and baseline settings. Used for the Spring-managed instance,
     * whose locations and table already come from the same {@code spring.flyway.*} keys.
     *
     * @param configuration the Flyway configuration to adjust
     * @return the same configuration
     */
    public FluentConfiguration applyPolicy(FluentConfiguration configuration) {
        return configuration.outOfOrder(outOfOrder).validateOnMigrate(validateOnMigrate).cleanDisabled(CLEAN_DISABLED)
                .baselineOnMigrate(baselineOnMigrate).baselineVersion(baselineVersion);
    }

    /**
     * Applies the full policy, including locations and history table. Used for every programmatic Flyway instance.
     *
     * @param configuration the Flyway configuration to adjust
     * @return the same configuration
     */
    public FluentConfiguration applyAll(FluentConfiguration configuration) {
        return applyPolicy(configuration).locations(locations.toArray(new String[0])).table(table);
    }

    /**
     * Returns a one-line, credential-free description for startup logs.
     *
     * @return policy summary
     */
    public String describe() {
        return String.format(
                "outOfOrder=%s, validateOnMigrate=%s, cleanDisabled=%s, baselineOnMigrate=%s, baselineVersion=%s, "
                        + "locations=%s, table=%s, exitOnFailure=%s, managedPreview=%s, legacySharedPreview=%s",
                outOfOrder, validateOnMigrate, CLEAN_DISABLED, baselineOnMigrate, baselineVersion, locations, table,
                exitOnFailure, managedPreview, legacySharedPreview);
    }
}
