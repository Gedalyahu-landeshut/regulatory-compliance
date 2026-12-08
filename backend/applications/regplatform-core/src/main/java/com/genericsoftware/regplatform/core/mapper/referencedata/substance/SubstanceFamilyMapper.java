package com.genericsoftware.regplatform.core.mapper.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFamily;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceFamilyRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceFamilyResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceFamilyRequest;
import java.util.List;

/**
 * Static utility mapper for SubstanceFamily entity.
 *
 * <p>
 * Converts between SubstanceFamily entities and DTOs using static methods.
 *
 * @since 1.0
 */
public final class SubstanceFamilyMapper {

    private SubstanceFamilyMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateSubstanceFamilyRequest to a SubstanceFamily entity.
     *
     * @param request the create request
     * @return a new SubstanceFamily entity
     */
    public static SubstanceFamily toEntity(CreateSubstanceFamilyRequest request) {
        return SubstanceFamily.builder().name(request.name()).build();
    }

    /**
     * Converts a SubstanceFamily entity to a SubstanceFamilyResponse.
     *
     * @param entity the entity
     * @return the response DTO
     */
    public static SubstanceFamilyResponse toResponse(SubstanceFamily entity) {
        return new SubstanceFamilyResponse(entity.getId(), entity.getName(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of SubstanceFamily entities to a list of responses.
     *
     * @param entities the entities
     * @return list of response DTOs
     */
    public static List<SubstanceFamilyResponse> toResponseList(List<SubstanceFamily> entities) {
        return entities.stream().map(SubstanceFamilyMapper::toResponse).toList();
    }

    /**
     * Updates a SubstanceFamily entity with values from an UpdateSubstanceFamilyRequest.
     *
     * @param request the update request
     * @param entity the entity to update
     */
    public static void updateEntity(UpdateSubstanceFamilyRequest request, SubstanceFamily entity) {
        if (request.name() != null) {
            entity.setName(request.name());
        }
        request.active().ifPresent(entity::setActive);
    }
}
