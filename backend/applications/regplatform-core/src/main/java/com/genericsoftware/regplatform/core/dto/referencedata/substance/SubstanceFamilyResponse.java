package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for substance family.
 *
 * @param id the unique identifier
 * @param name the family name
 * @param active whether the family is active
 * @param createdDate when the family was created
 * @param modifiedDate when the family was last modified
 * @param createdBy the user who created the family
 * @param modifiedBy the user who last modified the family
 * @since 1.0
 */
public record SubstanceFamilyResponse(UUID id, String name, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
