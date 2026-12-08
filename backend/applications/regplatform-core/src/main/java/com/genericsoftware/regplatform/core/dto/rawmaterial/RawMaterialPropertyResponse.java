package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * DTO for raw material property response.
 *
 * <p>
 * Includes all property details with audit information and references to the associated raw material and property
 * definition. The composite key is represented by rawMaterialId and propertyDefinitionId.
 *
 * @param rawMaterialId the ID of the associated raw material (part of composite key)
 * @param propertyDefinitionId the ID of the associated property definition (part of composite key)
 * @param createdDate the creation timestamp
 * @param modifiedDate the last modification timestamp
 * @param createdBy the user who created the property assignment
 * @param modifiedBy the user who last modified the property assignment
 * @since 1.0
 */
public record RawMaterialPropertyResponse(UUID rawMaterialId, UUID propertyDefinitionId, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
