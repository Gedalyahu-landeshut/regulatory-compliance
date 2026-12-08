package com.genericsoftware.regplatform.core.dto.formula;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The sortable columns of the formulas list, mapping the CLIENT'S column id to the entity property path (MP-682).
 *
 * <p>
 * The contract is deliberately "the server accepts the client's column ids". The frontend table's column ids are the
 * public sort vocabulary of {@code GET /v1/formulas/search}, and this enum is the single place that translates them.
 * That keeps three entity-shape details out of the client:
 *
 * <ul>
 * <li>the audit field is {@code modifiedDate}, which the client calls {@code updatedAt};</li>
 * <li>a person's display string is {@code formulator.displayName}, not {@code formulator.name};</li>
 * <li>status order is {@code status.displayOrder}, not the status code.</li>
 * </ul>
 *
 * <p>
 * An unknown key resolves to {@link Optional#empty()} rather than throwing or guessing, so a stale or hand-typed
 * {@code sort} parameter degrades to the endpoint's default ordering instead of a 500 or an arbitrary column.
 *
 * <p>
 * {@code STATUS} sorts by {@code status.displayOrder} - the reference table's own workflow order. This is a DELIBERATE
 * visible change from the previous client-side behaviour, which sorted alphabetically by status CODE and so listed
 * {@code ARCHIVED} first and {@code VALIDATED_ACTIVE} last. Because formula statuses are admin-managed reference data,
 * an admin reordering them changes this sort - which is the intent of {@code display_order}.
 *
 * @since 1.0
 */
public enum FormulaSortKey {

    /** The formula's own code. */
    CODE("code", "code"),

    /** The formula's optional ERP / industrial-system code. */
    EXTERNAL_CODE("externalCode", "externalCode"),

    /** The formula's optional free-text name. */
    NAME("name", "name"),

    /** The parent Variant's code, reached through the variant join. */
    VARIANT("variant", "variant.code"),

    /** The grandparent Project's code, reached through the variant and project joins. */
    PROJECT("project", "variant.project.code"),

    /** The Project's Brand name, reached through the variant, project and brand joins. */
    BRAND("brand", "variant.project.brand.name"),

    /** The manufacturing site's name - the client sorts by the resolved name, while it filters by id. */
    SITE("site", "site.name"),

    /** The formulator's display name - again the resolved name, not the id. */
    FORMULATOR("formulator", "formulator.displayName"),

    /** The status reference row's workflow order; see the class note on why this is not the status code. */
    STATUS("status", "status.displayOrder"),

    /** The pre-mix flag, ordering {@code false} before {@code true}. */
    PREMIX("premix", "isPremix"),

    /** The last-modified audit timestamp, which the client calls {@code updatedAt}. */
    UPDATED_AT("updatedAt", "modifiedDate"),

    /**
     * The creation timestamp. Not a column the formulas table offers, but the endpoint's {@code @PageableDefault}
     * ordering ("newest first"), so it must resolve here or the default page would come back unordered.
     *
     * <p>
     * The only key that is not sorted by its property path alone (MP-702): the specification ranks formulas with no
     * creation date after every dated one, in either direction, and breaks equal creation times by {@link #CODE} in the
     * same direction as this key. That makes the order total and identical to the Variants list's "latest formula"
     * ({@code FormulaRepository#findLatestByVariantIdIn}). See {@code FormulaSpecification#applyOrderBy}.
     */
    CREATED_AT("createdDate", "createdDate");

    private static final Map<String, FormulaSortKey> BY_COLUMN_ID = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(key -> key.columnId.toLowerCase(), Function.identity()));

    private final String columnId;
    private final String propertyPath;

    FormulaSortKey(String columnId, String propertyPath) {
        this.columnId = columnId;
        this.propertyPath = propertyPath;
    }

    /**
     * Resolves a client column id to its sort key, case-insensitively.
     *
     * <p>
     * Also accepts the entity property path itself, so a caller that already knows the entity shape (or an older client
     * that sent {@code modifiedDate}) is not rejected.
     *
     * @param key the {@code sort} property the client sent
     * @return the matching sort key, or empty when the key is not sortable
     */
    public static Optional<FormulaSortKey> fromColumnId(String key) {
        if (key == null || key.isBlank()) {
            return Optional.empty();
        }
        String normalized = key.trim().toLowerCase();
        FormulaSortKey byColumnId = BY_COLUMN_ID.get(normalized);
        if (byColumnId != null) {
            return Optional.of(byColumnId);
        }
        return Arrays.stream(values()).filter(candidate -> candidate.propertyPath.toLowerCase().equals(normalized))
                .findFirst();
    }

    /**
     * The client-facing column id, as it appears in the {@code sort} request parameter.
     *
     * @return the column id
     */
    public String columnId() {
        return columnId;
    }

    /**
     * The entity property path this column sorts by, dot-separated for association navigation.
     *
     * @return the entity property path
     */
    public String propertyPath() {
        return propertyPath;
    }
}
