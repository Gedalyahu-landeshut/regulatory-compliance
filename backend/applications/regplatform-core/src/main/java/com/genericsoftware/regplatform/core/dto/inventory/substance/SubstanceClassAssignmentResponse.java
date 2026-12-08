package com.genericsoftware.regplatform.core.dto.inventory.substance;

import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceClassResponse;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for substance class assignment.
 *
 * @param substanceId the associated substance ID (serves as primary key)
 * @param substanceClassId the associated class ID
 * @param substanceClass the full class reference object
 * @param createdDate when the assignment was created
 * @param modifiedDate when the assignment was last modified
 * @param createdBy user who created the assignment
 * @param modifiedBy user who last modified the assignment
 */
public record SubstanceClassAssignmentResponse(UUID substanceId, UUID substanceClassId,
        SubstanceClassResponse substanceClass, ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy,
        String modifiedBy) {
}
