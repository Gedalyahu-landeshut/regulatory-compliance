package com.genericsoftware.regplatform.core.dto.milestonelabel;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for MilestoneLabel.
 *
 * @since 1.0
 */
public record MilestoneLabelResponse(UUID id, String name, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
