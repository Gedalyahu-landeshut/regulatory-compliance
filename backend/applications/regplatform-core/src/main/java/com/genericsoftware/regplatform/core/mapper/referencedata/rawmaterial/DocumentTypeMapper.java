package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.DocumentType;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateDocumentTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.DocumentTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateDocumentTypeRequest;

import java.util.List;

/**
 * Mapper for DocumentType entities and DTOs.
 *
 * <p>
 * Provides static utility methods to convert between DocumentType domain entities and their corresponding DTOs.
 * </p>
 *
 * @since 1.0
 */
public final class DocumentTypeMapper {

    private DocumentTypeMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a CreateDocumentTypeRequest to a DocumentType entity.
     *
     * @param request the creation request
     * @return the new DocumentType entity (not persisted)
     */
    public static DocumentType toEntity(CreateDocumentTypeRequest request) {
        return DocumentType.builder().name(request.name()).code(request.code()).description(request.description())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .active(request.active() != null ? request.active() : true).build();
    }

    /**
     * Converts a DocumentType entity to a DocumentTypeResponse.
     *
     * @param entity the entity to convert
     * @return the response DTO
     */
    public static DocumentTypeResponse toResponse(DocumentType entity) {
        if (entity == null) {
            return null;
        }

        return new DocumentTypeResponse(entity.getId(), entity.getName(), entity.getCode(), entity.getDescription(),
                entity.getDisplayOrder(), entity.getActive());
    }

    /**
     * Converts a list of DocumentType entities to a list of DocumentTypeResponse DTOs.
     *
     * @param entities the entities to convert
     * @return the response DTOs
     */
    public static List<DocumentTypeResponse> toResponseList(List<DocumentType> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream().map(DocumentTypeMapper::toResponse).toList();
    }

    /**
     * Updates a DocumentType entity with values from an UpdateDocumentTypeRequest.
     *
     * <p>
     * Only fields present in the request are updated.
     * </p>
     *
     * @param entity the entity to update
     * @param request the update request
     * @return the updated entity (still requires persistence)
     */
    public static DocumentType updateEntity(DocumentType entity, UpdateDocumentTypeRequest request) {
        request.name().ifPresent(entity::setName);
        request.code().ifPresent(entity::setCode);
        request.description().ifPresent(entity::setDescription);
        request.displayOrder().ifPresent(entity::setDisplayOrder);
        request.active().ifPresent(entity::setActive);
        return entity;
    }
}
