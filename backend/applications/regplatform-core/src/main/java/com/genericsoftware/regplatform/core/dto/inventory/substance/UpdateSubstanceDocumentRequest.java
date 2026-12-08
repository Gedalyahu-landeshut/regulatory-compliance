package com.genericsoftware.regplatform.core.dto.inventory.substance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for updating a substance document.
 *
 * @param documentName the name of the document
 * @param comment optional comment about the document
 * @since 1.0
 */
public record UpdateSubstanceDocumentRequest(
        @NotBlank(message = "{validation.document.name.required}") @Size(max = 255,
                message = "{validation.document.name.size}") String documentName,

        @Size(max = 2000, message = "{validation.document.comment.size}") String comment) {
}
