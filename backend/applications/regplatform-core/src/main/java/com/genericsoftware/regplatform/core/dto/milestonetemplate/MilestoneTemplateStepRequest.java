package com.genericsoftware.regplatform.core.dto.milestonetemplate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * A single ordered step in a create/update MilestoneTemplate request.
 *
 * <p>
 * {@code labelName} is resolved (creating the label if it does not already exist, case-insensitively) by
 * {@code MilestoneTemplateService}, mirroring the autocomplete-with-inline-create behaviour of the template editor.
 *
 * @param labelName the milestone label name (required)
 * @since 1.0
 */
public record MilestoneTemplateStepRequest(
        @NotBlank(message = "{validation.milestone.template.step.label.required}") @Size(max = 255,
                message = "{validation.milestone.template.step.label.size}") String labelName) {
}
