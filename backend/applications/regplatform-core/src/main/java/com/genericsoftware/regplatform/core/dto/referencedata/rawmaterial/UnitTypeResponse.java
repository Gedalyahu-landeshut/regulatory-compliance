package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for a unit type.
 *
 * @param id the unique identifier
 * @param code the unique code for the unit type
 * @param name the descriptive name
 * @param active whether the unit type is active
 * @param createdDate the creation timestamp
 * @param modifiedDate the last modification timestamp
 * @param createdBy the user who created this unit type
 * @param modifiedBy the user who last modified this unit type
 * @since 4.3
 */
public record UnitTypeResponse(UUID id, String code, String name, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
