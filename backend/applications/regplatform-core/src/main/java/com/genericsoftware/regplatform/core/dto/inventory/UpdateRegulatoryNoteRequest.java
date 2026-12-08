package com.genericsoftware.regplatform.core.dto.inventory;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO to update a regulatory note.
 *
 * @param content the note content
 * @since 1.0
 */
public record UpdateRegulatoryNoteRequest(
        @NotBlank(message = "validation.regulatory.note.content.required") String content) {
}
