package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpmStatus;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialSpmStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialSpmStatusResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.SpmStatusResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialSpmStatusRequest;

import java.util.List;

/**
 * Static utility mapper for RawMaterialSpmStatus entity and DTOs.
 *
 * <p>
 * Provides conversion methods between entity and data transfer objects with a focus on immutability and functional
 * programming patterns.
 * </p>
 *
 * @since 1.0
 */
public final class RawMaterialSpmStatusMapper {

    private RawMaterialSpmStatusMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a CreateRawMaterialSpmStatusRequest to a RawMaterialSpmStatus entity.
     *
     * <p>
     * Note: The rawMaterial and spmStatus relationships must be set by the caller, as they are loaded separately.
     * </p>
     *
     * @param request the creation request
     * @return the domain entity
     */
    public static RawMaterialSpmStatus toEntity(CreateRawMaterialSpmStatusRequest request) {
        return RawMaterialSpmStatus.builder().statusJustification(request.statusJustification())
                .assessmentMethod(request.assessmentMethod()).results(request.results()).build();
    }

    /**
     * Converts a RawMaterialSpmStatus entity to a response DTO.
     *
     * @param entity the domain entity
     * @return the response DTO
     */
    public static RawMaterialSpmStatusResponse toResponse(RawMaterialSpmStatus entity) {
        SpmStatusResponse spmStatusResponse =
                entity.getSpmStatus() != null ? SpmStatusMapper.toResponse(entity.getSpmStatus()) : null;
        return new RawMaterialSpmStatusResponse(entity.getId(), entity.getRawMaterial().getId(),
                entity.getSpmStatus().getId(), spmStatusResponse, entity.getStatusJustification(),
                entity.getAssessmentMethod(), entity.getResults(), entity.getCreatedDate(), entity.getModifiedDate(),
                entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of RawMaterialSpmStatus entities to response DTOs.
     *
     * @param entities the list of domain entities
     * @return list of response DTOs
     */
    public static List<RawMaterialSpmStatusResponse> toResponseList(List<RawMaterialSpmStatus> entities) {
        return entities.stream().map(RawMaterialSpmStatusMapper::toResponse).toList();
    }

    /**
     * Updates an existing RawMaterialSpmStatus entity with data from an update request.
     *
     * @param entity the entity to update
     * @param request the update request containing optional fields
     */
    public static void updateEntity(RawMaterialSpmStatus entity, UpdateRawMaterialSpmStatusRequest request) {
        request.statusJustification().ifPresent(entity::setStatusJustification);
        request.assessmentMethod().ifPresent(entity::setAssessmentMethod);
        request.results().ifPresent(entity::setResults);
    }
}
