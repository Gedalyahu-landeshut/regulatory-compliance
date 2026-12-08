package com.genericsoftware.regplatform.core.dto.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.DocumentStatus;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for updating a raw material document.
 *
 * <p>
 * All fields are optional to support partial updates. Validation of field content (when present) is performed in the
 * service layer to avoid conflicts with Optional type constraints.
 *
 * @param documentName the name of the document (optional, max 255 chars when provided)
 * @param documentTypeId the ID of the document type (optional)
 * @param languageCode the language code ISO 639-1 (optional, 2 chars when provided)
 * @param documentDate the document date (optional)
 * @param documentExpirationDate the document expiration date (optional)
 * @param documentRequestDate the document request date (optional)
 * @param comment optional comment (max 2000 chars when provided)
 * @param status the document status (optional)
 * @since 1.0
 */
public record UpdateRawMaterialDocumentRequest(Optional<String> documentName,

        Optional<UUID> documentTypeId,

        Optional<String> languageCode,

        Optional<LocalDate> documentDate,

        Optional<LocalDate> documentExpirationDate,

        Optional<LocalDate> documentRequestDate,

        Optional<String> comment,

        Optional<DocumentStatus> status) {
}
