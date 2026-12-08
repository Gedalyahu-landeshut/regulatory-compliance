package com.genericsoftware.regplatform.core.mapper.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceFamilyAssignment;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFamily;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.dto.inventory.substance.CreateSubstanceFamilyAssignmentRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceFamilyAssignmentResponse;
import com.genericsoftware.regplatform.core.mapper.referencedata.substance.SubstanceFamilyMapper;
import java.util.List;

/**
 * Mapper utility for converting between SubstanceFamilyAssignment domain objects and DTOs.
 *
 * <p>
 * Provides static methods for transforming SubstanceFamilyAssignment junction entities to response DTOs and creating
 * new entities from requests.
 *
 * @since 1.0
 */
public final class SubstanceFamilyAssignmentMapper {

    private SubstanceFamilyAssignmentMapper() {
        // Private constructor to prevent instantiation
    }

    /**
     * Converts a SubstanceFamilyAssignment entity to response DTO.
     *
     * @param entity the SubstanceFamilyAssignment entity
     * @return response DTO with complete family assignment data
     */
    public static SubstanceFamilyAssignmentResponse toResponse(SubstanceFamilyAssignment entity) {
        return new SubstanceFamilyAssignmentResponse(entity.getId(), entity.getSubstance().getId(),
                entity.getSubstanceFamily().getId(), SubstanceFamilyMapper.toResponse(entity.getSubstanceFamily()),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of SubstanceFamilyAssignment entities to response DTOs.
     *
     * @param entities the SubstanceFamilyAssignment entities
     * @return list of response DTOs
     */
    public static List<SubstanceFamilyAssignmentResponse> toResponseList(List<SubstanceFamilyAssignment> entities) {
        return entities.stream().map(SubstanceFamilyAssignmentMapper::toResponse).toList();
    }

    /**
     * Converts a CreateSubstanceFamilyAssignmentRequest to SubstanceFamilyAssignment entity.
     *
     * @param request the creation request
     * @param substance the associated substance
     * @param substanceFamily the associated substance family
     * @return SubstanceFamilyAssignment entity (without audit fields, set by JPA)
     */
    public static SubstanceFamilyAssignment toEntity(CreateSubstanceFamilyAssignmentRequest request,
            Substance substance, SubstanceFamily substanceFamily) {
        return SubstanceFamilyAssignment.builder().substance(substance).substanceFamily(substanceFamily).build();
    }
}
