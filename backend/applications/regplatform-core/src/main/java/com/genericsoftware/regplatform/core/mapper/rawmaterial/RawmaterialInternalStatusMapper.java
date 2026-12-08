package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialInternalStatus;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialInternalStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialInternalStatusResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialInternalStatusRequest;
import java.util.List;

/**
 * Static utility mapper for RawmaterialInternalStatus entity.
 *
 * <p>
 * Converts between RawmaterialInternalStatus entities and DTOs using static methods.
 *
 * @since 1.0
 */
public final class RawmaterialInternalStatusMapper {

    private RawmaterialInternalStatusMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateRawmaterialInternalStatusRequest to a RawmaterialInternalStatus entity.
     *
     * @param request the create request
     * @return a new RawmaterialInternalStatus entity
     */
    public static RawmaterialInternalStatus toEntity(CreateRawmaterialInternalStatusRequest request) {
        return RawmaterialInternalStatus.builder().rawmaterialId(request.rawmaterialId())
                .internalStatusId(request.internalStatusId()).build();
    }

    /**
     * Converts a RawmaterialInternalStatus entity to a RawmaterialInternalStatusResponse.
     *
     * @param entity the entity
     * @return the response DTO
     */
    public static RawmaterialInternalStatusResponse toResponse(RawmaterialInternalStatus entity) {
        String statusCode = entity.getInternalStatus() != null ? entity.getInternalStatus().getCode() : null;
        String statusColor = entity.getInternalStatus() != null ? entity.getInternalStatus().getColor() : null;

        return new RawmaterialInternalStatusResponse(entity.getId(), entity.getRawmaterialId(),
                entity.getInternalStatusId(), statusCode, statusColor, entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of RawmaterialInternalStatus entities to a list of responses.
     *
     * @param entities the entities
     * @return list of response DTOs
     */
    public static List<RawmaterialInternalStatusResponse> toResponseList(List<RawmaterialInternalStatus> entities) {
        return entities.stream().map(RawmaterialInternalStatusMapper::toResponse).toList();
    }

    /**
     * Updates a RawmaterialInternalStatus entity with values from an UpdateRawmaterialInternalStatusRequest.
     *
     * @param request the update request
     * @param entity the entity to update
     */
    public static void updateEntity(UpdateRawmaterialInternalStatusRequest request, RawmaterialInternalStatus entity) {
        request.internalStatusId().ifPresent(entity::setInternalStatusId);
    }
}
