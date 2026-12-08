package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialTestingStatus;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialTestingStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialTestingStatusResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialTestingStatusRequest;

import java.util.List;

/**
 * Static utility mapper for RawMaterialTestingStatus entity and DTOs.
 *
 * <p>
 * Provides bidirectional mapping between domain entities and data transfer objects.
 *
 * <p>
 * Usage:
 * 
 * <pre>
 * // Create entity from request
 * RawMaterialTestingStatus entity = RawMaterialTestingStatusMapper.toEntity(request);
 *
 * // Convert entity to response
 * RawMaterialTestingStatusResponse response = RawMaterialTestingStatusMapper.toResponse(entity);
 *
 * // Update existing entity
 * RawMaterialTestingStatusMapper.updateEntity(entity, updateRequest);
 * </pre>
 *
 * @since 1.1
 */
public final class RawMaterialTestingStatusMapper {

    private RawMaterialTestingStatusMapper() {
        // Prevent instantiation
    }

    /**
     * Maps a create request DTO to a domain entity.
     *
     * <p>
     * Note: The raw material reference must be set by the service layer.
     *
     * @param request the create request containing testing status data
     * @return a new RawMaterialTestingStatus entity with requested fields populated
     */
    public static RawMaterialTestingStatus toEntity(CreateRawMaterialTestingStatusRequest request) {
        return RawMaterialTestingStatus.builder().noAnimalTestingAfterMarch2009(request.noAnimalTestingAfterMarch2009())
                .comment(request.comment()).build();
    }

    /**
     * Maps a domain entity to a response DTO.
     *
     * <p>
     * Includes all entity fields and audit information.
     *
     * @param entity the entity to convert
     * @return a response DTO containing all entity data
     */
    public static RawMaterialTestingStatusResponse toResponse(RawMaterialTestingStatus entity) {
        return new RawMaterialTestingStatusResponse(entity.getId(), entity.getRawMaterial().getId(),
                entity.getNoAnimalTestingAfterMarch2009(), entity.getComment(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Maps a list of entities to a list of response DTOs.
     *
     * <p>
     * Maintains order and stream processing semantics.
     *
     * @param entities the list of entities to convert
     * @return a list of response DTOs
     */
    public static List<RawMaterialTestingStatusResponse> toResponseList(List<RawMaterialTestingStatus> entities) {
        return entities.stream().map(RawMaterialTestingStatusMapper::toResponse).toList();
    }

    /**
     * Updates an existing entity with partial data from an update request.
     *
     * <p>
     * Only non-null fields from the request will be updated. This supports partial update semantics.
     *
     * <p>
     * Usage:
     * 
     * <pre>
     * RawMaterialTestingStatusMapper.updateEntity(entity, request);
     * repository.save(entity);
     * </pre>
     *
     * @param entity the entity to update
     * @param request the update request with nullable fields
     * @return the updated entity (same reference)
     */
    public static RawMaterialTestingStatus updateEntity(RawMaterialTestingStatus entity,
            UpdateRawMaterialTestingStatusRequest request) {
        if (request.noAnimalTestingAfterMarch2009() != null) {
            entity.setNoAnimalTestingAfterMarch2009(request.noAnimalTestingAfterMarch2009());
        }
        if (request.comment() != null) {
            entity.setComment(request.comment());
        }
        return entity;
    }
}
