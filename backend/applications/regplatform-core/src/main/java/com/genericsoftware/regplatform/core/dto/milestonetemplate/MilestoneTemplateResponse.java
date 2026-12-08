package com.genericsoftware.regplatform.core.dto.milestonetemplate;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for MilestoneTemplate.
 *
 * @since 1.0
 */
public record MilestoneTemplateResponse(UUID id, String name, Boolean active, List<MilestoneTemplateStepResponse> steps,
        ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
