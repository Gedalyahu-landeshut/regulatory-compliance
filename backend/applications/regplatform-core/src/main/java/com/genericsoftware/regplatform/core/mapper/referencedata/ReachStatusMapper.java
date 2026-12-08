package com.genericsoftware.regplatform.core.mapper.referencedata;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ReachStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.ReachStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.CreateReachStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.UpdateReachStatusRequest;

import java.util.List;

/**
 * Static utility mapper for ReachStatus entities and DTOs.
 *
 * @since 5.1
 */
public final class ReachStatusMapper {

    private ReachStatusMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a create request to a ReachStatus entity.
     *
     * @param request the create request
     * @return the constructed entity
     */
    public static ReachStatus toEntity(CreateReachStatusRequest request) {
        return ReachStatus.builder().code(request.code()).description(request.description())
                .displayOrder(request.displayOrder()).build();
    }

    /**
     * Converts a ReachStatus entity to a response DTO.
     *
     * @param entity the entity to convert
     * @return the response DTO
     */
    public static ReachStatusResponse toResponse(ReachStatus entity) {
        return new ReachStatusResponse(entity.getId(), entity.getCode(), entity.getDescription(),
                entity.getDisplayOrder(), entity.getActive(), entity.getCreatedDate(), entity.getCreatedBy(),
                entity.getModifiedDate(), entity.getModifiedBy());
    }

    /**
     * Converts a list of ReachStatus entities to response DTOs.
     *
     * @param entities the entities to convert
     * @return a list of response DTOs
     */
    public static List<ReachStatusResponse> toResponseList(List<ReachStatus> entities) {
        return entities.stream().map(ReachStatusMapper::toResponse).toList();
    }

    /**
     * Applies partial updates from an update request to an entity.
     *
     * @param entity the entity to update
     * @param request the update request
     * @return the updated entity
     */
    public static ReachStatus updateEntity(ReachStatus entity, UpdateReachStatusRequest request) {
        request.code().ifPresent(entity::setCode);
        request.description().ifPresent(entity::setDescription);
        request.displayOrder().ifPresent(entity::setDisplayOrder);
        request.active().ifPresent(entity::setActive);
        return entity;
    }
}
