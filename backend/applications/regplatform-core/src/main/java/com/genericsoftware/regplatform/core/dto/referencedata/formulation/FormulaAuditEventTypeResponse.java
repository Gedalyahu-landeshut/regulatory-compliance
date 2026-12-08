package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for FormulaAuditEventType reference data (MP-612 §6.2).
 *
 * @since 1.0
 */
public record FormulaAuditEventTypeResponse(UUID id, String code, String label, Boolean active,
        ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
