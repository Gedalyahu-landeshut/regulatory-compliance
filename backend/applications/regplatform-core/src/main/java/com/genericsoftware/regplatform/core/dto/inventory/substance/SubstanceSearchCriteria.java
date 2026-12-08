package com.genericsoftware.regplatform.core.dto.inventory.substance;

import com.genericsoftware.regplatform.core.dto.common.TextSearchOperator;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Internal criteria for searching substances with multiple filter options.
 *
 * <p>
 * Used internally by service and specification layers. All fields are wrapped in Optional to distinguish between null
 * (not provided) and empty (explicitly provided as empty).
 *
 * @param text optional text search across EU name, US name, and CAS numbers
 * @param textOperator optional operator for text search (STARTS_WITH or CONTAINS)
 * @param classIds optional list of class UUIDs to filter by
 * @param functionIds optional list of function UUIDs to filter by
 * @param familyIds optional list of family UUIDs to filter by
 * @param allergens26 optional boolean to filter by allergen status
 * @since 1.0
 */
public record SubstanceSearchCriteria(Optional<String> text, Optional<TextSearchOperator> textOperator,
        Optional<List<UUID>> classIds, Optional<List<UUID>> functionIds, Optional<List<UUID>> familyIds,
        Optional<Boolean> allergens26) {
}
