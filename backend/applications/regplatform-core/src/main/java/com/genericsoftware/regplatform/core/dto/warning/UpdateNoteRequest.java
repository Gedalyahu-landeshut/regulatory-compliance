package com.genericsoftware.regplatform.core.dto.warning;

import java.util.Optional;

/**
 * Request DTO for updating a RawMaterialNote.
 *
 * <p>
 * All fields are optional for partial updates.
 *
 * @param noteText optional new note text content
 * @since 1.0
 */
public record UpdateNoteRequest(Optional<String> noteText) {
}
