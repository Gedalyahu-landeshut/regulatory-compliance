package com.genericsoftware.regplatform.core.mapper.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceDocument;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceDocumentResponse;

import java.util.List;

/**
 * Mapper for SubstanceDocument entities and DTOs.
 *
 * <p>
 * Provides static utility methods to convert between SubstanceDocument domain entities and their corresponding DTOs.
 * </p>
 *
 * @since 1.0
 */
public final class SubstanceDocumentMapper {

    private SubstanceDocumentMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a SubstanceDocument entity to a SubstanceDocumentResponse.
     *
     * @param entity the entity to convert
     * @return the response DTO
     */
    public static SubstanceDocumentResponse toResponse(SubstanceDocument entity) {
        if (entity == null) {
            return null;
        }

        var documentCore = entity.getDocumentCore();
        return new SubstanceDocumentResponse(entity.getId(), entity.getSubstanceId(), documentCore.getName(),
                entity.getComment(), documentCore.getFileName(), documentCore.getFileSize(), documentCore.getMimeType(),
                documentCore.getCreatedBy(), documentCore.getCreatedDate(), documentCore.getModifiedBy(),
                documentCore.getModifiedDate());
    }

    /**
     * Converts a list of SubstanceDocument entities to a list of SubstanceDocumentResponse DTOs.
     *
     * @param entities the entities to convert
     * @return the response DTOs
     */
    public static List<SubstanceDocumentResponse> toResponseList(List<SubstanceDocument> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream().map(SubstanceDocumentMapper::toResponse).toList();
    }
}
