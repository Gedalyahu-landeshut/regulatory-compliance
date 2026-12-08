package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialOriginType;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialOriginTypeRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialOriginTypeResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialOriginTypeRequest;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.OriginTypeMapper;

import java.util.List;

/**
 * Static utility mapper for RawMaterialOriginType entity and DTOs.
 *
 * <p>
 * Provides conversion methods between entity and data transfer objects with a focus on immutability and functional
 * programming patterns.
 *
 * @since 4.2.0
 */
public final class RawMaterialOriginTypeMapper {

    private RawMaterialOriginTypeMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a CreateRawMaterialOriginTypeRequest to a RawMaterialOriginType entity.
     *
     * <p>
     * Note: The raw material and origin type relationships must be set by the caller, as they are loaded separately.
     *
     * @param request the creation request
     * @return the domain entity
     */
    public static RawMaterialOriginType toEntity(CreateRawMaterialOriginTypeRequest request) {
        return RawMaterialOriginType.builder().percentage(request.percentage()).displayOrder(request.displayOrder())
                .build();
    }

    /**
     * Converts a RawMaterialOriginType entity to a response DTO.
     *
     * @param entity the domain entity
     * @return the response DTO
     */
    public static RawMaterialOriginTypeResponse toResponse(RawMaterialOriginType entity) {
        return new RawMaterialOriginTypeResponse(entity.getId(), entity.getRawMaterial().getId(),
                OriginTypeMapper.toResponse(entity.getOriginType()), entity.getPercentage(), entity.getDisplayOrder(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of RawMaterialOriginType entities to response DTOs.
     *
     * @param entities the list of domain entities
     * @return list of response DTOs
     */
    public static List<RawMaterialOriginTypeResponse> toResponseList(List<RawMaterialOriginType> entities) {
        return entities.stream().map(RawMaterialOriginTypeMapper::toResponse).toList();
    }

    /**
     * Updates an existing RawMaterialOriginType entity with data from an update request.
     *
     * @param entity the entity to update
     * @param request the update request containing optional fields
     */
    public static void updateEntity(RawMaterialOriginType entity, UpdateRawMaterialOriginTypeRequest request) {
        request.percentage().ifPresent(entity::setPercentage);
        request.displayOrder().ifPresent(entity::setDisplayOrder);
    }
}
