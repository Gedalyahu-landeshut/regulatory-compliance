package com.genericsoftware.regplatform.core.dto.warning;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for AlertLabel.
 *
 * @param id the unique identifier
 * @param name the name of the alert label
 * @param description the optional description of the alert label
 * @param active whether this alert label is active and available for selection
 * @param createdDate when the alert label was created
 * @param modifiedDate when the alert label was last modified
 * @param createdBy the user who created the alert label
 * @param modifiedBy the user who last modified the alert label
 * @since 1.0
 */
public record AlertLabelResponse(UUID id, String name, String description, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
