package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for FormulaStatus reference data (MP-612 §4.1).
 *
 * @param locksComposition whether a formula in this status has its composition locked (§4.4); the single source of
 * truth for the lock decision, never inferred from {@code code}
 * @param standard true for the seven statuses seeded with the product, which can neither be deleted nor have their
 * {@code locksComposition} altered (§4.1)
 * @since 1.0
 */
public record FormulaStatusResponse(UUID id, String code, String label, String color, Boolean locksComposition,
        Integer displayOrder, Boolean standard, Boolean active, ZonedDateTime createdDate, ZonedDateTime modifiedDate,
        String createdBy, String modifiedBy) {
}
