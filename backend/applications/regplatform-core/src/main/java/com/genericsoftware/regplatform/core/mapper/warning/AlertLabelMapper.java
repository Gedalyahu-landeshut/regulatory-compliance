package com.genericsoftware.regplatform.core.mapper.warning;

import com.genericsoftware.regplatform.core.domain.warning.AlertLabel;
import com.genericsoftware.regplatform.core.dto.warning.AlertLabelResponse;
import com.genericsoftware.regplatform.core.dto.warning.CreateAlertLabelRequest;
import com.genericsoftware.regplatform.core.dto.warning.UpdateAlertLabelRequest;

import java.util.List;

/**
 * Static utility mapper for AlertLabel entity and DTOs.
 *
 * <p>
 * Provides conversion methods between entity and data transfer objects with a focus on immutability and functional
 * programming patterns.
 *
 * @since 1.0
 */
public final class AlertLabelMapper {

    private AlertLabelMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a CreateAlertLabelRequest to an AlertLabel entity.
     *
     * @param request the creation request
     * @return the domain entity
     */
    public static AlertLabel toEntity(CreateAlertLabelRequest request) {
        return AlertLabel.builder().name(request.name()).build();
    }

    /**
     * Converts an AlertLabel entity to a response DTO.
     *
     * @param entity the domain entity
     * @return the response DTO
     */
    public static AlertLabelResponse toResponse(AlertLabel entity) {
        return new AlertLabelResponse(entity.getId(), entity.getName(), entity.getDescription(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of AlertLabel entities to response DTOs.
     *
     * @param entities the list of domain entities
     * @return list of response DTOs
     */
    public static List<AlertLabelResponse> toResponseList(List<AlertLabel> entities) {
        return entities.stream().map(AlertLabelMapper::toResponse).toList();
    }

    /**
     * Updates an existing AlertLabel entity with data from an update request.
     *
     * @param entity the entity to update
     * @param request the update request containing optional fields
     */
    public static void updateEntity(AlertLabel entity, UpdateAlertLabelRequest request) {
        if (request.name() != null) {
            entity.setName(request.name());
        }
        request.active().ifPresent(entity::setActive);
    }
}
