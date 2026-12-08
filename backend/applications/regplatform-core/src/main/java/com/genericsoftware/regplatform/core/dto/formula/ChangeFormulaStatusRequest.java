package com.genericsoftware.regplatform.core.dto.formula;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for applying a Formula status transition (MP-612 §4.2, §4.3).
 *
 * <p>
 * The target status is named by its stable {@code code} rather than its id so the client can request a transition from
 * the same vocabulary it renders. Any active status other than the current one is accepted, except a move that leaves a
 * locked composition for an unlocked one (that goes through the unlock endpoint); the service enforces this itself
 * rather than trusting the client to have offered the right options.
 *
 * <p>
 * {@code reason} is optional in the payload because only some transitions require it - rejection does (§4.2), and the
 * service enforces that per-transition rather than through a blanket {@code @NotBlank} that would wrongly demand a
 * reason for every move.
 *
 * @param status the target status code (e.g. {@code SUBMISSION_REJECTED})
 * @param reason the justification, mandatory for transitions that require one
 * @since 1.0
 */
public record ChangeFormulaStatusRequest(
        @NotBlank(message = "{validation.formula.status.code.required}") @Size(max = 50,
                message = "{validation.formula.status.code.size}") String status,
        @Size(max = 2000, message = "{validation.formula.reason.size}") String reason) {
}
