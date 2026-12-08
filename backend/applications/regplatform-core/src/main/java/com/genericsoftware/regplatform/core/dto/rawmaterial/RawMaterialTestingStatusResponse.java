package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for raw material testing status records.
 *
 * <p>
 * Contains the complete testing status information including audit fields.
 *
 * @param id Unique identifier for this testing status record
 * @param rawMaterialId Reference to the raw material
 * @param noAnimalTestingAfterMarch2009 Compliance status for animal testing ban (post-2009)
 * @param comment Comments about testing history or compliance notes
 * @param createdDate Timestamp when the record was created
 * @param modifiedDate Timestamp when the record was last modified
 * @param createdBy User who created the record
 * @param modifiedBy User who last modified the record
 * @since 1.1
 */
public record RawMaterialTestingStatusResponse(UUID id, UUID rawMaterialId, Boolean noAnimalTestingAfterMarch2009,
        String comment, ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
