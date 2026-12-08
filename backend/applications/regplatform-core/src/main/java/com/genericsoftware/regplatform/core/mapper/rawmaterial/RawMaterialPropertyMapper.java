package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialProperty;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialPropertyId;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialPropertyRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialPropertyResponse;

import java.util.List;

/**
 * Mapper utility for converting between RawMaterialProperty entities and DTOs.
 *
 * <p>
 * Provides static methods for entity-to-DTO and DTO-to-entity conversions using the composite key
 * (RawMaterialPropertyId). No instantiation is allowed.
 *
 * @since 1.0
 */
public final class RawMaterialPropertyMapper {

    private RawMaterialPropertyMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a creation request to a raw material property entity.
     *
     * <p>
     * Creates a new RawMaterialProperty with a composite key built from the request IDs.
     *
     * @param request the creation request containing raw material and property definition IDs
     * @return the raw material property entity with composite key
     * @since 1.0
     */
    public static RawMaterialProperty toEntity(CreateRawMaterialPropertyRequest request) {
        RawMaterialPropertyId id = RawMaterialPropertyId.builder().rawMaterialId(request.rawMaterialId())
                .rawMaterialPropertyDefinitionId(request.propertyDefinitionId()).build();

        return RawMaterialProperty.builder().id(id).build();
    }

    /**
     * Converts a raw material property entity to a response DTO.
     *
     * @param entity the raw material property entity
     * @return the response DTO with composite key components
     * @since 1.0
     */
    public static RawMaterialPropertyResponse toResponse(RawMaterialProperty entity) {
        return new RawMaterialPropertyResponse(entity.getId().getRawMaterialId(),
                entity.getId().getRawMaterialPropertyDefinitionId(), entity.getCreatedDate(), entity.getModifiedDate(),
                entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of raw material property entities to response DTOs.
     *
     * @param entities the list of entities
     * @return the list of response DTOs
     * @since 1.0
     */
    public static List<RawMaterialPropertyResponse> toResponseList(List<RawMaterialProperty> entities) {
        return entities.stream().map(RawMaterialPropertyMapper::toResponse).toList();
    }
}
