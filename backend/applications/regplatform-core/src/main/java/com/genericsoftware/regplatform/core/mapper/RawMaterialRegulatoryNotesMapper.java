package com.genericsoftware.regplatform.core.mapper;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialRegulatoryNotes;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialRegulatoryNotesResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialRegulatoryNotesRequest;

import java.util.List;

/**
 * Static mapper utility for RawMaterialRegulatoryNotes conversions.
 *
 * <p>
 * Converts between entities and DTOs (request/response objects).
 *
 * @since 5.1
 */
public final class RawMaterialRegulatoryNotesMapper {

    private RawMaterialRegulatoryNotesMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a RawMaterialRegulatoryNotes entity to a response DTO.
     *
     * @param entity the entity to convert
     * @return the response DTO
     */
    public static RawMaterialRegulatoryNotesResponse toResponse(RawMaterialRegulatoryNotes entity) {
        return new RawMaterialRegulatoryNotesResponse(entity.getId(), entity.getRawmaterial().getId(),
                entity.getNotes(), entity.getCreatedDate(), entity.getCreatedBy(), entity.getModifiedDate(),
                entity.getModifiedBy());
    }

    /**
     * Converts a list of entities to response DTOs.
     *
     * @param entities the entities to convert
     * @return list of response DTOs
     */
    public static List<RawMaterialRegulatoryNotesResponse> toResponseList(List<RawMaterialRegulatoryNotes> entities) {
        return entities.stream().map(RawMaterialRegulatoryNotesMapper::toResponse).toList();
    }

    /**
     * Updates an entity with values from an update request.
     *
     * @param request the update request DTO
     * @param entity the entity to update
     */
    public static void updateEntity(UpdateRawMaterialRegulatoryNotesRequest request,
            RawMaterialRegulatoryNotes entity) {
        entity.setNotes(request.notes());
    }
}
