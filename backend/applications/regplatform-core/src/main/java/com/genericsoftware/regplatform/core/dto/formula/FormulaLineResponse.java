package com.genericsoftware.regplatform.core.dto.formula;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * One line of a formula's composition (MP-690), flattened with its phase so the client can group lines by label.
 *
 * <p>
 * Site-dependent values - the raw material's code, price and INCI at the formula's site - are deliberately NOT here;
 * they are served by {@code POST /v1/raw-materials/site-data}, because changing the formula's site must change them
 * without rewriting lines. A pre-mix line's price is the same kind of value and is read the same way, through
 * {@code GET /v1/formulas/&#123;premixFormulaId&#125;/premix-tree}.
 *
 * <p>
 * <strong>There is no line-kind discriminator (MP-691).</strong> What a line points at is its reference fields alone:
 * {@code rawMaterialId} on a raw-material line, {@code premixFormulaId} on a pre-mix line, both {@code null} on the
 * empty line MP-690 creates before the formulator picks anything. A stored or served discriminator could only disagree
 * with them, which is why this record no longer carries one.
 *
 * @param id the line id
 * @param phaseId the phase id
 * @param phase the phase label, {@code ""} for lines without a phase
 * @param phaseSortOrder the phase's position in the formula
 * @param sortOrder the line's position within its phase
 * @param rawMaterialId the raw material, {@code null} on a pre-mix line and on an empty line
 * @param commercialName the raw material's commercial name, {@code ""} when the line holds no raw material
 * @param premixFormulaId the referenced pre-mix formula, {@code null} on a raw-material line and on an empty line
 * @param premixCode the referenced pre-mix's code, {@code ""} when the line holds no pre-mix
 * @param premixName the referenced pre-mix's name, {@code ""} when the line holds no pre-mix or the pre-mix has no name
 * ({@code formula.name} is nullable)
 * @param percentage the typed percentage, {@code null} when none; ignored on the QSP line
 * @param isQsp whether this is the formula's QSP line
 * @param lot the TYPED lot, {@code null} when none - a picked batch is in {@code batch} instead
 * @param batch the picked batch, {@code null} when none; always {@code null} on a pre-mix line
 * @param notIncluded whether the ingredient is weighed in the lab but excluded from regulatory documents
 * @param notIncludedLevel the exclusion level as its stored CODE - {@code "THIS_PREMIX"}, {@code "FINAL_FORMULA"} or
 * {@code null}
 * @since 1.0
 */
public record FormulaLineResponse(UUID id, UUID phaseId, String phase, Integer phaseSortOrder, Integer sortOrder,
        UUID rawMaterialId, String commercialName, UUID premixFormulaId, String premixCode, String premixName,
        BigDecimal percentage, Boolean isQsp, String lot, LineBatchResponse batch, Boolean notIncluded,
        String notIncludedLevel) {
}
