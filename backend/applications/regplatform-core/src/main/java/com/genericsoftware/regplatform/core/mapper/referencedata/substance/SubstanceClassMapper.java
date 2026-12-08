package com.genericsoftware.regplatform.core.mapper.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceClass;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceClassResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceClassRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceClassRequest;
import java.util.List;

/**
 * Static utility mapper for SubstanceClass entity.
 *
 * <p>
 * Converts between SubstanceClass entities and DTOs using static methods.
 *
 * @since 1.0
 */
public final class SubstanceClassMapper {

    private SubstanceClassMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateSubstanceClassRequest to a SubstanceClass entity.
     *
     * @param request the create request
     * @return a new SubstanceClass entity
     */
    public static SubstanceClass toEntity(CreateSubstanceClassRequest request) {
        return SubstanceClass.builder().name(request.name()).build();
    }

    /**
     * Converts a SubstanceClass entity to a SubstanceClassResponse.
     *
     * @param entity the entity
     * @return the response DTO
     */
    public static SubstanceClassResponse toResponse(SubstanceClass entity) {
        return new SubstanceClassResponse(entity.getId(), entity.getName(), entity.getActive(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of SubstanceClass entities to a list of responses.
     *
     * @param entities the entities
     * @return list of response DTOs
     */
    public static List<SubstanceClassResponse> toResponseList(List<SubstanceClass> entities) {
        return entities.stream().map(SubstanceClassMapper::toResponse).toList();
    }

    /**
     * Updates a SubstanceClass entity with values from an UpdateSubstanceClassRequest.
     *
     * @param request the update request
     * @param entity the entity to update
     */
    public static void updateEntity(UpdateSubstanceClassRequest request, SubstanceClass entity) {
        if (request.name() != null) {
            entity.setName(request.name());
        }
        request.active().ifPresent(entity::setActive);
    }
}
