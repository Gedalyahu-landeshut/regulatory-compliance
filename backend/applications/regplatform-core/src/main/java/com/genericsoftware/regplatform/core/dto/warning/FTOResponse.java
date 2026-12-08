package com.genericsoftware.regplatform.core.dto.warning;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for RawMaterialFTO (Freedom to Operate).
 *
 * @param id the unique identifier
 * @param rawMaterialId the unique identifier of the raw material
 * @param ftoText the Freedom to Operate text content
 * @param createdDate when the FTO information was created
 * @param modifiedDate when the FTO information was last modified
 * @param createdBy the user who created the FTO information
 * @param modifiedBy the user who last modified the FTO information
 * @since 1.0
 */
public record FTOResponse(UUID id, UUID rawMaterialId, String ftoText, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
