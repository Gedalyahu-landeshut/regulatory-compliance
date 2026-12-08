package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.PackagingType;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreatePackagingTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.PackagingTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdatePackagingTypeRequest;
import java.util.List;

/**
 * Static utility mapper for {@link PackagingType} reference data.
 *
 * @since 1.0
 */
public final class PackagingTypeMapper {

    private PackagingTypeMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a {@link CreatePackagingTypeRequest} to a new entity.
     *
     * @param request the create request
     * @return a new unsaved entity
     */
    public static PackagingType toEntity(CreatePackagingTypeRequest request) {
        return PackagingType.builder().code(request.code()).label(request.label()).build();
    }

    /**
     * Applies fields from an {@link UpdatePackagingTypeRequest} onto an existing entity.
     *
     * @param request the update request
     * @param entity the entity to modify in-place
     */
    public static void updateEntity(UpdatePackagingTypeRequest request, PackagingType entity) {
        request.code().ifPresent(entity::setCode);
        request.label().ifPresent(entity::setLabel);
        request.active().ifPresent(entity::setActive);
    }

    /**
     * Converts an entity to a response DTO.
     *
     * @param entity the entity
     * @return the response DTO, or null if entity is null
     */
    public static PackagingTypeResponse toResponse(PackagingType entity) {
        if (entity == null) {
            return null;
        }
        return new PackagingTypeResponse(entity.getId(), entity.getCode(), entity.getLabel(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of entities to a list of response DTOs.
     *
     * @param entities the entities
     * @return list of response DTOs
     */
    public static List<PackagingTypeResponse> toResponseList(List<PackagingType> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream().map(PackagingTypeMapper::toResponse).toList();
    }
}
