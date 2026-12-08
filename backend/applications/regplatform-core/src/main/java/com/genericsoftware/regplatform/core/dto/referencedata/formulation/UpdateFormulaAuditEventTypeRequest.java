package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import java.util.Optional;

/**
 * Request DTO for partially updating a {@code formula_audit_event_type} reference data row (MP-612 §6.2).
 *
 * <p>
 * Each field follows the codebase-wide partial-update contract: an omitted key and an explicit {@code null} are both
 * observed as {@link Optional#empty()} and leave the field unchanged. No field can be cleared through this endpoint;
 * every column behind it is {@code NOT NULL}.
 *
 * @since 1.0
 */
public record UpdateFormulaAuditEventTypeRequest(Optional<String> code, Optional<String> label,
        Optional<Boolean> active) {
}
