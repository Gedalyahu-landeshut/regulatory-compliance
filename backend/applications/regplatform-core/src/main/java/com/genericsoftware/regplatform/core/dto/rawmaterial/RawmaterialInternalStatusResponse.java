package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for RawmaterialInternalStatus.
 *
 * @param id the unique identifier
 * @param rawmaterialId the raw material ID
 * @param internalStatusId the internal status ID
 * @param internalStatusCode the internal status code from the InternalStatus reference entity
 * @param internalStatusColor the hex color code from the InternalStatus reference entity for UI display
 * @param createdDate when the raw material internal status was created
 * @param modifiedDate when the raw material internal status was last modified
 * @param createdBy the user who created the raw material internal status
 * @param modifiedBy the user who last modified the raw material internal status
 * @since 1.0
 */
public record RawmaterialInternalStatusResponse(UUID id, UUID rawmaterialId, UUID internalStatusId,
        String internalStatusCode, String internalStatusColor, ZonedDateTime createdDate, ZonedDateTime modifiedDate,
        String createdBy, String modifiedBy) {
}
