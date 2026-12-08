package com.genericsoftware.regplatform.core.mapper.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.ProjectStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateProjectStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.ProjectStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateProjectStatusRequest;

import java.util.List;

/**
 * Static utility mapper for ProjectStatus entity.
 *
 * @since 1.0
 */
public final class ProjectStatusMapper {

    private ProjectStatusMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    public static ProjectStatus toEntity(CreateProjectStatusRequest request) {
        return ProjectStatus.builder().name(request.name()).color(request.color()).build();
    }

    public static ProjectStatusResponse toResponse(ProjectStatus entity) {
        return new ProjectStatusResponse(entity.getId(), entity.getName(), entity.getColor(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static List<ProjectStatusResponse> toResponseList(List<ProjectStatus> entities) {
        return entities.stream().map(ProjectStatusMapper::toResponse).toList();
    }

    public static void updateEntity(UpdateProjectStatusRequest request, ProjectStatus entity) {
        request.name().ifPresent(entity::setName);
        request.color().ifPresent(entity::setColor);
        request.active().ifPresent(entity::setActive);
    }
}
