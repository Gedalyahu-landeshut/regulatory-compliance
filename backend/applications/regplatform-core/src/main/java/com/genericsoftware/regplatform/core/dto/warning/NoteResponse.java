package com.genericsoftware.regplatform.core.dto.warning;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for RawMaterialNote.
 *
 * @param id the unique identifier
 * @param rawMaterialId the unique identifier of the raw material
 * @param noteText the note text content
 * @param createdDate when the note was created
 * @param modifiedDate when the note was last modified
 * @param createdBy the user who created the note
 * @param modifiedBy the user who last modified the note
 * @since 1.0
 */
public record NoteResponse(UUID id, UUID rawMaterialId, String noteText, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
