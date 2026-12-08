package com.genericsoftware.regplatform.core.dto.formula;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for unlocking a Formula's locked composition (MP-612 §4.4).
 *
 * <p>
 * The reason is <strong>mandatory</strong>, unlike the optional reason on a status transition: unlocking reopens a
 * composition that a validation step had frozen, so §4.4 requires the justification to be recorded on the audit trail.
 * {@code @NotBlank} is therefore correct here - a whitespace-only reason is not a justification.
 *
 * @param reason the mandatory justification, recorded on the {@code COMPOSITION_UNLOCKED} audit entry
 * @since 1.0
 */
public record UnlockFormulaCompositionRequest(@NotBlank(message = "{validation.formula.unlock.reason.required}") @Size(
        max = 2000, message = "{validation.formula.reason.size}") String reason) {
}
