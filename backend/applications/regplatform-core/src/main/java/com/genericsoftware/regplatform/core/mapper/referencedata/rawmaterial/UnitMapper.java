package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.UnitType;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateUnitRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateUnitRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UnitResponse;
import java.util.List;

/**
 * Static utility mapper for converting between Unit entities and DTOs.
 *
 * @since 1.0
 */
public final class UnitMapper {

    private UnitMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a CreateUnitRequest to a Unit entity.
     *
     * <p>
     * The {@link UnitType} is resolved by the service (so an unknown id surfaces as a precise 404) and passed in
     * already-loaded.
     *
     * @param request the create request
     * @param unitType the resolved unit type referenced by {@code request.unitTypeId()}
     * @return the unit entity
     */
    public static Unit toEntity(CreateUnitRequest request, UnitType unitType) {
        return Unit.builder().code(request.code()).name(request.name()).unitType(unitType)
                .isDefault(request.isDefault() != null ? request.isDefault() : false).build();
    }

    /**
     * Converts a Unit entity to a UnitResponse DTO.
     *
     * @param entity the unit entity
     * @return the unit response
     */
    public static UnitResponse toResponse(Unit entity) {
        UnitType unitType = entity.getUnitType();
        return new UnitResponse(entity.getId(), entity.getCode(), entity.getName(),
                unitType != null ? unitType.getId() : null, unitType != null ? unitType.getName() : null,
                entity.getIsDefault(), entity.getActive(), entity.getCreatedDate(), entity.getModifiedDate(),
                entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of Unit entities to a list of UnitResponse DTOs.
     *
     * @param entities the list of unit entities
     * @return the list of unit responses
     */
    public static List<UnitResponse> toResponseList(List<Unit> entities) {
        return entities.stream().map(UnitMapper::toResponse).toList();
    }

    /**
     * Updates a Unit entity with values from an UpdateUnitRequest.
     *
     * <p>
     * Only fields present in the request (non-empty Optional) are updated. The unit type is not applied here: it is a
     * relation the service must resolve first, so it is passed in already-loaded (or {@code null} when the request does
     * not change it).
     *
     * @param entity the unit entity to update
     * @param request the update request
     * @param unitType the resolved new unit type, or {@code null} to leave the current one unchanged
     * @return the updated entity
     */
    public static Unit updateEntity(Unit entity, UpdateUnitRequest request, UnitType unitType) {
        request.code().ifPresent(entity::setCode);
        request.name().ifPresent(entity::setName);
        if (unitType != null) {
            entity.setUnitType(unitType);
        }
        request.isDefault().ifPresent(entity::setIsDefault);
        request.active().ifPresent(entity::setActive);
        return entity;
    }
}
