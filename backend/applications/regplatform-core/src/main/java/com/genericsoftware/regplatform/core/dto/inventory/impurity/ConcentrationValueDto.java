package com.genericsoftware.regplatform.core.dto.inventory.impurity;

import com.genericsoftware.regplatform.core.domain.inventory.impurity.ConcentrationUnit;
import com.genericsoftware.regplatform.core.validation.ValidConcentration;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * DTO for concentration value with unit.
 *
 * <p>
 * Both value and unit must be provided together, or both must be null. The value supports up to 6 decimal places for
 * precision.
 *
 * <p>
 * Maximum values by unit:
 * <ul>
 * <li>PERCENT: 0 to 100</li>
 * <li>PPM: 0 to 1,000,000</li>
 * <li>PPB: 0 to 1,000,000,000</li>
 * </ul>
 *
 * @param value Concentration value (max 6 decimal places, range depends on unit)
 * @param unit Concentration unit (PPM, PPB, or PERCENT)
 * @since 1.0
 */
@ValidConcentration
public record ConcentrationValueDto(
        @NotNull(message = "{validation.concentration.value.not.null}") @DecimalMin(value = "0.0",
                message = "{validation.concentration.value.min}") BigDecimal value,

        @NotNull(message = "{validation.concentration.unit.not.null}") ConcentrationUnit unit) {
}
