package com.genericsoftware.regplatform.core.dto.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.DocumentStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.DocumentTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.LanguageResponse;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for raw material document.
 *
 * @param id the unique identifier
 * @param rawMaterialId the ID of the raw material
 * @param documentCore the document core metadata
 * @param documentType the document type
 * @param language the document language
 * @param documentDate the document date
 * @param documentExpirationDate the document expiration date
 * @param documentRequestDate the document request date
 * @param comment optional comment
 * @param status the document status
 * @param createdOn the creation timestamp
 * @param createdBy the user who created the document
 * @param updatedOn the last modification timestamp
 * @param updatedBy the user who last modified the document
 * @since 1.0
 */
public record RawMaterialDocumentResponse(UUID id, UUID rawMaterialId, DocumentCoreResponse documentCore,
        DocumentTypeResponse documentType, LanguageResponse language, LocalDate documentDate,
        LocalDate documentExpirationDate, LocalDate documentRequestDate, String comment, DocumentStatus status,
        ZonedDateTime createdOn, String createdBy, ZonedDateTime updatedOn, String updatedBy) {
}
