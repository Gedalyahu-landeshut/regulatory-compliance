package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new RawMaterialPropertyDefinition.
 *
 * @param name the name of the property definition, must be unique and 3-200 characters
 * @since 1.0
 */
public record CreateRawMaterialPropertyDefinitionRequest(
        @NotBlank(message = "{validation.property.definition.name.required}") @Size(min = 3, max = 200,
                message = "{validation.property.definition.name.size}") String name) {
}
