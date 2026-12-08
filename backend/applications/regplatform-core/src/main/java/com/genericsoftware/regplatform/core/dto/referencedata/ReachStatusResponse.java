package com.genericsoftware.regplatform.core.dto.referencedata;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for a REACH status reference data.
 *
 * @param id the REACH status ID
 * @param code the REACH status code
 * @param description the REACH status description
 * @param displayOrder the display order for sorting
 * @param active whether the REACH status is active
 * @param createdDate the creation timestamp
 * @param createdBy the user who created this record
 * @param modifiedDate the last modification timestamp
 * @param modifiedBy the user who last modified this record
 * @since 5.1
 */
public record ReachStatusResponse(UUID id, String code, String description, Integer displayOrder, Boolean active,
        ZonedDateTime createdDate, String createdBy, ZonedDateTime modifiedDate, String modifiedBy) {
}
