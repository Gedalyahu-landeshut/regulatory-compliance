package com.genericsoftware.regplatform.core.dto.formula;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * One raw material of a screened formula (MP-727): every contribution of that material - direct, and through pre-mixes
 * at any depth - merged into a single row.
 *
 * @param rawMaterialId the raw material
 * @param commercialName its commercial name
 * @param totalPercentage its share of the screened formula after "Not included" lines are removed and the survivors are
 * renormalised to 100, rounded to 2 decimals HALF_UP; rows are rounded independently, so their displayed sum may differ
 * slightly from 100
 * @param phases the distinct phase labels of its contributions, in first-appearance order: a direct line's own phase,
 * and for a contribution through a pre-mix the phase of the TOP-LEVEL pre-mix line in the screened formula; an empty
 * label is omitted
 * @param viaPremixCodes the distinct codes of the pre-mixes it was reached through, in first-appearance order with each
 * route listed outermost first; empty when the material is only used directly
 * @param warnings its warnings for the ACTIVE alert labels, in the order of
 * {@link FormulaScreeningResponse#alertLabels()}; a label with no warning has no entry, and the list is never
 * {@code null}
 * @since 1.0
 */
public record ScreeningRawMaterialRowResponse(UUID rawMaterialId, String commercialName, BigDecimal totalPercentage,
        List<String> phases, List<String> viaPremixCodes, List<ScreeningWarningResponse> warnings) {
}
