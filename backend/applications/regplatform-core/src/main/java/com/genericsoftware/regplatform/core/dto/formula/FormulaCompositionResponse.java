package com.genericsoftware.regplatform.core.dto.formula;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * A formula's whole composition (MP-690): its lines plus the reference weight they are weighed against.
 *
 * <p>
 * {@code lines} is FLAT, ordered by phase {@code sortOrder} then line {@code sortOrder}, so lines sharing a phase are
 * always contiguous. Every composition write answers with this whole object, because a single write can renumber other
 * lines.
 *
 * @param formulaId the formula id
 * @param referenceWeightG the trial size in grams every "quantity to weigh" is computed against
 * @param lines the lines in display order
 * @since 1.0
 */
public record FormulaCompositionResponse(UUID formulaId, BigDecimal referenceWeightG, List<FormulaLineResponse> lines) {
}
