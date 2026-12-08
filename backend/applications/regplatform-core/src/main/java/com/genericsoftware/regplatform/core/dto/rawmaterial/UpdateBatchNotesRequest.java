package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.Size;

/**
 * Request DTO for the batch notes-update endpoint (MP-604 §6.4), {@code PATCH /v1/batches/{id}/notes}.
 *
 * <p>
 * The audit entry written for this action records only that notes changed, never the note content itself (per the
 * ticket: "records that notes were updated, content not stored for privacy").
 *
 * @since 1.0
 */
public record UpdateBatchNotesRequest(@Size(max = 2000, message = "{validation.batch.notes.size}") String notes) {
}
