package com.genericsoftware.regplatform.core.dto.warning;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for creating a RawMaterialNote.
 *
 * @param noteText the note text content
 * @since 1.0
 */
public record CreateNoteRequest(@NotBlank(message = "{validation.note.text.required}") String noteText) {
}
