package com.genericsoftware.regplatform.core.service.inventory.substance;

import java.util.Map;

/**
 * Maps SubstanceResponse DTO field names to Substance entity property paths for sorting.
 *
 * <p>
 * The SubstanceResponse DTO exposes flattened fields (euName, usName as Strings), but the Substance entity has these
 * as @ManyToOne relationships to Inci objects. This mapping translates frontend sort fields to correct JPA property
 * paths.
 *
 * <p>
 * Example mappings:
 * <ul>
 * <li>"euName" (DTO field) → "euName.name" (entity path to Inci.name)</li>
 * <li>"usName" (DTO field) → "usName.name" (entity path to Inci.name)</li>
 * </ul>
 *
 * <p>
 * Package-private: Only SubstanceService should use this mapping.
 *
 * @since 1.0
 */
final class SubstanceSortMapping {

    private SubstanceSortMapping() {
        // Prevent instantiation
    }

    /**
     * Field name mappings from SubstanceResponse (DTO) to Substance entity paths.
     */
    private static final Map<String, String> FIELD_MAPPINGS = Map.of("euName", "euName.name", "usName", "usName.name");

    /**
     * Translates a DTO field name to its entity property path.
     *
     * <p>
     * If no mapping exists, returns the original property name unchanged. This allows sorting by direct entity fields
     * (id, allergens26, createdDate, etc.) to work without explicit mappings.
     *
     * @param dtoFieldName the field name from SubstanceResponse DTO
     * @return the corresponding entity property path, or original name if no mapping exists
     */
    static String toEntityPath(String dtoFieldName) {
        return FIELD_MAPPINGS.getOrDefault(dtoFieldName, dtoFieldName);
    }
}
