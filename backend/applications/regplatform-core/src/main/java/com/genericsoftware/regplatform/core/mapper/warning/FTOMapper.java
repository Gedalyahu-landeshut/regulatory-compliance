package com.genericsoftware.regplatform.core.mapper.warning;

import com.genericsoftware.regplatform.core.domain.warning.RawMaterialFTO;
import com.genericsoftware.regplatform.core.dto.warning.FTOResponse;
import com.genericsoftware.regplatform.core.dto.warning.UpdateFTORequest;

/**
 * Static utility mapper for RawMaterialFTO entity and DTOs.
 *
 * <p>
 * Provides conversion methods between entity and data transfer objects with a focus on immutability and functional
 * programming patterns.
 *
 * @since 1.0
 */
public final class FTOMapper {

    private FTOMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a RawMaterialFTO entity to a response DTO.
     *
     * @param entity the domain entity
     * @return the response DTO
     */
    public static FTOResponse toResponse(RawMaterialFTO entity) {
        return new FTOResponse(entity.getId(), entity.getRawMaterial().getId(), entity.getFtoText(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Updates an existing RawMaterialFTO entity with data from an update request.
     *
     * @param entity the entity to update
     * @param request the update request containing optional fields
     */
    public static void updateEntity(RawMaterialFTO entity, UpdateFTORequest request) {
        request.ftoText().ifPresent(entity::setFtoText);
    }
}
