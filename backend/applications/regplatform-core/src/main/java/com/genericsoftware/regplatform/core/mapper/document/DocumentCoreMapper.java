package com.genericsoftware.regplatform.core.mapper.document;

import com.genericsoftware.regplatform.core.domain.document.DocumentCore;
import com.genericsoftware.regplatform.core.dto.rawmaterial.DocumentCoreResponse;

/**
 * Mapper for DocumentCore entities and DTOs.
 *
 * <p>
 * Provides static utility methods to convert between DocumentCore domain entities and their corresponding DTOs.
 * </p>
 *
 * @since 1.0
 */
public final class DocumentCoreMapper {

    private DocumentCoreMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a DocumentCore entity to a DocumentCoreResponse.
     *
     * @param entity the entity to convert
     * @return the response DTO
     */
    public static DocumentCoreResponse toResponse(DocumentCore entity) {
        if (entity == null) {
            return null;
        }

        return new DocumentCoreResponse(entity.getId(), entity.getName(), entity.getComment(), entity.getFileName(),
                entity.getFileSize(), entity.getMimeType(), entity.getFileExtension(), entity.getChecksum(),
                entity.getStorageType(), entity.getStorageKey(), entity.getVersion(), entity.getIsLatest());
    }
}
