package com.genericsoftware.regplatform.core.dto.inventory.substance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

/**
 * Request DTO for creating a substance document.
 *
 * @param substanceId the ID of the substance
 * @param documentName the name of the document
 * @param comment optional comment about the document
 * @param file the file to upload
 * @since 1.0
 */
public record CreateSubstanceDocumentRequest(
        @NotNull(message = "{validation.substance.id.required}") java.util.UUID substanceId,

        @NotBlank(message = "{validation.document.name.required}") @Size(max = 255,
                message = "{validation.document.name.size}") String documentName,

        @Size(max = 2000, message = "{validation.document.comment.size}") String comment,

        @NotNull(message = "{validation.document.file.required}") MultipartFile file) {
}
