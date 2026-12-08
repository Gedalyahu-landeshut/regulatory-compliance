package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.CarbonFootprintUnit;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateCarbonFootprintUnitRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CarbonFootprintUnitResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateCarbonFootprintUnitRequest;

import java.util.List;

/**
 * Mapper for CarbonFootprintUnit entities and DTOs.
 *
 * <p>
 * Provides static utility methods to convert between CarbonFootprintUnit domain entities and their corresponding DTOs
 * (Create, Update, Response).
 *
 * @since 1.0
 */
public final class CarbonFootprintUnitMapper {

    private CarbonFootprintUnitMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a CreateCarbonFootprintUnitRequest to a CarbonFootprintUnit entity.
     *
     * @param request the creation request
     * @return the new CarbonFootprintUnit entity (not persisted)
     */
    public static CarbonFootprintUnit toEntity(CreateCarbonFootprintUnitRequest request) {
        return CarbonFootprintUnit.builder().name(request.name()).build();
    }

    /**
     * Converts a CarbonFootprintUnit entity to a CarbonFootprintUnitResponse.
     *
     * @param entity the entity to convert
     * @return the response DTO
     */
    public static CarbonFootprintUnitResponse toResponse(CarbonFootprintUnit entity) {
        return new CarbonFootprintUnitResponse(entity.getId(), entity.getName(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of CarbonFootprintUnit entities to a list of CarbonFootprintUnitResponse DTOs.
     *
     * @param entities the entities to convert
     * @return the response DTOs
     */
    public static List<CarbonFootprintUnitResponse> toResponseList(List<CarbonFootprintUnit> entities) {
        return entities.stream().map(CarbonFootprintUnitMapper::toResponse).toList();
    }

    /**
     * Updates a CarbonFootprintUnit entity with values from an UpdateCarbonFootprintUnitRequest.
     *
     * <p>
     * Only fields present in the request are updated.
     *
     * @param entity the entity to update
     * @param request the update request
     * @return the updated entity (still requires persistence)
     */
    public static CarbonFootprintUnit updateEntity(CarbonFootprintUnit entity,
            UpdateCarbonFootprintUnitRequest request) {
        request.name().ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
        return entity;
    }
}
