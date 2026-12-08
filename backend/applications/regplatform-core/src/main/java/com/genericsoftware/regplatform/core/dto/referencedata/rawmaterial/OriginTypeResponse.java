package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for OriginType.
 *
 * @param id the unique identifier
 * @param name the name of the origin type
 * @param active whether the origin type is active
 * @param createdDate when the origin type was created
 * @param modifiedDate when the origin type was last modified
 * @param createdBy the user who created the origin type
 * @param modifiedBy the user who last modified the origin type
 * @since 4.2.0
 */
public record OriginTypeResponse(UUID id, String name, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
