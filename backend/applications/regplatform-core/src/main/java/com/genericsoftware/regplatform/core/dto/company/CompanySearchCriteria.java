package com.genericsoftware.regplatform.core.dto.company;

import com.genericsoftware.regplatform.core.dto.common.TextSearchOperator;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Search criteria for filtering companies.
 *
 * <p>
 * All fields wrapped in Optional to distinguish between "not provided" and "provided with value".
 *
 * @param text search text to match against company name (case-insensitive)
 * @param textOperator operator for text search (STARTS_WITH or CONTAINS)
 * @param companyTypeIds filter by company type IDs
 * @param active filter by active status
 * @since 1.0
 */
public record CompanySearchCriteria(Optional<String> text, Optional<TextSearchOperator> textOperator,
        Optional<Set<UUID>> companyTypeIds, Optional<Boolean> active) {
}
