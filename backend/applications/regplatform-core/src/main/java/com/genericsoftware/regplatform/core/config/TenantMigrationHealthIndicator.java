package com.genericsoftware.regplatform.core.config;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Health contributor {@code tenantMigrations}: reports whether the per-tenant Flyway migrations run by
 * {@link HybridFlywayConfig} have succeeded.
 *
 * <p>
 * It is part of the default {@code /actuator/health} group and of the {@code readiness} probe group
 * ({@code management.endpoint.health.group.readiness.include}), so the application is not reported ready while
 * migrations are pending or running, and stays not-ready after a failure. The {@code liveness} group does not include
 * it.
 *
 * <ul>
 * <li>{@code NOT_APPLICABLE} (UP): multi-tenant mode is off, so there is no tenant migrator</li>
 * <li>{@code PENDING} / {@code MIGRATING} (OUT_OF_SERVICE): migrations have not finished yet</li>
 * <li>{@code SUCCEEDED} (UP)</li>
 * <li>{@code FAILED} (DOWN): with a bounded, credential-free {@code error} detail</li>
 * </ul>
 */
@Component("tenantMigrationsHealthIndicator")
public class TenantMigrationHealthIndicator implements HealthIndicator {

    /** Maximum length of the error detail exposed through health. */
    static final int MAX_ERROR_LENGTH = 500;

    private static final Pattern JDBC_URL = Pattern.compile("jdbc:[^\\s'\"]+");
    private static final Pattern SECRET_ASSIGNMENT =
            Pattern.compile("(?i)(password|passwd|pwd|secret|token|credentials?)(\\s*[=:]\\s*)[^\\s,;'\"&]+");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    /** Migration state reported by this indicator. */
    public enum State {
        NOT_APPLICABLE, PENDING, MIGRATING, SUCCEEDED, FAILED
    }

    private volatile State state;
    private volatile int succeeded;
    private volatile int failed;
    private volatile String error;

    /**
     * Creates the indicator; the initial state is {@code PENDING} when the tenant migrator is active.
     *
     * @param environment used to read {@code app.multi-tenant.enabled}
     */
    @Autowired
    public TenantMigrationHealthIndicator(Environment environment) {
        this(environment.getProperty("app.multi-tenant.enabled", Boolean.class, false));
    }

    TenantMigrationHealthIndicator(boolean tenantMigratorActive) {
        this.state = tenantMigratorActive ? State.PENDING : State.NOT_APPLICABLE;
    }

    /** Marks migrations as running. */
    public void markMigrating() {
        state = State.MIGRATING;
    }

    /**
     * Marks all tenant migrations as succeeded.
     *
     * @param tenantCount number of migrated tenants
     */
    public void markSucceeded(int tenantCount) {
        succeeded = tenantCount;
        failed = 0;
        error = null;
        state = State.SUCCEEDED;
    }

    /**
     * Marks the migration run as failed.
     *
     * @param succeededCount number of tenants migrated successfully
     * @param failedCount number of failed tenants
     * @param rawError error summary; sanitized and truncated before being stored
     */
    public void markFailed(int succeededCount, int failedCount, String rawError) {
        succeeded = succeededCount;
        failed = failedCount;
        error = sanitize(rawError);
        state = State.FAILED;
    }

    /**
     * Returns the current state.
     *
     * @return migration state
     */
    public State getState() {
        return state;
    }

    /**
     * Returns the sanitized error, if any.
     *
     * @return bounded error text, or {@code null}
     */
    public String getError() {
        return error;
    }

    @Override
    public Health health() {
        State current = state;
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("state", current.name());
        if (current == State.SUCCEEDED || current == State.FAILED) {
            details.put("tenantsSucceeded", succeeded);
            details.put("tenantsFailed", failed);
        }
        if (current == State.FAILED && error != null) {
            details.put("error", error);
        }
        Health.Builder builder = switch (current) {
            case NOT_APPLICABLE, SUCCEEDED -> Health.up();
            case PENDING, MIGRATING -> Health.outOfService();
            case FAILED -> Health.down();
        };
        return builder.withDetails(details).build();
    }

    /**
     * Removes JDBC URLs and secret-looking assignments, collapses whitespace and truncates the text.
     *
     * @param raw raw error text
     * @return sanitized text (never {@code null})
     */
    static String sanitize(String raw) {
        if (raw == null || raw.isBlank()) {
            return "unknown error";
        }
        String text = JDBC_URL.matcher(raw).replaceAll("jdbc:<redacted>");
        text = SECRET_ASSIGNMENT.matcher(text).replaceAll("$1$2<redacted>");
        text = WHITESPACE.matcher(text).replaceAll(" ").trim();
        if (text.length() > MAX_ERROR_LENGTH) {
            text = text.substring(0, MAX_ERROR_LENGTH - 3) + "...";
        }
        return text;
    }
}
