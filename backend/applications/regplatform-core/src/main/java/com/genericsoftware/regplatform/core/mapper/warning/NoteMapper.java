package com.genericsoftware.regplatform.core.mapper.warning;

import com.genericsoftware.regplatform.core.domain.warning.RawMaterialNote;
import com.genericsoftware.regplatform.core.dto.warning.NoteResponse;
import com.genericsoftware.regplatform.core.dto.warning.UpdateNoteRequest;

/**
 * Static utility mapper for RawMaterialNote entity and DTOs.
 *
 * <p>
 * Provides conversion methods between entity and data transfer objects with a focus on immutability and functional
 * programming patterns.
 *
 * @since 1.0
 */
public final class NoteMapper {

    private NoteMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a RawMaterialNote entity to a response DTO.
     *
     * @param entity the domain entity
     * @return the response DTO
     */
    public static NoteResponse toResponse(RawMaterialNote entity) {
        return new NoteResponse(entity.getId(), entity.getRawMaterial().getId(), entity.getNoteText(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Updates an existing RawMaterialNote entity with data from an update request.
     *
     * @param entity the entity to update
     * @param request the update request containing optional fields
     */
    public static void updateEntity(RawMaterialNote entity, UpdateNoteRequest request) {
        request.noteText().ifPresent(entity::setNoteText);
    }
}
