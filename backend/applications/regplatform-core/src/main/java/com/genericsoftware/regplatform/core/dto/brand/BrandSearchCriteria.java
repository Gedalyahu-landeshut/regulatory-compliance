package com.genericsoftware.regplatform.core.dto.brand;

import com.genericsoftware.regplatform.core.dto.common.TextSearchOperator;

import java.util.Optional;
import java.util.UUID;

/**
 * Search criteria for filtering brands.
 *
 * @param text search text to match against brand name or brand code (case-insensitive)
 * @param textOperator operator for text search (STARTS_WITH or CONTAINS)
 * @param brandTypeId filter by brand type ID
 * @param includeArchived include archived brands in results (default false)
 * @since 1.0
 */
public record BrandSearchCriteria(Optional<String> text, Optional<TextSearchOperator> textOperator,
        Optional<UUID> brandTypeId, Optional<Boolean> includeArchived) {
}
