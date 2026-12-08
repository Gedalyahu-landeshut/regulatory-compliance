package com.genericsoftware.regplatform.core.dto.rawmaterial.composition;

import java.math.BigDecimal;

/**
 * Response DTO for allergen group concentration in a composition.
 *
 * <p>
 * Contains aggregated concentration data for an allergen group within a raw material composition. The total
 * concentration is the sum of all percentageUsed values from substances (both ingredients and allergens) that belong to
 * this allergen group.
 *
 * @param name the allergen group name (e.g., "26 Allergens", "Fragrance Allergens")
 * @param totalConcentration the sum of all percentageUsed values for substances in this allergen group
 * @since 1.0
 */
public record AllergenGroupConcentrationResponse(String name, BigDecimal totalConcentration) {
}
