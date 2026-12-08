package com.genericsoftware.regplatform.core.dto.rawmaterial.composition;

import com.genericsoftware.regplatform.core.domain.inventory.impurity.ConcentrationUnit;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for creating a new impurity composition entry.
 *
 * <p>
 * Validates that the selected impurity exists and concentration values are within acceptable ranges.
 *
 * @param impurityId the impurity ID from the reference table (required)
 * @param minConcentration minimum concentration (optional, 6 decimal places, >= 0)
 * @param maxConcentration maximum concentration (optional, 6 decimal places, >= minConcentration)
 * @param concentrationUnit unit for concentration (PPM, PPB, PERCENT; required)
 * @param comment optional comment (max 1000 characters)
 * @since 1.0
 */
public record CreateImpurityCompositionRequest(
        @NotNull(message = "{validation.impurity.composition.impurity.not.null}") UUID impurityId,

        @DecimalMin(value = "0.0", message = "{validation.impurity.composition.min.concentration.min}") @Digits(
                integer = 3, fraction = 6,
                message = "{validation.impurity.composition.concentration.digits}") BigDecimal minConcentration,

        @DecimalMin(value = "0.0", message = "{validation.impurity.composition.max.concentration.min}") @Digits(
                integer = 3, fraction = 6,
                message = "{validation.impurity.composition.concentration.digits}") BigDecimal maxConcentration,

        @NotNull(message = "{validation.impurity.composition.unit.not.null}") ConcentrationUnit concentrationUnit,

        @Size(max = 1000, message = "{validation.impurity.composition.comment.size}") String comment) {
}
