package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for CarbonFootprintUnit.
 *
 * @param id the unique identifier
 * @param name the name of the carbon footprint unit
 * @param active whether the carbon footprint unit is active
 * @param createdDate the creation timestamp
 * @param modifiedDate the last modification timestamp
 * @param createdBy the user who created the unit
 * @param modifiedBy the user who last modified the unit
 * @since 1.0
 */
public record CarbonFootprintUnitResponse(UUID id, String name, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
