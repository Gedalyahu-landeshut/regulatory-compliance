package com.genericsoftware.regplatform.core.dto.formula;

import com.genericsoftware.regplatform.core.domain.formula.FormulaPhaseLine;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for editing one formula line (MP-690) - a FULL REPLACEMENT, not a partial update.
 *
 * <p>
 * <strong>Contract: every component is written as sent; {@code null} CLEARS the column.</strong> This is the
 * {@code backend/CLAUDE.md} "clearable field" carve-out rather than the house {@code Optional<T>} partial update: a
 * formulator must be able to clear a raw material, a percentage, a lot or a picked batch, and {@code Optional<T>}
 * cannot tell an explicit {@code null} from an omitted key. It is legal because the only caller, the composition grid,
 * always sends every component, with the line's current value for the ones it does not change.
 *
 * <p>
 * The rules applied by the service, each refused with its own message:
 * <ul>
 * <li>{@code percentage} is {@code null} or within 0-100;</li>
 * <li>{@code phase} (trimmed) and {@code lot} are at most 255 characters; a blank lot is stored as {@code null};</li>
 * <li>{@code lot} and {@code batchId} are never both set, and {@code batchId} requires {@code rawMaterialId};</li>
 * <li>a newly picked batch must be a batch OF {@code rawMaterialId} held at the formula's site, while an already linked
 * batch is kept as is on unrelated edits, whatever its site;</li>
 * <li>when {@code rawMaterialId} changes, the lot or batch of the previous material must be cleared by the client;</li>
 * <li>a newly assigned raw material must have a composition-eligible internal status;</li>
 * <li>at most one QSP line per formula;</li>
 * <li>a different {@code phase} moves the line to the end of that phase, created when missing.</li>
 * </ul>
 *
 * <p>
 * The pre-mix rules added by MP-691, each with its own message:
 * <ul>
 * <li>{@code rawMaterialId} and {@code premixFormulaId} are never both set; naming one CLEARS the other, which is the
 * AC7 swap - and assigning a pre-mix clears the picked batch too;</li>
 * <li>the referenced formula must exist and must carry the pre-mix flag, WHATEVER its status;</li>
 * <li>the reference may not make the formula contain itself, directly or through other pre-mixes, and may not nest
 * pre-mixes more than five levels deep;</li>
 * <li>a pre-mix line carries a TYPED {@code lot} only, never a picked {@code batchId};</li>
 * <li>{@code notIncludedLevel} is required when {@code notIncluded} is true AND the edited formula is itself a pre-mix,
 * and must be {@code null} whenever the line is unticked or the formula is not a pre-mix.</li>
 * </ul>
 *
 * @param phase the phase label, trimmed by the service; {@code null} is treated as {@code ""}
 * @param rawMaterialId the raw material, {@code null} to clear it
 * @param premixFormulaId the referenced pre-mix formula, {@code null} to clear the reference
 * @param percentage the percentage, {@code null} to clear it
 * @param isQsp whether this line is the formula's QSP line (required)
 * @param lot the typed lot, {@code null} or blank to clear it
 * @param batchId the picked batch, {@code null} to clear it
 * @param notIncluded whether the ingredient is weighed but excluded from regulatory documents; {@code null} is read as
 * {@code false}, because the column is {@code NOT NULL}
 * @param notIncludedLevel the exclusion level as its CODE - {@code "THIS_PREMIX"}, {@code "FINAL_FORMULA"} or
 * {@code null} to clear it. The SHAPE is refused here, by {@code @Pattern} and {@code @Size}, before the value reaches
 * any log line or any rendered message: it is the only free text on this record that the server echoes back in a
 * refusal, and an unvalidated echo of submitted text is how a control character ends up inside a log record. The
 * service re-checks it against the enum and stays the authority, so removing the annotation would weaken the layering
 * rather than open a hole
 * @since 1.0
 */
@Schema(description = "Full replacement of one formula line: every field is written as sent and null clears it. "
        + "Send every field, with the current value for the ones you do not change. rawMaterialId and premixFormulaId "
        + "are mutually exclusive: naming one clears the other.")
public record UpdateFormulaLineRequest(String phase, UUID rawMaterialId, UUID premixFormulaId, BigDecimal percentage,
        @NotNull(message = "{validation.formula.line.is.qsp.required}") Boolean isQsp, String lot, UUID batchId,
        Boolean notIncluded,
        @Size(max = FormulaPhaseLine.MAX_NOT_INCLUDED_LEVEL_LENGTH,
                message = "{validation.formula.line.not.included.level.invalid}") @Pattern(
                        regexp = "THIS_PREMIX|FINAL_FORMULA",
                        message = "{validation.formula.line.not.included.level.invalid}") @Schema(
                                description = "THIS_PREMIX or FINAL_FORMULA, or null", allowableValues = {
                                        "THIS_PREMIX", "FINAL_FORMULA"}) String notIncludedLevel){
}
