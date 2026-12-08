package com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.bracket;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * Request DTO for adding a price bracket to a packaging.
 *
 * <p>
 * {@code qtyFrom} is not in the request — it is auto-derived by the service layer:
 * <ul>
 * <li>First bracket: {@code qtyFrom = packSize} (the MOQ)</li>
 * <li>Subsequent brackets: {@code qtyFrom = qtyTo} of the previous bracket</li>
 * </ul>
 *
 * @param qtyTo upper bound of the quantity range (null = no upper limit, for the last bracket)
 * @param price unit price in the currency defined at the offer level (must be positive)
 * @since 1.0
 */
public record BracketCreateRequest(BigDecimal qtyTo,

        @NotNull(message = "{validation.bracket.price.required}") @Positive(
                message = "{validation.bracket.price.positive}") BigDecimal price) {
}
