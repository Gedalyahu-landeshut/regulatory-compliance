package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a MilestoneStatus.
 *
 * @since 1.0
 */
public record CreateMilestoneStatusRequest(@NotBlank(message = "{validation.milestone.status.name.required}") @Size(
        max = 100, message = "{validation.milestone.status.name.size}") String name) {
}
