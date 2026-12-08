package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Request DTO for creating a raw material document.
 *
 * @param rawMaterialId the ID of the raw material
 * @param documentName the name of the document
 * @param documentTypeId the ID of the document type
 * @param languageCode the language code (ISO 639-1)
 * @param documentDate the document date
 * @param documentExpirationDate the document expiration date
 * @param documentRequestDate the document request date
 * @param comment optional comment
 * @param file the file to upload
 * @since 1.0
 */
public record CreateRawMaterialDocumentRequest(
        @NotNull(message = "{validation.raw.material.id.required}") UUID rawMaterialId,

        @NotBlank(message = "{validation.document.name.required}") @Size(max = 255,
                message = "{validation.document.name.size}") String documentName,

        @NotNull(message = "{validation.document.type.id.required}") UUID documentTypeId,

        @NotBlank(message = "{validation.language.code.required}") @Size(min = 2, max = 2,
                message = "{validation.language.code.size}") String languageCode,

        LocalDate documentDate,

        LocalDate documentExpirationDate,

        LocalDate documentRequestDate,

        @Size(max = 2000, message = "{validation.document.comment.size}") String comment,

        @NotNull(message = "{validation.document.file.required}") MultipartFile file) {
}
