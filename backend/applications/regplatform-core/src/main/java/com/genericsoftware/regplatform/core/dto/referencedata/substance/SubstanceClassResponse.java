package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for substance class.
 *
 * @param id the unique identifier
 * @param name the class name
 * @param active whether the class is active
 * @param createdDate when the class was created
 * @param modifiedDate when the class was last modified
 * @param createdBy the user who created the class
 * @param modifiedBy the user who last modified the class
 * @since 1.0
 */
public record SubstanceClassResponse(UUID id, String name, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
