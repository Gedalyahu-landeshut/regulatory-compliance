package com.genericsoftware.regplatform.core.dto.inventory.impurity;

import com.genericsoftware.regplatform.core.dto.common.TextSearchOperator;

import java.util.Optional;

/**
 * Search criteria for filtering Impurity records with case-insensitive matching.
 *
 * <p>
 * Used internally by service and specification layers. All fields are wrapped in Optional to distinguish between null
 * (not provided) and empty (explicitly provided as empty).
 *
 * @param text optional text search across name, CAS numbers, and comment fields
 * @param textOperator optional operator for text search (STARTS_WITH or CONTAINS), defaults to STARTS_WITH if not
 * provided
 * @since 1.0
 */
public record ImpuritySearchCriteria(Optional<String> text, Optional<TextSearchOperator> textOperator) {
}
