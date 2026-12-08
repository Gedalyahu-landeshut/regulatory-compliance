package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for raw material regulatory notes.
 *
 * @param id the notes record ID
 * @param rawmaterialId the raw material ID
 * @param notes the regulatory notes content
 * @param createdDate when these notes were created
 * @param createdBy who created these notes
 * @param modifiedDate when these notes were last modified
 * @param modifiedBy who last modified these notes
 * @since 5.1
 */
public record RawMaterialRegulatoryNotesResponse(UUID id, UUID rawmaterialId, String notes, ZonedDateTime createdDate,
        String createdBy, ZonedDateTime modifiedDate, String modifiedBy) {
}
