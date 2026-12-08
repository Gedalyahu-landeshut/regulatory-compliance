package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new ChemicalCategory.
 *
 * @param name the unique name of the chemical category (e.g., Surfactant, Emollient, Preservative)
 * @since 4.1.1
 */
public record CreateChemicalCategoryRequest(@NotBlank(message = "{validation.chemical.category.name.required}") @Size(
        min = 1, max = 200, message = "{validation.chemical.category.name.size}") String name) {
}
