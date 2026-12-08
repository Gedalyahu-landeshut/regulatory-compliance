package com.genericsoftware.regplatform.core.dto.formula;

import java.math.BigDecimal;

/**
 * Request DTO for setting a formula's reference weight (MP-690 AC4, the footer editor).
 *
 * <p>
 * The bound - above 0 and at most 1 000 000 g - is enforced by the service, which refuses a {@code null} or
 * out-of-range weight with the one message the footer shows verbatim.
 *
 * @param referenceWeightG the trial size in grams
 * @since 1.0
 */
public record UpdateReferenceWeightRequest(BigDecimal referenceWeightG) {
}
