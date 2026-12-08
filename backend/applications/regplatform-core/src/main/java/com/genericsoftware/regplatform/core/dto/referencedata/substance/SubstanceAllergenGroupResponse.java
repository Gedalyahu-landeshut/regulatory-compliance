package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for allergen group.
 *
 * @param id the unique identifier
 * @param name the allergen group name
 * @param active whether the allergen group is active
 * @param createdDate when the group was created
 * @param modifiedDate when the group was last modified
 * @param createdBy the user who created the group
 * @param modifiedBy the user who last modified the group
 * @since 1.0
 */
public record SubstanceAllergenGroupResponse(UUID id, String name, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
