package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.SpmStatus;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateSpmStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.SpmStatusResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateSpmStatusRequest;

import java.util.List;

/**
 * Static utility mapper for SpmStatus entity and DTOs.
 *
 * <p>
 * Provides conversion methods between entity and data transfer objects with a focus on immutability and functional
 * programming patterns.
 * </p>
 *
 * @since 1.0
 */
public final class SpmStatusMapper {

    private SpmStatusMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a CreateSpmStatusRequest to a SpmStatus entity.
     *
     * @param request the creation request
     * @return the domain entity
     */
    public static SpmStatus toEntity(CreateSpmStatusRequest request) {
        return SpmStatus.builder().statusValue(request.statusValue()).statusJustification(request.statusJustification())
                .assessmentMethod(request.assessmentMethod()).results(request.results()).build();
    }

    /**
     * Converts a SpmStatus entity to a response DTO.
     *
     * @param entity the domain entity
     * @return the response DTO
     */
    public static SpmStatusResponse toResponse(SpmStatus entity) {
        return new SpmStatusResponse(entity.getId(), entity.getStatusValue(), entity.getStatusJustification(),
                entity.getAssessmentMethod(), entity.getResults(), entity.getActive(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of SpmStatus entities to response DTOs.
     *
     * @param entities the list of domain entities
     * @return list of response DTOs
     */
    public static List<SpmStatusResponse> toResponseList(List<SpmStatus> entities) {
        return entities.stream().map(SpmStatusMapper::toResponse).toList();
    }

    /**
     * Updates an existing SpmStatus entity with data from an update request.
     *
     * @param entity the entity to update
     * @param request the update request containing optional fields
     */
    public static void updateEntity(SpmStatus entity, UpdateSpmStatusRequest request) {
        request.statusValue().ifPresent(entity::setStatusValue);
        request.statusJustification().ifPresent(entity::setStatusJustification);
        request.assessmentMethod().ifPresent(entity::setAssessmentMethod);
        request.results().ifPresent(entity::setResults);
        request.active().ifPresent(entity::setActive);
    }
}
