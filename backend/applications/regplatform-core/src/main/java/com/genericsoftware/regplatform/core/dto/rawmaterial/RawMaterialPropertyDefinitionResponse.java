package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for RawMaterialPropertyDefinition.
 *
 * @param id the unique identifier
 * @param name the name of the property definition
 * @param active whether this property definition is active and available for selection
 * @param createdDate the creation timestamp
 * @param modifiedDate the last modification timestamp
 * @param createdBy the user who created the property definition
 * @param modifiedBy the user who last modified the property definition
 * @since 1.0
 */
public record RawMaterialPropertyDefinitionResponse(UUID id, String name, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
