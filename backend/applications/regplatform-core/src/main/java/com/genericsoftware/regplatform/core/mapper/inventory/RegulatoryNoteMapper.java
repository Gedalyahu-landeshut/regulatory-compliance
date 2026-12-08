package com.genericsoftware.regplatform.core.mapper.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.RegulatoryNote;
import com.genericsoftware.regplatform.core.dto.inventory.RegulatoryNoteResponse;
import java.util.List;

/**
 * Mapper utility for converting between RegulatoryNote domain objects and DTOs.
 *
 * <p>
 * Provides static methods for transforming RegulatoryNote entities to response DTOs.
 *
 * @since 1.0
 */
public final class RegulatoryNoteMapper {

    private RegulatoryNoteMapper() {
        // Private constructor to prevent instantiation
    }

    /**
     * Converts a RegulatoryNote entity to response DTO.
     *
     * @param entity the RegulatoryNote entity
     * @return response DTO with complete note data
     */
    public static RegulatoryNoteResponse toResponse(RegulatoryNote entity) {
        if (entity == null) {
            return null;
        }

        return RegulatoryNoteResponse.builder().id(entity.getId().toString())
                .substanceId(entity.getSubstance().getId().toString()).content(entity.getContent())
                .createdDate(entity.getCreatedDate() != null ? entity.getCreatedDate().toLocalDateTime() : null)
                .createdBy(entity.getCreatedBy())
                .modifiedDate(entity.getModifiedDate() != null ? entity.getModifiedDate().toLocalDateTime() : null)
                .modifiedBy(entity.getModifiedBy()).build();
    }

    /**
     * Converts a list of RegulatoryNote entities to response DTOs.
     *
     * @param entities the RegulatoryNote entities
     * @return list of response DTOs
     */
    public static List<RegulatoryNoteResponse> toResponseList(List<RegulatoryNote> entities) {
        if (entities == null) {
            return null;
        }

        return entities.stream().map(RegulatoryNoteMapper::toResponse).toList();
    }
}
