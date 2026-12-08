package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialCountryOrigin;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialCountryOriginRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialCountryOriginResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialCountryOriginRequest;
import com.genericsoftware.regplatform.core.mapper.referencedata.shared.CountryMapper;

import java.util.List;

/**
 * Static utility mapper for RawMaterialCountryOrigin entity and DTOs.
 *
 * <p>
 * Provides conversion methods between entity and data transfer objects with a focus on immutability and functional
 * programming patterns.
 *
 * @since 4.1.1
 */
public final class RawMaterialCountryOriginMapper {

    private RawMaterialCountryOriginMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a CreateRawMaterialCountryOriginRequest to a RawMaterialCountryOrigin entity.
     *
     * @param rawMaterialId the raw material ID (not used in entity creation but included for API consistency)
     * @param request the creation request
     * @return the domain entity
     */
    public static RawMaterialCountryOrigin toEntity(java.util.UUID rawMaterialId,
            CreateRawMaterialCountryOriginRequest request) {
        return RawMaterialCountryOrigin.builder().percentage(request.percentage()).displayOrder(request.displayOrder())
                .build();
    }

    /**
     * Converts a RawMaterialCountryOrigin entity to a response DTO.
     *
     * @param entity the domain entity
     * @return the response DTO
     */
    public static RawMaterialCountryOriginResponse toResponse(RawMaterialCountryOrigin entity) {
        return new RawMaterialCountryOriginResponse(entity.getId(), entity.getRawMaterial().getId(),
                CountryMapper.toResponse(entity.getCountry()), entity.getPercentage(), entity.getDisplayOrder(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of RawMaterialCountryOrigin entities to response DTOs.
     *
     * @param entities the list of domain entities
     * @return list of response DTOs
     */
    public static List<RawMaterialCountryOriginResponse> toResponseList(List<RawMaterialCountryOrigin> entities) {
        return entities.stream().map(RawMaterialCountryOriginMapper::toResponse).toList();
    }

    /**
     * Updates an existing RawMaterialCountryOrigin entity with data from an update request.
     *
     * @param entity the entity to update
     * @param request the update request containing optional fields
     */
    public static void updateEntity(RawMaterialCountryOrigin entity, UpdateRawMaterialCountryOriginRequest request) {
        request.percentage().ifPresent(entity::setPercentage);
        request.displayOrder().ifPresent(entity::setDisplayOrder);
    }
}
