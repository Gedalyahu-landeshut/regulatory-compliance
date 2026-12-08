package com.genericsoftware.regplatform.core.repository.formula;

import java.util.UUID;

/**
 * One row of the grouped "how many formulas does each Variant have" aggregate (MP-693 &sect;10).
 *
 * <p>
 * Returned by {@code FormulaRepository#countByVariantIdIn}, which answers the question for a whole page of Variants in
 * a single query rather than one query per Variant.
 *
 * @param variantId the parent Variant id
 * @param formulaCount the number of formulas belonging to that Variant, always at least 1 - Variants with no formulas
 * produce no row at all, so callers must default a missing key to zero
 * @since 1.0
 */
public record VariantFormulaCount(UUID variantId, long formulaCount) {
}
