package com.genericsoftware.regplatform.core.dto.formula;

import java.util.UUID;

/**
 * Request DTO for moving one formula line in a single operation - the drag gesture (MP-690 AC11).
 *
 * <p>
 * The line moves into the phase named {@code phase} (found by trimmed label, created at the end of the formula when
 * missing) right after {@code afterLineId}, or first in that phase when {@code afterLineId} is {@code null}.
 * {@code afterLineId} must already sit in that phase. A phase emptied by the move is deleted.
 *
 * @param phase the target phase label, trimmed by the service; {@code null} is treated as {@code ""}
 * @param afterLineId the line to place it after, or {@code null} for first in the phase
 * @since 1.0
 */
public record MoveFormulaLineRequest(String phase, UUID afterLineId) {
}
