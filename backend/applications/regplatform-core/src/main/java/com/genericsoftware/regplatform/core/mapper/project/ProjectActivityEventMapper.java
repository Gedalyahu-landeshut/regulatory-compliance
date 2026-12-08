package com.genericsoftware.regplatform.core.mapper.project;

import com.genericsoftware.regplatform.core.domain.project.ProjectActivityEvent;
import com.genericsoftware.regplatform.core.dto.project.ActivityItemResponse;

import java.util.List;

/**
 * Static utility mapper for ProjectActivityEvent entity.
 *
 * @since 1.0
 */
public final class ProjectActivityEventMapper {

    private ProjectActivityEventMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    public static ActivityItemResponse toResponse(ProjectActivityEvent entity) {
        return new ActivityItemResponse(entity.getId(), entity.getEntityType(), entity.getEntityId(),
                entity.getIconKind(), entity.getTitle(), entity.getSubtitle(), entity.getOccurredAt());
    }

    public static List<ActivityItemResponse> toResponseList(List<ProjectActivityEvent> entities) {
        return entities.stream().map(ProjectActivityEventMapper::toResponse).toList();
    }
}
