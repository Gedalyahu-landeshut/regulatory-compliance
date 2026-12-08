package com.genericsoftware.regplatform.core.dto.rawmaterial.composition;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for adding a substance (ingredient or allergen) to a composition.
 *
 * <p>
 * This unified request is used for both ingredient and allergen additions. The system determines the target table
 * (ingredient_composition or allergen_composition) based on:
 * <ul>
 * <li>substance class assignment (checks if class name is "ALLERGEN")</li>
 * <li>includeInMainIngredients checkbox value</li>
 * </ul>
 *
 * <p>
 * <strong>Logic:</strong>
 * <ul>
 * <li>Substance without "ALLERGEN" class → ingredient table</li>
 * <li>Substance with "ALLERGEN" class, includeInMainIngredients = false/null → allergen table</li>
 * <li>Substance with "ALLERGEN" class, includeInMainIngredients = true → ingredient table</li>
 * </ul>
 *
 * @param substanceId mandatory: UUID of the substance to add
 * @param selectedIdentifierId optional: UUID of the substance identifier selected by the user
 * @param percentageUsed optional: usage percentage (0.000001 to 100.000000), defaults to null if not provided
 * @param percentageMin optional: minimum percentage range (up to 6 decimal places)
 * @param percentageMax optional: maximum percentage range (up to 6 decimal places)
 * @param origins optional: UUID reference to main origin category
 * @param reachRegistrationNumber optional: REACH registration number
 * @param includeInMainIngredients optional: if true, allergen substance goes to ingredient table; if false/null,
 * allergen goes to allergen table
 * @since 1.0
 */
public record AddSubstanceRequest(@NotNull(message = "validation.substance.id.required") UUID substanceId,

        UUID selectedIdentifierId,

        @DecimalMin(value = "0.000001", message = "validation.composition.percentage.min") @DecimalMax(
                value = "100.000000", message = "validation.composition.percentage.max") BigDecimal percentageUsed,

        @DecimalMin(value = "0.000001", message = "validation.composition.percentage.min") @DecimalMax(
                value = "100.000000", message = "validation.composition.percentage.max") BigDecimal percentageMin,

        @DecimalMin(value = "0.000001", message = "validation.composition.percentage.min") @DecimalMax(
                value = "100.000000", message = "validation.composition.percentage.max") BigDecimal percentageMax,

        UUID origins,

        String reachRegistrationNumber,

        Boolean includeInMainIngredients) {
}
