package com.genericsoftware.regplatform.core.dto.formula;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for renaming one phase of a formula in place (MP-723 AC6).
 *
 * <p>
 * The rename is a <strong>phase-level</strong> write: it changes the label of the existing phase row, so the phase
 * keeps its id, its position and its operating procedure, and every line of the phase shows the new name at once. It is
 * never a loop of per-line relabels, which would move the lines into a found-or-created phase and lose both.
 *
 * <p>
 * Two refusals (AC7), both applied after trimming and both leaving the stored label untouched:
 * <ul>
 * <li>an <strong>empty</strong> name is refused with 400 - by {@link NotBlank} here before the service runs, and again
 * by the service, which is what makes the rule hold for a caller that is not this HTTP route;</li>
 * <li>a name <strong>another phase of the same formula already carries</strong> is refused with 409.</li>
 * </ul>
 *
 * <p>
 * The comparison is the one the server already applies when a line's phase cell is set: the label is trimmed, and
 * <strong>case is deliberately not folded</strong> - {@code "Phase a"} and {@code "Phase A"} remain two distinct
 * phases, as they do today. The 255-character upper bound is the service's, shared with the phase cell.
 *
 * @param label the phase's new name; trimmed by the service, must not be blank
 * @since 1.0
 */
@Schema(description = "The new name of a phase. Trimmed before use, must not be blank, and must not be the name "
        + "another phase of the same formula already carries (compared case-sensitively).")
public record RenameFormulaPhaseRequest(@NotBlank(message = "{validation.formula.phase.label.required}") @Schema(
        description = "The phase's new name.", example = "Phase A") String label) {
}
