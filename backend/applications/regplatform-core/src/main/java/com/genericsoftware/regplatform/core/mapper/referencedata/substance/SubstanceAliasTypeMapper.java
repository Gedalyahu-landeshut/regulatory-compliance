package com.genericsoftware.regplatform.core.mapper.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceAliasType;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceAliasTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceAliasTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceAliasTypeRequest;
import java.util.List;

/**
 * Static utility mapper for SubstanceAliasType entity.
 *
 * <p>
 * Converts between SubstanceAliasType entities and DTOs using static methods.
 *
 * @since 1.0
 */
public final class SubstanceAliasTypeMapper {

    private SubstanceAliasTypeMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateSubstanceAliasTypeRequest to a SubstanceAliasType entity.
     *
     * @param request the create request
     * @return a new SubstanceAliasType entity
     */
    public static SubstanceAliasType toEntity(CreateSubstanceAliasTypeRequest request) {
        return SubstanceAliasType.builder().name(request.name()).build();
    }

    /**
     * Converts a SubstanceAliasType entity to a SubstanceAliasTypeResponse.
     *
     * @param entity the entity
     * @return the response DTO
     */
    public static SubstanceAliasTypeResponse toResponse(SubstanceAliasType entity) {
        return new SubstanceAliasTypeResponse(entity.getId(), entity.getName(), null, entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of SubstanceAliasType entities to a list of responses.
     *
     * @param entities the entities
     * @return list of response DTOs
     */
    public static List<SubstanceAliasTypeResponse> toResponseList(List<SubstanceAliasType> entities) {
        return entities.stream().map(SubstanceAliasTypeMapper::toResponse).toList();
    }

    /**
     * Updates a SubstanceAliasType entity with values from an UpdateSubstanceAliasTypeRequest.
     *
     * @param request the update request
     * @param entity the entity to update
     */
    public static void updateEntity(UpdateSubstanceAliasTypeRequest request, SubstanceAliasType entity) {
        request.name().ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
    }
}
