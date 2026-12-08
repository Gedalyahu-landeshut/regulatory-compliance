package com.genericsoftware.regplatform.core.mapper.warning;

import com.genericsoftware.regplatform.core.domain.warning.RawMaterialWarning;
import com.genericsoftware.regplatform.core.dto.warning.WarningResponse;
import com.genericsoftware.regplatform.core.dto.warning.UpdateWarningRequest;

import java.util.List;
import java.util.Optional;

/**
 * Static utility mapper for RawMaterialWarning entity and DTOs.
 *
 * <p>
 * Provides conversion methods between entity and data transfer objects with a focus on immutability and functional
 * programming patterns.
 *
 * @since 1.0
 */
public final class WarningMapper {

    private WarningMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a RawMaterialWarning entity to a response DTO.
     *
     * @param entity the domain entity
     * @return the response DTO
     */
    public static WarningResponse toResponse(RawMaterialWarning entity) {
        return new WarningResponse(entity.getId(), entity.getRawMaterial().getId(),
                AlertLabelMapper.toResponse(entity.getAlertLabel()), entity.getPictogram(),
                Optional.ofNullable(entity.getNotes()), entity.getCreatedDate(), entity.getModifiedDate(),
                entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of RawMaterialWarning entities to response DTOs.
     *
     * @param entities the list of domain entities
     * @return list of response DTOs
     */
    public static List<WarningResponse> toResponseList(List<RawMaterialWarning> entities) {
        return entities.stream().map(WarningMapper::toResponse).toList();
    }

    /**
     * Updates an existing RawMaterialWarning entity with data from an update request.
     *
     * @param entity the entity to update
     * @param request the update request containing optional fields
     */
    public static void updateEntity(RawMaterialWarning entity, UpdateWarningRequest request) {
        if (request.pictogram() != null) {
            entity.setPictogram(request.pictogram());
        }
        if (request.notes() != null) {
            entity.setNotes(request.notes());
        }
    }
}
