package com.genericsoftware.regplatform.core.mapper;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceApplicationAndUseResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceApplicationAndUseRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceApplicationAndUseRequest;

import java.util.List;

/**
 * Mapper utility for converting between SubstanceApplicationAndUse domain objects and DTOs.
 *
 * <p>
 * Provides static methods for transforming SubstanceApplicationAndUse entities to response DTOs. Used for reference
 * data endpoints and within restriction responses.
 *
 * @since 1.0
 */
// TODO AOI study the use of mapStruct
public final class ApplicationMapper {

    private ApplicationMapper() {
        // Private constructor to prevent instantiation
    }

    /**
     * Converts an SubstanceApplicationAndUse entity to response DTO.
     *
     * @param entity the SubstanceApplicationAndUse entity
     * @return response DTO with complete application data
     */
    public static SubstanceApplicationAndUseResponse toResponse(SubstanceApplicationAndUse entity) {
        return new SubstanceApplicationAndUseResponse(entity.getId(), entity.getName(), entity.getCategory(),
                entity.getDescription(), entity.getActive(), entity.getCreatedDate(), entity.getModifiedDate(),
                entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of SubstanceApplicationAndUse entities to response DTOs.
     *
     * @param entities the SubstanceApplicationAndUse entities
     * @return list of response DTOs
     */
    public static List<SubstanceApplicationAndUseResponse> toResponseList(List<SubstanceApplicationAndUse> entities) {
        return entities.stream().map(ApplicationMapper::toResponse).toList();
    }

    /**
     * Converts a CreateSubstanceApplicationAndUseRequest to SubstanceApplicationAndUse entity.
     *
     * @param request the creation request
     * @return SubstanceApplicationAndUse entity (without ID and audit fields, set by JPA)
     */
    public static SubstanceApplicationAndUse toEntity(CreateSubstanceApplicationAndUseRequest request) {
        return SubstanceApplicationAndUse.builder().name(request.name()).category(request.category())
                .description(request.description()).build();
    }

    /**
     * Updates an existing SubstanceApplicationAndUse entity from UpdateSubstanceApplicationAndUseRequest.
     *
     * <p>
     * Only updates fields present in the Optional request fields.
     *
     * @param entity the existing SubstanceApplicationAndUse entity
     * @param request the update request with optional fields
     * @return the updated entity (same instance)
     */
    public static SubstanceApplicationAndUse updateEntity(SubstanceApplicationAndUse entity,
            UpdateSubstanceApplicationAndUseRequest request) {
        request.name().ifPresent(entity::setName);
        request.category().ifPresent(entity::setCategory);
        request.description().ifPresent(entity::setDescription);
        request.active().ifPresent(entity::setActive);
        return entity;
    }
}
