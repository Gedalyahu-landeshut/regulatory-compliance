package com.genericsoftware.regplatform.core.dto.inventory.substance;

import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceAllergenGroupResponse;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for substance allergen group assignment.
 *
 * @param substanceId the associated substance ID (serves as primary key)
 * @param groupId the associated allergen group ID
 * @param allergenGroup the full allergen group reference object
 * @param createdDate when the assignment was created
 * @param modifiedDate when the assignment was last modified
 * @param createdBy user who created the assignment
 * @param modifiedBy user who last modified the assignment
 */
public record SubstanceAllergenGroupAssignmentResponse(UUID substanceId, UUID groupId,
        SubstanceAllergenGroupResponse allergenGroup, ZonedDateTime createdDate, ZonedDateTime modifiedDate,
        String createdBy, String modifiedBy) {
}
