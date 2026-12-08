package com.genericsoftware.regplatform.core.dto.milestonetemplate;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request DTO for creating a MilestoneTemplate.
 *
 * @param name the template name (required, unique)
 * @param steps the ordered milestone steps (required, may be empty)
 * @since 1.0
 */
public record CreateMilestoneTemplateRequest(
        @NotBlank(message = "{validation.milestone.template.name.required}") @Size(max = 255,
                message = "{validation.milestone.template.name.size}") String name,
        @NotNull(
                message = "{validation.milestone.template.steps.required}") @Valid List<MilestoneTemplateStepRequest> steps) {
}
