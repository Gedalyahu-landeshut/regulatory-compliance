package com.genericsoftware.regplatform.core.mapper.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceFunctionInventoryAssignment;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceFunctionInventoryAssignmentResponse;
import com.genericsoftware.regplatform.core.mapper.referencedata.substance.SubstanceFunctionInventoryMapper;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Mapper for SubstanceFunctionInventoryAssignment entity to/from DTOs.
 *
 * @since 1.0
 */
@Component
public class SubstanceFunctionInventoryAssignmentMapper {

    /**
     * Convert SubstanceFunctionInventoryAssignment entity to response DTO.
     *
     * @param entity the entity
     * @return the response DTO
     */
    public SubstanceFunctionInventoryAssignmentResponse toResponse(SubstanceFunctionInventoryAssignment entity) {
        if (entity == null) {
            return null;
        }

        return SubstanceFunctionInventoryAssignmentResponse.builder().id(entity.getId().toString())
                .substanceId(entity.getSubstance().getId().toString())
                .inventoryId(entity.getSubstanceFunctionInventory().getId().toString())
                .substanceFunctionInventory(
                        SubstanceFunctionInventoryMapper.toResponse(entity.getSubstanceFunctionInventory()))
                .createdDate(entity.getCreatedDate() != null ? entity.getCreatedDate().toLocalDateTime() : null)
                .createdBy(entity.getCreatedBy())
                .modifiedDate(entity.getModifiedDate() != null ? entity.getModifiedDate().toLocalDateTime() : null)
                .modifiedBy(entity.getModifiedBy()).build();
    }

    /**
     * Convert a list of SubstanceFunctionInventoryAssignment entities to response DTOs.
     *
     * @param entities the entities
     * @return list of response DTOs
     */
    public List<SubstanceFunctionInventoryAssignmentResponse> toResponseList(
            List<SubstanceFunctionInventoryAssignment> entities) {
        if (entities == null) {
            return null;
        }

        return entities.stream().map(this::toResponse).toList();
    }
}
