package com.genericsoftware.regplatform.core.dto.project;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Response DTO for a single ProjectMilestone.
 *
 * @since 1.0
 */
public record ProjectMilestoneResponse(UUID id, String label, LocalDate targetDate, UUID milestoneStatusId,
        String milestoneStatusName, String notes, int sortOrder) {
}
