package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a custom {@code formula_status} reference data row (MP-612 §4.1).
 *
 * <p>
 * {@code standard} is never accepted from the client: every status created through this endpoint is a custom,
 * admin-added status, so the flag is fixed to {@code false} by the mapper regardless of request content. A custom
 * status does declare its own {@code locksComposition} behaviour, which is what makes the §4.4 lock a data decision
 * rather than a hardcoded list of status codes.
 *
 * @param locksComposition whether formulas in this status have a locked composition (§4.4)
 * @param displayOrder position of the status within the workflow presentation order
 * @since 1.0
 */
public record CreateFormulaStatusRequest(
        @NotBlank(message = "{validation.formula.status.code.required}") @Size(max = 50,
                message = "{validation.formula.status.code.size}") String code,
        @NotBlank(message = "{validation.formula.status.label.required}") @Size(max = 100,
                message = "{validation.formula.status.label.size}") String label,
        @NotBlank(message = "{validation.formula.status.color.required}") @Pattern(regexp = "^#[0-9A-Fa-f]{6}$",
                message = "{validation.formula.status.color.pattern}") String color,
        @NotNull(message = "{validation.formula.status.locks.composition.required}") Boolean locksComposition,
        @NotNull(message = "{validation.formula.status.display.order.required}") @PositiveOrZero(
                message = "{validation.formula.status.display.order.positive}") Integer displayOrder) {
}
