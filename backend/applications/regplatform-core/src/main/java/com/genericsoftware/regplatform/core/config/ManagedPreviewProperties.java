package com.genericsoftware.regplatform.core.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings for a managed isolated PR preview (one dedicated database per PR, provisioned by the trusted preview
 * lifecycle).
 *
 * <p>
 * Only the trusted preview templates set {@code PREVIEW_DB_MANAGED=true}. Every other environment (production, staging,
 * the legacy shared {@code pr_dynamic} previews, local development) leaves it unset and keeps today's behavior.
 *
 * @param dbManaged {@code app.preview.db-managed} / env {@code PREVIEW_DB_MANAGED}: enables managed isolated preview
 * mode (strict datasource routing checks, validation on, out-of-order on by default, no baseline)
 * @param databaseName {@code app.preview.database-name} / env {@code DB_NAME}: the database assigned to this preview;
 * every JDBC URL of the application must point to it
 * @param defaultTenant {@code app.preview.default-tenant} / env {@code PREVIEW_DEFAULT_TENANT}: optional tenant used
 * when a signed-in user's token carries no {@code tenant_id} claim; allowed only in managed preview mode
 */
@ConfigurationProperties(prefix = "app.preview")
public record ManagedPreviewProperties(boolean dbManaged, String databaseName, String defaultTenant) {

    /**
     * Returns the default tenant if one is configured and managed preview mode is active.
     *
     * @return the default tenant id, or {@code null}
     */
    public String effectiveDefaultTenant() {
        return dbManaged && defaultTenant != null && !defaultTenant.isBlank() ? defaultTenant.trim() : null;
    }
}
