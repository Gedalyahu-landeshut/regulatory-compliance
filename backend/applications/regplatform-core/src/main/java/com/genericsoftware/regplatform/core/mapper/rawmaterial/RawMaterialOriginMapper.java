package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialOrigin;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialOriginRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialOriginResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialOriginRequest;
import com.genericsoftware.regplatform.core.mapper.referencedata.shared.MainOriginMapper;

import java.util.List;

/**
 * Static utility mapper for RawMaterialOrigin entity and DTOs.
 *
 * <p>
 * Provides conversion methods between entity and data transfer objects with a focus on immutability and functional
 * programming patterns.
 *
 * @since 4.1.1
 */
public final class RawMaterialOriginMapper {

    private RawMaterialOriginMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a CreateRawMaterialOriginRequest to a RawMaterialOrigin entity.
     *
     * <p>
     * Note: The raw material and country relationships must be set by the caller, as they are loaded separately.
     *
     * @param request the creation request
     * @return the domain entity
     */
    public static RawMaterialOrigin toEntity(CreateRawMaterialOriginRequest request) {
        return RawMaterialOrigin.builder().percentage(request.percentage()).displayOrder(request.displayOrder())
                .build();
    }

    /**
     * Converts a RawMaterialOrigin entity to a response DTO.
     *
     * @param entity the domain entity
     * @return the response DTO
     */
    public static RawMaterialOriginResponse toResponse(RawMaterialOrigin entity) {
        return new RawMaterialOriginResponse(entity.getId(), entity.getRawMaterial().getId(),
                MainOriginMapper.toResponse(entity.getMainOrigin()), entity.getPercentage(), entity.getDisplayOrder(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of RawMaterialOrigin entities to response DTOs.
     *
     * @param entities the list of domain entities
     * @return list of response DTOs
     */
    public static List<RawMaterialOriginResponse> toResponseList(List<RawMaterialOrigin> entities) {
        return entities.stream().map(RawMaterialOriginMapper::toResponse).toList();
    }

    /**
     * Updates an existing RawMaterialOrigin entity with data from an update request.
     *
     * @param entity the entity to update
     * @param request the update request containing optional fields
     */
    public static void updateEntity(RawMaterialOrigin entity, UpdateRawMaterialOriginRequest request) {
        request.percentage().ifPresent(entity::setPercentage);
        request.displayOrder().ifPresent(entity::setDisplayOrder);
    }
}
