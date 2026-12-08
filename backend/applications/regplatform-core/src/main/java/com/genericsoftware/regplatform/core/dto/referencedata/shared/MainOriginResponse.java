package com.genericsoftware.regplatform.core.dto.referencedata.shared;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for MainOrigin.
 *
 * @param id the unique identifier
 * @param name the origin name
 * @param active whether this main origin record is active and available for selection
 * @param createdDate when the main origin was created
 * @param modifiedDate when the main origin was last modified
 * @param createdBy the user who created the main origin
 * @param modifiedBy the user who last modified the main origin
 * @since 4.1.1
 */
public record MainOriginResponse(UUID id, String name, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
