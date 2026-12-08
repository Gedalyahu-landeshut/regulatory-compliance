package com.genericsoftware.regplatform.core.mapper.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFunctionInventory;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceFunctionInventoryRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceFunctionInventoryResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceFunctionInventoryRequest;
import java.util.List;

/**
 * Static utility mapper for SubstanceFunctionInventory entity.
 *
 * <p>
 * Converts between SubstanceFunctionInventory entities and DTOs using static methods.
 *
 * @since 1.0
 */
public final class SubstanceFunctionInventoryMapper {

    private SubstanceFunctionInventoryMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateSubstanceFunctionInventoryRequest to a SubstanceFunctionInventory entity.
     *
     * @param request the create request
     * @return a new SubstanceFunctionInventory entity
     */
    public static SubstanceFunctionInventory toEntity(CreateSubstanceFunctionInventoryRequest request) {
        return SubstanceFunctionInventory.builder().name(request.name()).build();
    }

    /**
     * Converts a SubstanceFunctionInventory entity to a SubstanceFunctionInventoryResponse.
     *
     * @param entity the entity
     * @return the response DTO
     */
    public static SubstanceFunctionInventoryResponse toResponse(SubstanceFunctionInventory entity) {
        return new SubstanceFunctionInventoryResponse(entity.getId(), entity.getName(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of SubstanceFunctionInventory entities to a list of responses.
     *
     * @param entities the entities
     * @return list of response DTOs
     */
    public static List<SubstanceFunctionInventoryResponse> toResponseList(List<SubstanceFunctionInventory> entities) {
        return entities.stream().map(SubstanceFunctionInventoryMapper::toResponse).toList();
    }

    /**
     * Updates a SubstanceFunctionInventory entity with values from an UpdateSubstanceFunctionInventoryRequest.
     *
     * @param request the update request
     * @param entity the entity to update
     */
    public static void updateEntity(UpdateSubstanceFunctionInventoryRequest request,
            SubstanceFunctionInventory entity) {
        if (request.name() != null) {
            entity.setName(request.name());
        }
        request.active().ifPresent(entity::setActive);
    }
}
