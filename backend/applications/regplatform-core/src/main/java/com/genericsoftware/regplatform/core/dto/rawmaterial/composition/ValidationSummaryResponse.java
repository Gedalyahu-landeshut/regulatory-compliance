package com.genericsoftware.regplatform.core.dto.rawmaterial.composition;

import java.math.BigDecimal;
import java.util.List;

/**
 * Response DTO for composition validation summary.
 *
 * <p>
 * Provides percentage calculation summary for a composition:
 * <ul>
 * <li>Main ingredient total percentage</li>
 * <li>Allergen total percentage (separate from main)</li>
 * <li>Indicators for whether each total equals 100%</li>
 * <li>Warnings about imbalanced compositions (percentages not equal to 100%)</li>
 * </ul>
 *
 * @param ingredientPercentageTotal sum of all ingredient composition percentageUsed values
 * @param allergenPercentageTotal sum of all allergen composition percentageUsed values
 * @param ingredientTotalEquals100 true if ingredient total is exactly 100.00%
 * @param allergenTotalEquals100 true if allergen total is exactly 100.00%
 * @param warnings list of warning messages (e.g., "Ingredient total is 95.5%, expected 100%")
 * @since 1.0
 */
public record ValidationSummaryResponse(BigDecimal ingredientPercentageTotal, BigDecimal allergenPercentageTotal,
        Boolean ingredientTotalEquals100, Boolean allergenTotalEquals100, List<String> warnings) {
}
