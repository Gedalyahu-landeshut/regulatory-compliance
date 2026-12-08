package com.genericsoftware.regplatform.core.dto.formula;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * One pre-mix offered by the composition grid's ingredient search (MP-691 AC1), served by
 * {@code GET /v1/formulas/premix-candidates}.
 *
 * <p>
 * A pre-mix is offered WHATEVER ITS STATUS, Development included, so the status is carried for display only and gates
 * nothing. {@code statusColor} is the admin-settable hex the status reference row holds, which is why it is runtime
 * data rather than a client-side class.
 *
 * <p>
 * <strong>No line-kind field.</strong> The grid merges this list with {@code GET /v1/raw-materials/formula-candidates}
 * and labels the two halves client-side, so neither endpoint serves a discriminator the other would have to agree with.
 *
 * @param premixFormulaId the pre-mix formula id
 * @param code the formula code
 * @param name the formula name, {@code ""} when it has none ({@code formula.name} is nullable)
 * @param statusCode the status's stable code
 * @param statusLabel the status's display label
 * @param statusColor the status's admin-settable hex colour
 * @param premixTotalPercent the pre-mix's own total, AS ENTERED - never normalised to 100 (AC5). The sum of its filled,
 * non-QSP lines, plus the derived share of its filled QSP line when it has one, so an empty pre-mix reads {@code 0} and
 * a pre-mix completed by a QSP line reads exactly {@code 100}
 * @since 1.0
 */
public record PremixCandidateResponse(UUID premixFormulaId, String code, String name, String statusCode,
        String statusLabel, String statusColor, BigDecimal premixTotalPercent) {
}
