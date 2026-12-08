package com.genericsoftware.regplatform.core.dto.milestonelabel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating (or resolving, if a case-insensitive match already exists) a MilestoneLabel.
 *
 * @since 1.0
 */
public record CreateMilestoneLabelRequest(@NotBlank(message = "{validation.milestone.label.name.required}") @Size(
        max = 255, message = "{validation.milestone.label.name.size}") String name) {
}
