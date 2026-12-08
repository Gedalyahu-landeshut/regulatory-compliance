package com.genericsoftware.regplatform.core.mapper.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceAllergenGroupAssignment;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceAllergenGroup;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceAllergenGroupAssignmentResponse;
import com.genericsoftware.regplatform.core.mapper.referencedata.substance.SubstanceAllergenGroupMapper;

/**
 * Mapper utility for converting between SubstanceAllergenGroupAssignment domain objects and DTOs.
 *
 * <p>
 * Provides static methods for transforming SubstanceAllergenGroupAssignment junction entities to response DTOs and
 * creating new entities from path parameters.
 *
 * @since 1.0
 */
public final class SubstanceAllergenGroupAssignmentMapper {

    private SubstanceAllergenGroupAssignmentMapper() {
        // Private constructor to prevent instantiation
    }

    /**
     * Converts a SubstanceAllergenGroupAssignment entity to response DTO.
     *
     * @param entity the SubstanceAllergenGroupAssignment entity
     * @return response DTO with complete allergen group assignment data
     */
    public static SubstanceAllergenGroupAssignmentResponse toResponse(SubstanceAllergenGroupAssignment entity) {
        return new SubstanceAllergenGroupAssignmentResponse(entity.getSubstance().getId(),
                entity.getAllergenGroup().getId(), SubstanceAllergenGroupMapper.toResponse(entity.getAllergenGroup()),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts path parameters to SubstanceAllergenGroupAssignment entity.
     *
     * @param substance the associated substance
     * @param allergenGroup the associated allergen group
     * @return SubstanceAllergenGroupAssignment entity (without audit fields, set by JPA)
     */
    public static SubstanceAllergenGroupAssignment toEntity(Substance substance, SubstanceAllergenGroup allergenGroup) {
        // ID will be automatically set by @MapsId from substance relationship
        return SubstanceAllergenGroupAssignment.builder().substance(substance).allergenGroup(allergenGroup).build();
    }
}
