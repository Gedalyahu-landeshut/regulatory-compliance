package com.genericsoftware.regplatform.core.mapper.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFunction;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceFunctionRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceFunctionReferenceResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceFunctionRequest;
import java.util.List;

/**
 * Static utility mapper for SubstanceFunction entity.
 *
 * <p>
 * Converts between SubstanceFunction entities and DTOs using static methods.
 *
 * @since 1.0
 */
public final class SubstanceFunctionReferenceMapper {

    private SubstanceFunctionReferenceMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateSubstanceFunctionRequest to a SubstanceFunction entity.
     *
     * @param request the create request
     * @return a new SubstanceFunction entity
     */
    public static SubstanceFunction toEntity(CreateSubstanceFunctionRequest request) {
        return SubstanceFunction.builder().name(request.name()).type(request.type()).build();
    }

    /**
     * Converts a SubstanceFunction entity to a SubstanceFunctionReferenceResponse.
     *
     * @param entity the entity
     * @return the response DTO
     */
    public static SubstanceFunctionReferenceResponse toResponse(SubstanceFunction entity) {
        return new SubstanceFunctionReferenceResponse(entity.getId(), entity.getName(), entity.getType(),
                entity.getActive(), entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(),
                entity.getModifiedBy());
    }

    /**
     * Converts a list of SubstanceFunction entities to a list of responses.
     *
     * @param entities the entities
     * @return list of response DTOs
     */
    public static List<SubstanceFunctionReferenceResponse> toResponseList(List<SubstanceFunction> entities) {
        return entities.stream().map(SubstanceFunctionReferenceMapper::toResponse).toList();
    }

    /**
     * Updates a SubstanceFunction entity with values from an UpdateSubstanceFunctionRequest.
     *
     * @param request the update request
     * @param entity the entity to update
     */
    public static void updateEntity(UpdateSubstanceFunctionRequest request, SubstanceFunction entity) {
        if (request.name() != null) {
            entity.setName(request.name());
        }
        if (request.type() != null) {
            entity.setType(request.type());
        }
        request.active().ifPresent(entity::setActive);
    }
}
