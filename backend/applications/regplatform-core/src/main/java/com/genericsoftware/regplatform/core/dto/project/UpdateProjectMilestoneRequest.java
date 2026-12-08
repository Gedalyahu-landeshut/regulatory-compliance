package com.genericsoftware.regplatform.core.dto.project;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for updating a Project milestone (partial update support).
 *
 * <p>
 * When {@code label} is present, it is resolved/autocompleted against the shared {@code MilestoneLabel} library the
 * same way as on creation.
 *
 * @since 1.0
 */
public record UpdateProjectMilestoneRequest(Optional<String> label, Optional<LocalDate> targetDate,
        Optional<UUID> milestoneStatusId, Optional<String> notes) {
}
