package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a custom {@code formula_audit_event_type} reference data row (MP-612 §6.2).
 *
 * @since 1.0
 */
public record CreateFormulaAuditEventTypeRequest(
        @NotBlank(message = "{validation.formula.audit.event.type.code.required}") @Size(max = 50,
                message = "{validation.formula.audit.event.type.code.size}") String code,
        @NotBlank(message = "{validation.formula.audit.event.type.label.required}") @Size(max = 150,
                message = "{validation.formula.audit.event.type.label.size}") String label) {
}
