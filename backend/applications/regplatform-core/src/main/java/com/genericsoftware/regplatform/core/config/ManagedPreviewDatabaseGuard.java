package com.genericsoftware.regplatform.core.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.EnumerablePropertySource;
import org.springframework.core.env.Environment;
import org.springframework.core.env.PropertySource;
import org.springframework.stereotype.Component;

/**
 * Fails startup of a managed isolated PR preview ({@code PREVIEW_DB_MANAGED=true}) whose database routing is not fully
 * pointed at the preview's assigned database.
 *
 * <p>
 * Runs as a {@link BeanFactoryPostProcessor}, i.e. before any datasource bean is created, so a misrouted preview never
 * opens a connection to another database (for example the shared {@code pr_dynamic}). In managed mode it requires:
 *
 * <ul>
 * <li>an assigned database ({@code DB_NAME}) that is a preview database name ({@code pv_...}) and not a protected
 * database;</li>
 * <li>multi-tenant mode on (the tenant migrator owns the schema) and the Spring-managed Flyway off;</li>
 * <li>every resolvable {@code jdbc:} property (every tenant URL, the Quartz datasource, {@code spring.datasource.url}
 * and any auxiliary datasource) to name the assigned database on one server;</li>
 * <li>one database user for all of these connections;</li>
 * <li>Hibernate not mutating the schema ({@code ddl-auto} {@code none} or {@code validate}).</li>
 * </ul>
 *
 * <p>
 * In every mode it rejects {@code PREVIEW_DEFAULT_TENANT} unless managed preview mode is on. Error messages name
 * properties, database names and hosts only, never URLs with parameters or credentials.
 */
@Slf4j
@Component
public class ManagedPreviewDatabaseGuard implements BeanFactoryPostProcessor, EnvironmentAware {

    static final String MANAGED_KEY = "app.preview.db-managed";
    static final String DATABASE_KEY = "app.preview.database-name";
    static final String DEFAULT_TENANT_KEY = "app.preview.default-tenant";

    private static final Pattern PREVIEW_DATABASE = Pattern.compile("^pv_[a-z0-9_]{1,60}$");
    private static final Pattern POSTGRES_URL =
            Pattern.compile("^jdbc:postgresql://([^/?#;]+)/([^/?#;]*)([?#;].*)?$", Pattern.CASE_INSENSITIVE);
    private static final Set<String> PROTECTED =
            Set.of("pr_dynamic", "postgres", "prod", "keycloak", "regplatform", "template0", "template1");
    private static final Set<String> NON_MUTATING_DDL = Set.of("none", "validate");
    private static final List<String> USER_KEYS =
            List.of("spring.quartz.datasource.username", "spring.datasource.username");

