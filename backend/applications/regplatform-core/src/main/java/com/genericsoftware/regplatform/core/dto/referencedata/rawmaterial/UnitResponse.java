package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for a unit.
 *
 * @param id the unique identifier
 * @param code the unique code for the unit
 * @param name the descriptive name
 * @param unitTypeId the identifier of the unit's {@code unit_type} category
 * @param unitTypeName the display name of the unit's category (e.g. "Weight")
 * @param isDefault whether this is the default unit for its type
 * @param active whether the unit is active
 * @param createdDate the creation timestamp
 * @param modifiedDate the last modification timestamp
 * @param createdBy the user who created this unit
 * @param modifiedBy the user who last modified this unit
 * @since 1.0
 */
public record UnitResponse(UUID id, String code, String name, UUID unitTypeId, String unitTypeName, Boolean isDefault,
        Boolean active, ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
