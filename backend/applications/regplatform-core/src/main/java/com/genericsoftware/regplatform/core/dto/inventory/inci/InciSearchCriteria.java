package com.genericsoftware.regplatform.core.dto.inventory.inci;

import com.genericsoftware.regplatform.core.dto.common.TextSearchOperator;

import java.util.Optional;

/**
 * Search criteria for filtering INCI records with case-insensitive matching.
 *
 * <p>
 * All string filters support partial matching and are case-insensitive.
 *
 * @param text optional global text search across all fields (name, annexReference, usMonograph, comment, and inventory
 * sources unless overridden)
 * @param textOperator optional operator for text search (STARTS_WITH or CONTAINS), defaults to STARTS_WITH if not
 * provided
 * @param usInventorySource optional US inventory source filter (overrides global text for this field)
 * @param euInventorySource optional EU inventory source filter (overrides global text for this field)
 * @since 1.0
 */
public record InciSearchCriteria(Optional<String> text, Optional<TextSearchOperator> textOperator,
        Optional<String> usInventorySource, Optional<String> euInventorySource) {
}