    private Environment environment;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) {
        if (!(environment instanceof ConfigurableEnvironment configurable)) {
            return;
        }
        List<String> violations = check(configurable);
        if (!violations.isEmpty()) {
            String assigned = configurable.getProperty(DATABASE_KEY, "");
            String message = "Managed preview database check failed (PREVIEW_DB_MANAGED=true, assigned database '"
                    + assigned + "'):\n - " + String.join("\n - ", violations);
            log.error(message);
            throw new IllegalStateException(message);
        }
        if (configurable.getProperty(MANAGED_KEY, Boolean.class, false)) {
            log.info("Managed preview mode: all datasources point to assigned database '{}'",
                    configurable.getProperty(DATABASE_KEY));
        }
    }

    /**
     * Returns every violation of the managed preview routing rules (empty when compliant or not in managed mode).
     *
     * @param env the application environment
     * @return violations, in a stable order
     */
    static List<String> check(ConfigurableEnvironment env) {
        List<String> violations = new ArrayList<>();
        boolean managed = env.getProperty(MANAGED_KEY, Boolean.class, false);
        String defaultTenant = trimToNull(env.getProperty(DEFAULT_TENANT_KEY));

        if (!managed) {
            if (defaultTenant != null) {
                violations.add("PREVIEW_DEFAULT_TENANT (" + DEFAULT_TENANT_KEY
                        + ") is only allowed for managed isolated previews (PREVIEW_DB_MANAGED=true)");
            }
            return violations;
        }

        String assigned = trimToNull(env.getProperty(DATABASE_KEY));
        if (assigned == null) {
            violations.add("no assigned database: DB_NAME (" + DATABASE_KEY + ") is empty");
        } else if (isProtected(assigned)) {
            violations
                    .add("assigned database '" + assigned + "' is a protected/shared database, not a preview database");
        } else if (!PREVIEW_DATABASE.matcher(assigned).matches()) {
            violations.add("assigned database '" + assigned + "' is not a managed preview database name (pv_...)");
        }

        if (!env.getProperty("app.multi-tenant.enabled", Boolean.class, false)) {
            violations.add("app.multi-tenant.enabled must be true (MULTI_TENANT_ENABLED) so the tenant migrator runs");
        }
        if (env.getProperty("spring.flyway.enabled", Boolean.class, true)) {
            violations.add("spring.flyway.enabled must be false: the tenant migrator owns the schema");
        }
        String ddlAuto = trimToNull(env.getProperty("spring.jpa.hibernate.ddl-auto"));
        if (ddlAuto != null && !NON_MUTATING_DDL.contains(ddlAuto.toLowerCase(Locale.ROOT))) {
            violations.add("spring.jpa.hibernate.ddl-auto=" + ddlAuto
                    + " would let Hibernate mutate the schema; use none" + " or validate");
        }
        if (env.getProperty("spring.jpa.generate-ddl", Boolean.class, false)) {
            violations.add("spring.jpa.generate-ddl=true would let Hibernate mutate the schema");
        }

        Map<String, HybridTenantProperties.TenantConnectionConfig> tenants = Binder.get(env)
                .bind("app.multi-tenant.tenants",
                        Bindable.mapOf(String.class, HybridTenantProperties.TenantConnectionConfig.class))
                .orElse(Map.of());
        if (tenants.isEmpty()) {
            violations.add("no tenants configured (app.multi-tenant.tenants)");
        }

        Map<String, String> urls = new LinkedHashMap<>();
        Map<String, String> users = new LinkedHashMap<>();
        tenants.forEach((id, cfg) -> {
            urls.put("app.multi-tenant.tenants." + id + ".url", cfg.getUrl());
            users.put("app.multi-tenant.tenants." + id + ".username", cfg.getUsername());
        });
        collectJdbcProperties(env, urls, violations);
        for (String key : USER_KEYS) {
            users.put(key, env.getProperty(key));
        }

        Set<String> hosts = new LinkedHashSet<>();
        urls.forEach((key, url) -> checkUrl(key, url, assigned, hosts, violations));
        if (hosts.size() > 1) {
            violations.add("datasources point to more than one server: " + hosts);
        }

        Set<String> distinctUsers = new LinkedHashSet<>();
        users.forEach((key, user) -> {
            String u = trimToNull(user);
            if (u == null) {
                violations.add(key + " is empty");
            } else if ("postgres".equals(u)) {
                violations.add(key + " uses the 'postgres' superuser default; use the preview's scoped role");
            } else {
                distinctUsers.add(u);
            }
        });
        if (distinctUsers.size() > 1) {
            violations.add("datasources use more than one database user (" + String.join(", ", users.keySet())
                    + "); all must use the preview's scoped role");
        }
        return violations;
    }

    private static void collectJdbcProperties(ConfigurableEnvironment env, Map<String, String> urls,
            List<String> violations) {
        for (PropertySource<?> source : env.getPropertySources()) {
            if (!(source instanceof EnumerablePropertySource<?> enumerable)
                    || "configurationProperties".equals(source.getName())) {
                continue;
            }
            for (String name : enumerable.getPropertyNames()) {
                if (urls.containsKey(name) || isTenantUrlAlias(name)) {
                    continue;
                }
                Object raw = enumerable.getProperty(name);
                if (!(raw instanceof CharSequence)
                        || !raw.toString().trim().toLowerCase(Locale.ROOT).startsWith("jdbc:")
                                && !raw.toString().contains("${")) {
                    continue;
                }
                String value;
                try {
                    value = env.getProperty(name);
                } catch (IllegalArgumentException e) {
                    if (raw.toString().toLowerCase(Locale.ROOT).contains("jdbc:")) {
                        violations.add(name + " cannot be resolved (missing DB_HOST/DB_PORT/DB_NAME?)");
                    }
                    continue;
                }
                if (value != null && value.trim().toLowerCase(Locale.ROOT).startsWith("jdbc:")) {
                    urls.put(name, value);
                }
            }
        }
    }

    private static boolean isTenantUrlAlias(String name) {
        // Tenant URLs are already checked through the bound tenant map.
        return name.startsWith("app.multi-tenant.tenants.") && name.endsWith(".url");
    }

    private static void checkUrl(String key, String url, String assigned, Set<String> hosts, List<String> violations) {
        String value = trimToNull(url);
        if (value == null) {
            violations.add(key + " is empty");
            return;
        }
        Matcher m = POSTGRES_URL.matcher(value);
        if (!m.matches()) {
            violations.add(key + " is not a single-host PostgreSQL JDBC URL");
            return;
        }
        String host = m.group(1).toLowerCase(Locale.ROOT);
        String database = m.group(2);
        hosts.add(host);
        if (database.isEmpty()) {
            violations.add(key + " names no database (DB_NAME empty?)");
        } else if (assigned != null && !assigned.equals(database)) {
            violations.add(key + " points to database '" + database + "' instead of the assigned '" + assigned + "'");
        }
    }

    private static boolean isProtected(String database) {
        String d = database.toLowerCase(Locale.ROOT);
        return PROTECTED.contains(d) || d.startsWith("regplatform") || d.startsWith("template");
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
