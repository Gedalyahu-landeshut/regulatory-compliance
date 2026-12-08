package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSustainabilityComponent;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialSustainabilityComponentRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialSustainabilityComponentResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialSustainabilityComponentRequest;
import com.genericsoftware.regplatform.core.mapper.referencedata.shared.CountryMapper;

import java.util.List;

/**
 * Static utility mapper for RawMaterialSustainabilityComponent entity and DTOs.
 *
 * <p>
 * Provides conversion methods between entity and data transfer objects with a focus on immutability and functional
 * programming patterns.
 *
 * @since 4.1.1
 */
public final class RawMaterialSustainabilityComponentMapper {

    private RawMaterialSustainabilityComponentMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a CreateRawMaterialSustainabilityComponentRequest to a RawMaterialSustainabilityComponent entity.
     *
     * @param rawMaterialId the raw material ID (not used in entity creation but included for API consistency)
     * @param request the creation request
     * @return the domain entity
     */
    public static RawMaterialSustainabilityComponent toEntity(java.util.UUID rawMaterialId,
            CreateRawMaterialSustainabilityComponentRequest request) {
        return RawMaterialSustainabilityComponent.builder().component(request.component())
                .certification(request.certification()).certificationNumber(request.certificationNumber())
                .displayOrder(request.displayOrder()).build();
    }

    /**
     * Converts a RawMaterialSustainabilityComponent entity to a response DTO.
     *
     * @param entity the domain entity
     * @return the response DTO
     */
    public static RawMaterialSustainabilityComponentResponse toResponse(RawMaterialSustainabilityComponent entity) {
        return new RawMaterialSustainabilityComponentResponse(entity.getId(), entity.getRawMaterial().getId(),
                entity.getComponent(), entity.getCertification(), entity.getCertificationNumber(),
                entity.getGeographicOrigin() != null ? CountryMapper.toResponse(entity.getGeographicOrigin()) : null,
                entity.getDisplayOrder(), entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(),
                entity.getModifiedBy());
    }

    /**
     * Converts a list of RawMaterialSustainabilityComponent entities to response DTOs.
     *
     * @param entities the list of domain entities
     * @return list of response DTOs
     */
    public static List<RawMaterialSustainabilityComponentResponse> toResponseList(
            List<RawMaterialSustainabilityComponent> entities) {
        return entities.stream().map(RawMaterialSustainabilityComponentMapper::toResponse).toList();
    }

    /**
     * Updates an existing RawMaterialSustainabilityComponent entity with data from an update request.
     *
     * @param entity the entity to update
     * @param request the update request containing optional fields
     */
    public static void updateEntity(RawMaterialSustainabilityComponent entity,
            UpdateRawMaterialSustainabilityComponentRequest request) {
        request.component().ifPresent(entity::setComponent);
        request.certification().ifPresent(entity::setCertification);
        request.certificationNumber().ifPresent(entity::setCertificationNumber);
        request.displayOrder().ifPresent(entity::setDisplayOrder);
    }
}
