package com.genericsoftware.regplatform.core.dto.inventory.inci;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for INCI (International Nomenclature of Cosmetic Ingredients) entities.
 *
 * <p>
 * Includes regulatory reference information and audit fields for tracking changes.
 *
 * @param id the unique identifier
 * @param name the unique INCI name
 * @param annexReference reference to regulatory annex
 * @param usMonograph US monograph reference
 * @param euInventorySource EU inventory source
 * @param usInventorySource US inventory source
 * @param comment optional comment or notes
 * @param createdDate the timestamp when the record was created
 * @param modifiedDate the timestamp of the last modification
 * @param createdBy the username who created the record
 * @param modifiedBy the username who last modified the record
 * @since 1.0
 */
public record InciResponse(UUID id, String name, String annexReference, String usMonograph, String euInventorySource,
        String usInventorySource, String comment, ZonedDateTime createdDate, ZonedDateTime modifiedDate,
        String createdBy, String modifiedBy) {
}
