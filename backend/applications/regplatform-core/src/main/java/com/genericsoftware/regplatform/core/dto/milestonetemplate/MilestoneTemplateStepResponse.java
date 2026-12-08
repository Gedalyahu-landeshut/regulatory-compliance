package com.genericsoftware.regplatform.core.dto.milestonetemplate;

import java.util.UUID;

/**
 * Response DTO for a single MilestoneTemplateStep.
 *
 * @since 1.0
 */
public record MilestoneTemplateStepResponse(UUID id, String labelName, int sortOrder) {
}
