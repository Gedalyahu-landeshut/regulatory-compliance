package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * DTO for creating a raw material property assignment.
 *
 * <p>
 * Both raw material ID and property definition ID are required and must reference existing entities in the database.
 * These IDs form the composite primary key of the RawMaterialProperty entity.
 *
 * @param rawMaterialId the ID of the raw material to assign the property to
 * @param propertyDefinitionId the ID of the property definition to assign
 * @since 1.0
 */
public record CreateRawMaterialPropertyRequest(
        @NotNull(message = "{validation.raw.material.id.required}") UUID rawMaterialId,

        @NotNull(message = "{validation.property.definition.id.required}") UUID propertyDefinitionId) {
}
