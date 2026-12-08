package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.util.Optional;

/**
 * Request DTO for updating an existing RawMaterialPropertyDefinition.
 *
 * <p>
 * All fields are optional to support partial updates.
 *
 * @param name the updated name of the property definition, must be 3-200 characters if provided
 * @param active whether this property definition is active and available for selection
 * @since 1.0
 */
public record UpdateRawMaterialPropertyDefinitionRequest(Optional<String> name, Optional<Boolean> active) {
}
