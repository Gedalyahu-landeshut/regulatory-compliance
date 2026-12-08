package com.genericsoftware.regplatform.core.mapper.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceClassAssignment;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceClass;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceClassAssignmentResponse;
import com.genericsoftware.regplatform.core.mapper.referencedata.substance.SubstanceClassMapper;

/**
 * Mapper utility for converting between SubstanceClassAssignment domain objects and DTOs.
 *
 * <p>
 * Provides static methods for transforming SubstanceClassAssignment junction entities to response DTOs and creating new
 * entities from path parameters.
 *
 * @since 1.0
 */
public final class SubstanceClassAssignmentMapper {

    private SubstanceClassAssignmentMapper() {
        // Private constructor to prevent instantiation
    }

    /**
     * Converts a SubstanceClassAssignment entity to response DTO.
     *
     * @param entity the SubstanceClassAssignment entity
     * @return response DTO with complete class assignment data
     */
    public static SubstanceClassAssignmentResponse toResponse(SubstanceClassAssignment entity) {
        return new SubstanceClassAssignmentResponse(entity.getSubstance().getId(), entity.getSubstanceClass().getId(),
                SubstanceClassMapper.toResponse(entity.getSubstanceClass()), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts path parameters to SubstanceClassAssignment entity.
     *
     * @param substance the associated substance
     * @param substanceClass the associated class
     * @return SubstanceClassAssignment entity (without audit fields, set by JPA)
     */
    public static SubstanceClassAssignment toEntity(Substance substance, SubstanceClass substanceClass) {
        // ID will be automatically set by @MapsId from substance relationship
        return SubstanceClassAssignment.builder().substance(substance).substanceClass(substanceClass).build();
    }
}
