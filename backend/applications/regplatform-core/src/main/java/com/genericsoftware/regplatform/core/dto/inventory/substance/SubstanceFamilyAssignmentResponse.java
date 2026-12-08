package com.genericsoftware.regplatform.core.dto.inventory.substance;

import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceFamilyResponse;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for substance family assignment junction entity.
 *
 * @param id the junction entity ID
 * @param substanceId the associated substance ID
 * @param familyId the associated family ID
 * @param substanceFamily the full substance family reference object
 * @param createdDate when the assignment was created
 * @param modifiedDate when the assignment was last modified
 * @param createdBy user who created the assignment
 * @param modifiedBy user who last modified the assignment
 */
public record SubstanceFamilyAssignmentResponse(UUID id, UUID substanceId, UUID familyId,
        SubstanceFamilyResponse substanceFamily, ZonedDateTime createdDate, ZonedDateTime modifiedDate,
        String createdBy, String modifiedBy) {
}
