package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for PackagingType reference data.
 *
 * @param id the unique identifier
 * @param code the short machine-readable code (e.g. "DRUM")
 * @param label the human-readable display label (e.g. "Drum")
 * @param active whether this packaging type is active
 * @param createdDate the creation timestamp
 * @param modifiedDate the last modification timestamp
 * @param createdBy the user who created the entry
 * @param modifiedBy the user who last modified the entry
 * @since 1.0
 */
public record PackagingTypeResponse(UUID id, String code, String label, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
