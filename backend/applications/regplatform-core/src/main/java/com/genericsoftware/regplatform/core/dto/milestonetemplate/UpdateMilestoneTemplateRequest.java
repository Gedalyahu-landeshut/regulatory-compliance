package com.genericsoftware.regplatform.core.dto.milestonetemplate;

import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;

/**
 * Request DTO for updating a MilestoneTemplate (partial update support).
 *
 * <p>
 * When {@code steps} is present, the template's steps are replaced wholesale (matching the frontend's reorder/edit
 * behaviour, which re-submits the full ordered list rather than issuing per-step patches).
 *
 * @since 1.0
 */
public record UpdateMilestoneTemplateRequest(Optional<String> name, Optional<Boolean> active,
        @Valid Optional<List<MilestoneTemplateStepRequest>> steps) {
}
