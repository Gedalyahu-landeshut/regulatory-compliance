package com.genericsoftware.regplatform.core.dto.project;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Request DTO for applying a milestone template to a Project.
 *
 * <p>
 * Replaces (never merges) the project's existing milestones with the template's ordered steps.
 *
 * @param templateId the milestone template to apply
 * @since 1.0
 */
public record ApplyMilestoneTemplateRequest(
        @NotNull(message = "{validation.project.milestone.template.id.required}") UUID templateId) {
}
