package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.UnitType;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateUnitTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UnitTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateUnitTypeRequest;

import java.util.List;

/**
 * Static utility mapper for converting between {@link UnitType} entities and DTOs.
 *
 * @since 4.3
 */
public final class UnitTypeMapper {

    private UnitTypeMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a CreateUnitTypeRequest to a UnitType entity.
     *
     * @param request the create request
     * @return the unit type entity (not yet persisted)
     */
    public static UnitType toEntity(CreateUnitTypeRequest request) {
        return UnitType.builder().code(request.code()).name(request.name())
                .active(request.active() != null ? request.active().orElse(true) : true).build();
    }

    /**
     * Converts a UnitType entity to a UnitTypeResponse DTO.
     *
     * @param entity the unit type entity
     * @return the unit type response
     */
    public static UnitTypeResponse toResponse(UnitType entity) {
        return new UnitTypeResponse(entity.getId(), entity.getCode(), entity.getName(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of UnitType entities to a list of UnitTypeResponse DTOs.
     *
     * @param entities the list of unit type entities
     * @return the list of unit type responses
     */
    public static List<UnitTypeResponse> toResponseList(List<UnitType> entities) {
        return entities.stream().map(UnitTypeMapper::toResponse).toList();
    }

    /**
     * Applies partial updates from an UpdateUnitTypeRequest to an existing entity.
     *
     * @param entity the unit type entity to update in place
     * @param request the update request
     * @return the updated entity
     */
    public static UnitType updateEntity(UnitType entity, UpdateUnitTypeRequest request) {
        request.code().ifPresent(entity::setCode);
        request.name().ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
        return entity;
    }
}
