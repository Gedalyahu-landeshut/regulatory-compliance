package com.genericsoftware.regplatform.core.dto.referencedata.brand;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for BrandType.
 *
 * @param id the unique identifier
 * @param name the brand type name
 * @param active whether the brand type is active
 * @param createdDate when the brand type was created
 * @param modifiedDate when the brand type was last modified
 * @param createdBy the user who created the brand type
 * @param modifiedBy the user who last modified the brand type
 * @since 1.0
 */
public record BrandTypeResponse(UUID id, String name, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
