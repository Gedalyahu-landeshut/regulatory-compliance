package com.genericsoftware.regplatform.core.dto.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.DocumentStatus;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Search criteria for raw material documents.
 *
 * @param rawMaterialId filter by raw material ID
 * @param documentTypeId filter by document type ID
 * @param languageCode filter by language code
 * @param status filter by document status
 * @param expiringBefore filter by documents expiring before this date
 * @param expiringAfter filter by documents expiring after this date
 * @since 1.0
 */
public record RawMaterialDocumentSearchCriteria(UUID rawMaterialId, UUID documentTypeId, String languageCode,
        DocumentStatus status, LocalDate expiringBefore, LocalDate expiringAfter) {
}
