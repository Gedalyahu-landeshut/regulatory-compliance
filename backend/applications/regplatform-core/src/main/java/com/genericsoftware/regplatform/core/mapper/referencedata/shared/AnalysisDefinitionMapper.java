package com.genericsoftware.regplatform.core.mapper.referencedata.shared;

import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisDefinition;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.AnalysisDefinitionResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.CreateAnalysisDefinitionRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.UpdateAnalysisDefinitionRequest;

import java.util.List;

/**
 * Static utility mapper for {@link AnalysisDefinition} entities.
 *
 * <p>
 * Converts between the entity and its DTOs using static methods following the project mapper pattern.
 * </p>
 *
 * @since 4.2
 */
public final class AnalysisDefinitionMapper {

    private AnalysisDefinitionMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a {@link CreateAnalysisDefinitionRequest} to an {@link AnalysisDefinition} entity.
     *
     * @param request the create request
     * @return a new entity (not yet persisted)
     */
    public static AnalysisDefinition toEntity(CreateAnalysisDefinitionRequest request) {
        return AnalysisDefinition.builder().name(request.name()).resultType(request.resultType())
                .hasUnit(request.hasUnit() != null ? request.hasUnit().orElse(false) : false)
                .active(request.active() != null ? request.active().orElse(true) : true).build();
    }

    /**
     * Converts an {@link AnalysisDefinition} entity to an {@link AnalysisDefinitionResponse}.
     *
     * @param entity the entity
     * @return the response DTO
     */
    public static AnalysisDefinitionResponse toResponse(AnalysisDefinition entity) {
        return new AnalysisDefinitionResponse(entity.getId(), entity.getName(), entity.getResultType(),
                entity.getHasUnit(), entity.getActive(), entity.getCreatedDate(), entity.getModifiedDate(),
                entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of entities to a list of response DTOs.
     *
     * @param entities the entities
     * @return list of response DTOs
     */
    public static List<AnalysisDefinitionResponse> toResponseList(List<AnalysisDefinition> entities) {
        return entities.stream().map(AnalysisDefinitionMapper::toResponse).toList();
    }

    /**
     * Applies partial updates from an {@link UpdateAnalysisDefinitionRequest} to an existing entity.
     *
     * @param request the update request
     * @param entity the entity to update in place
     */
    public static void updateEntity(UpdateAnalysisDefinitionRequest request, AnalysisDefinition entity) {
        request.name().ifPresent(entity::setName);
        request.hasUnit().ifPresent(entity::setHasUnit);
        request.active().ifPresent(entity::setActive);
    }
}
