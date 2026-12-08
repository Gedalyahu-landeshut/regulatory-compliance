package com.genericsoftware.regplatform.core.dto.project;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

/**
 * Request DTO for reordering a Project's milestones.
 *
 * @param orderedIds the milestone IDs in their new order (must contain exactly the project's existing milestone IDs,
 * each exactly once)
 * @since 1.0
 */
public record ReorderMilestonesRequest(
        @NotEmpty(message = "{validation.project.milestone.reorder.ids.required}") List<UUID> orderedIds) {
}
