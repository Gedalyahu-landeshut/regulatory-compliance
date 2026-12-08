package com.genericsoftware.regplatform.core.dto.inventory.substance;

import com.genericsoftware.regplatform.core.dto.common.TextSearchOperator;

import java.util.List;
import java.util.UUID;

/**
 * Request DTO for searching substances with multiple filter criteria.
 *
 * <p>
 * All fields are optional to allow flexible filtering. The text field searches across EU name and US name. The ID
 * fields filter by specific reference data associations.
 *
 * <p>
 * Example request:
 *
 * <pre>
 * POST /v1/substances/search
 * {
 *   "text": "aqua",
 *   "textOperator": "STARTS_WITH",
 *   "classIds": ["uuid1", "uuid2"],
 *   "functionIds": ["uuid3"],
 *   "familyIds": ["uuid4"],
 *   "allergens26": true
 * }
 * </pre>
 *
 * @param text optional text search across EU name and US name
 * @param textOperator optional operator for text search (STARTS_WITH or CONTAINS), defaults to STARTS_WITH if not
 * provided
 * @param classIds optional list of class UUIDs to filter by
 * @param functionIds optional list of function UUIDs to filter by
 * @param familyIds optional list of family UUIDs to filter by
 * @param allergens26 optional boolean to filter by allergen status
 * @since 1.0
 */
public record SubstanceSearchRequest(String text, TextSearchOperator textOperator, List<UUID> classIds,
        List<UUID> functionIds, List<UUID> familyIds, Boolean allergens26) {
}
