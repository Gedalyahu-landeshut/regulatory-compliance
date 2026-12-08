package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialPropertyDefinition;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialPropertyDefinitionRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialPropertyDefinitionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialPropertyDefinitionRequest;

import java.util.List;

/**
 * Mapper for converting between RawMaterialPropertyDefinition entity and DTOs.
 *
 * <p>
 * Provides static utility methods for entity-DTO conversions with no instantiation.
 *
 * @since 1.0
 */
public final class RawMaterialPropertyDefinitionMapper {

    private RawMaterialPropertyDefinitionMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a creation request to a RawMaterialPropertyDefinition entity.
     *
     * @param request the creation request
     * @return the entity ready for persistence
     */
    public static RawMaterialPropertyDefinition toEntity(CreateRawMaterialPropertyDefinitionRequest request) {
        return RawMaterialPropertyDefinition.builder().name(request.name()).build();
    }

    /**
     * Converts a RawMaterialPropertyDefinition entity to a response DTO.
     *
     * @param entity the entity to convert
     * @return the response DTO with all fields including audit information
     */
    public static RawMaterialPropertyDefinitionResponse toResponse(RawMaterialPropertyDefinition entity) {
        return new RawMaterialPropertyDefinitionResponse(entity.getId(), entity.getName(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of RawMaterialPropertyDefinition entities to response DTOs.
     *
     * @param entities the entities to convert
     * @return list of response DTOs
     */
    public static List<RawMaterialPropertyDefinitionResponse> toResponseList(
            List<RawMaterialPropertyDefinition> entities) {
        return entities.stream().map(RawMaterialPropertyDefinitionMapper::toResponse).toList();
    }

    /**
     * Updates an existing entity with values from an update request.
     *
     * <p>
     * Only fields present in the request are updated.
     *
     * @param entity the entity to update
     * @param request the update request
     * @return the updated entity
     */
    public static RawMaterialPropertyDefinition updateEntity(RawMaterialPropertyDefinition entity,
            UpdateRawMaterialPropertyDefinitionRequest request) {
        request.name().ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
        return entity;
    }
}
