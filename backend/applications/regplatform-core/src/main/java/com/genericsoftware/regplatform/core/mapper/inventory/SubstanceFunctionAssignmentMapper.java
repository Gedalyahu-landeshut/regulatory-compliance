package com.genericsoftware.regplatform.core.mapper.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceFunctionAssignment;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceFunctionResponse;
import com.genericsoftware.regplatform.core.mapper.referencedata.substance.SubstanceFunctionReferenceMapper;
import org.springframework.stereotype.Component;

/**
 * Mapper for SubstanceFunctionAssignment (one-to-one) entity to/from DTOs.
 *
 * @since 1.0
 */
@Component
public class SubstanceFunctionAssignmentMapper {

    /**
     * Convert SubstanceFunctionAssignment entity to response DTO.
     *
     * @param entity the entity
     * @return the response DTO
     */
    public SubstanceFunctionResponse toResponse(SubstanceFunctionAssignment entity) {
        if (entity == null) {
            return null;
        }

        return SubstanceFunctionResponse.builder().substanceId(entity.getSubstance().getId().toString())
                .functionId(entity.getSubstanceFunction().getId().toString())
                .substanceFunction(SubstanceFunctionReferenceMapper.toResponse(entity.getSubstanceFunction()))
                .createdDate(entity.getCreatedDate() != null ? entity.getCreatedDate().toLocalDateTime() : null)
                .createdBy(entity.getCreatedBy())
                .modifiedDate(entity.getModifiedDate() != null ? entity.getModifiedDate().toLocalDateTime() : null)
                .modifiedBy(entity.getModifiedBy()).build();
    }
}
