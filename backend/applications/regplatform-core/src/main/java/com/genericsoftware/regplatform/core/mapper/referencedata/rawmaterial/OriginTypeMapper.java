package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.OriginType;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.OriginTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateOriginTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateOriginTypeRequest;

import java.util.List;

/**
 * Static utility mapper for OriginType entity and DTOs.
 *
 * <p>
 * Provides conversion methods between entity and data transfer objects with a focus on immutability and functional
 * programming patterns.
 *
 * @since 4.2.0
 */
public final class OriginTypeMapper {

    private OriginTypeMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a CreateOriginTypeRequest to an OriginType entity.
     *
     * @param request the creation request
     * @return the domain entity
     */
    public static OriginType toEntity(CreateOriginTypeRequest request) {
        return OriginType.builder().name(request.name()).build();
    }

    /**
     * Converts an OriginType entity to a response DTO.
     *
     * @param entity the domain entity
     * @return the response DTO
     */
    public static OriginTypeResponse toResponse(OriginType entity) {
        return new OriginTypeResponse(entity.getId(), entity.getName(), entity.getActive(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of OriginType entities to response DTOs.
     *
     * @param entities the list of domain entities
     * @return list of response DTOs
     */
    public static List<OriginTypeResponse> toResponseList(List<OriginType> entities) {
        return entities.stream().map(OriginTypeMapper::toResponse).toList();
    }

    /**
     * Updates an existing OriginType entity with data from an update request.
     *
     * @param entity the entity to update
     * @param request the update request containing optional fields
     */
    public static void updateEntity(OriginType entity, UpdateOriginTypeRequest request) {
        request.name().ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
    }
}
