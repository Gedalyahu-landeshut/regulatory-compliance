package com.genericsoftware.regplatform.core.dto.rawmaterial.composition;

import com.genericsoftware.regplatform.core.domain.inventory.impurity.ConcentrationUnit;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Request DTO for updating an existing impurity composition entry.
 *
 * <p>
 * All fields are optional, allowing partial updates. The impurity reference itself cannot be changed.
 *
 * @param minConcentration minimum concentration (optional, 6 decimal places, >= 0)
 * @param maxConcentration maximum concentration (optional, 6 decimal places, >= minConcentration)
 * @param concentrationUnit unit for concentration (optional, PPM, PPB, PERCENT)
 * @param comment optional comment (max 1000 characters)
 * @since 1.0
 */
public record UpdateImpurityCompositionRequest(
        @DecimalMin(value = "0.0", message = "{validation.impurity.composition.min.concentration.min}") @Digits(
                integer = 3, fraction = 6,
                message = "{validation.impurity.composition.concentration.digits}") Optional<BigDecimal> minConcentration,

        @DecimalMin(value = "0.0", message = "{validation.impurity.composition.max.concentration.min}") @Digits(
                integer = 3, fraction = 6,
                message = "{validation.impurity.composition.concentration.digits}") Optional<BigDecimal> maxConcentration,

        Optional<ConcentrationUnit> concentrationUnit,

        @Size(max = 1000, message = "{validation.impurity.composition.comment.size}") Optional<String> comment) {
}
