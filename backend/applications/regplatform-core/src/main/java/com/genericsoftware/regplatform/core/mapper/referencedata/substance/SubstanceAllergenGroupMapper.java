package com.genericsoftware.regplatform.core.mapper.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceAllergenGroup;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceAllergenGroupResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceAllergenGroupRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceAllergenGroupRequest;
import java.util.List;

/**
 * Static utility mapper for SubstanceAllergenGroup entity.
 *
 * <p>
 * Converts between SubstanceAllergenGroup entities and DTOs using static methods.
 *
 * @since 1.0
 */
public final class SubstanceAllergenGroupMapper {

    private SubstanceAllergenGroupMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateSubstanceAllergenGroupRequest to an SubstanceAllergenGroup entity.
     *
     * @param request the create request
     * @return a new SubstanceAllergenGroup entity
     */
    public static SubstanceAllergenGroup toEntity(CreateSubstanceAllergenGroupRequest request) {
        return SubstanceAllergenGroup.builder().name(request.name()).build();
    }

    /**
     * Converts an SubstanceAllergenGroup entity to an SubstanceAllergenGroupResponse.
     *
     * @param entity the entity
     * @return the response DTO
     */
    public static SubstanceAllergenGroupResponse toResponse(SubstanceAllergenGroup entity) {
        return new SubstanceAllergenGroupResponse(entity.getId(), entity.getName(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of SubstanceAllergenGroup entities to a list of responses.
     *
     * @param entities the entities
     * @return list of response DTOs
     */
    public static List<SubstanceAllergenGroupResponse> toResponseList(List<SubstanceAllergenGroup> entities) {
        return entities.stream().map(SubstanceAllergenGroupMapper::toResponse).toList();
    }

    /**
     * Updates an SubstanceAllergenGroup entity with values from an UpdateSubstanceAllergenGroupRequest.
     *
     * @param request the update request
     * @param entity the entity to update
     */
    public static void updateEntity(UpdateSubstanceAllergenGroupRequest request, SubstanceAllergenGroup entity) {
        if (request.name() != null) {
            entity.setName(request.name());
        }
        request.active().ifPresent(entity::setActive);
    }
}
