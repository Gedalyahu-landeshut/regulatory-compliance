package com.genericsoftware.regplatform.core.dto.inventory.substance;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for substance documents.
 *
 * <p>
 * Includes document metadata, file information, and audit trail (createdBy, createdDate, modifiedBy, modifiedDate).
 * Audit fields will be null for system operations (no authenticated user).
 * </p>
 *
 * @since 1.0
 */
public record SubstanceDocumentResponse(UUID id, UUID substanceId, String documentName, String comment, String fileName,
        Long fileSize, String mimeType, String createdBy, ZonedDateTime createdDate, String modifiedBy,
        ZonedDateTime modifiedDate) {
}
