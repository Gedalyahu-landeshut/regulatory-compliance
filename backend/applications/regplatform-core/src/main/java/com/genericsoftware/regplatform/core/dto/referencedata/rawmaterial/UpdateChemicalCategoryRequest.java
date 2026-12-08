package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.Optional;

/**
 * Request DTO for updating an existing ChemicalCategory.
 *
 * <p>
 * All fields are optional to support partial updates. Validation of field content (when present) is performed in the
 * service layer to avoid conflicts with Optional type constraints.
 *
 * @param name the unique name of the chemical category (optional, 1-200 chars when provided)
 * @param active whether the chemical category is active (optional)
 * @since 4.1.1
 */
public record UpdateChemicalCategoryRequest(Optional<String> name, Optional<Boolean> active) {
}
