package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialDocument;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialDocumentResponse;
import com.genericsoftware.regplatform.core.mapper.document.DocumentCoreMapper;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.DocumentTypeMapper;
import com.genericsoftware.regplatform.core.mapper.referencedata.shared.LanguageMapper;

import java.util.List;

/**
 * Mapper for RawMaterialDocument entities and DTOs.
 *
 * <p>
 * Provides static utility methods to convert between RawMaterialDocument domain entities and their corresponding DTOs.
 * </p>
 *
 * @since 1.0
 */
public final class RawMaterialDocumentMapper {

    private RawMaterialDocumentMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a RawMaterialDocument entity to a RawMaterialDocumentResponse.
     *
     * @param entity the entity to convert
     * @return the response DTO
     */
    public static RawMaterialDocumentResponse toResponse(RawMaterialDocument entity) {
        if (entity == null) {
            return null;
        }

        return new RawMaterialDocumentResponse(entity.getId(), entity.getRawMaterialId(),
                DocumentCoreMapper.toResponse(entity.getDocumentCore()),
                DocumentTypeMapper.toResponse(entity.getDocumentType()),
                LanguageMapper.toResponse(entity.getLanguage()), entity.getDocumentDate(),
                entity.getDocumentExpirationDate(), entity.getDocumentRequestDate(), entity.getComment(),
                entity.getStatus(), entity.getCreatedDate(), entity.getCreatedBy(), entity.getModifiedDate(),
                entity.getModifiedBy());
    }

    /**
     * Converts a list of RawMaterialDocument entities to a list of RawMaterialDocumentResponse DTOs.
     *
     * @param entities the entities to convert
     * @return the response DTOs
     */
    public static List<RawMaterialDocumentResponse> toResponseList(List<RawMaterialDocument> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream().map(RawMaterialDocumentMapper::toResponse).toList();
    }
}
