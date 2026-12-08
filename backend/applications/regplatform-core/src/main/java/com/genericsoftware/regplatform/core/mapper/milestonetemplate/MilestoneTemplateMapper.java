package com.genericsoftware.regplatform.core.mapper.milestonetemplate;

import com.genericsoftware.regplatform.core.domain.milestonetemplate.MilestoneTemplate;
import com.genericsoftware.regplatform.core.domain.milestonetemplate.MilestoneTemplateStep;
import com.genericsoftware.regplatform.core.dto.milestonetemplate.MilestoneTemplateResponse;
import com.genericsoftware.regplatform.core.dto.milestonetemplate.MilestoneTemplateStepResponse;

import java.util.List;

/**
 * Static utility mapper for MilestoneTemplate entity.
 *
 * @since 1.0
 */
public final class MilestoneTemplateMapper {

    private MilestoneTemplateMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    public static MilestoneTemplateResponse toResponse(MilestoneTemplate entity) {
        List<MilestoneTemplateStepResponse> steps =
                entity.getSteps().stream().map(MilestoneTemplateMapper::toStepResponse).toList();
        return new MilestoneTemplateResponse(entity.getId(), entity.getName(), entity.getActive(), steps,
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static MilestoneTemplateStepResponse toStepResponse(MilestoneTemplateStep step) {
        return new MilestoneTemplateStepResponse(step.getId(), step.getLabelName(), step.getSortOrder());
    }

    public static List<MilestoneTemplateResponse> toResponseList(List<MilestoneTemplate> entities) {
        return entities.stream().map(MilestoneTemplateMapper::toResponse).toList();
    }
}
