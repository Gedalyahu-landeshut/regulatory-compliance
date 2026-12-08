package com.genericsoftware.regplatform.core.dto.milestonelabel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Optional;

/**
 * Request DTO for updating a MilestoneLabel: renaming (propagates to milestone templates only) and/or toggling
 * {@code active}.
 *
 * @param name the new name (required on every update - this endpoint is also the rename endpoint)
 * @param active when present, sets the label's active flag
 * @since 1.0
 */
public record UpdateMilestoneLabelRequest(@NotBlank(message = "{validation.milestone.label.name.required}") @Size(
        max = 255, message = "{validation.milestone.label.name.size}") String name, Optional<Boolean> active) {
}
