package com.genericsoftware.regplatform.core.repository.formula;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Flat projection of one FILLED composition line, carrying what the estimated cost per kg needs (MP-729 AC4): the
 * line's reference and percentage, plus its formula's industrial site and reference weight, so a batch of formulas is
 * costed from one query without loading any entity.
 *
 * <p>
 * The site and reference weight repeat on every line of a formula; they are the same value each time.
 *
 * @param formulaId the formula the line belongs to
 * @param siteId the formula's industrial site, the site prices are resolved for
 * @param referenceWeightG the formula's reference batch weight in grams
 * @param rawMaterialId the raw material the line holds, or {@code null} on a pre-mix line
 * @param premixFormulaId the pre-mix the line holds, or {@code null} on a raw-material line
 * @param percentage the typed percentage, {@code null} when none was typed (ignored on the QSP line)
 * @param isQsp whether the line is the formula's QSP line
 * @since 1.0
 */
public record FormulaCostLineRow(UUID formulaId, UUID siteId, BigDecimal referenceWeightG, UUID rawMaterialId,
        UUID premixFormulaId, BigDecimal percentage, Boolean isQsp) {
}
