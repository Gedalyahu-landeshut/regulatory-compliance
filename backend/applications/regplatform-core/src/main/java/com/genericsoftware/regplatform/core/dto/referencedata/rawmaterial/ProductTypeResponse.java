package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for ProductType.
 *
 * @param id the unique identifier
 * @param name the name of the product type
 * @param active whether the product type is active
 * @param createdDate the creation timestamp
 * @param modifiedDate the last modification timestamp
 * @param createdBy the user who created the product type
 * @param modifiedBy the user who last modified the product type
 * @since 1.0
 */
public record ProductTypeResponse(UUID id, String name, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
