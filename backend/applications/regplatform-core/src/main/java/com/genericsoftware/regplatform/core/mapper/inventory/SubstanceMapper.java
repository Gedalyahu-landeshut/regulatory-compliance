package com.genericsoftware.regplatform.core.mapper.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.dto.inventory.substance.CreateSubstanceRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceAllergenGroupAssignmentResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceClassAssignmentResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceFamilyAssignmentResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceFunctionInventoryAssignmentResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceFunctionResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.UpdateSubstanceRequest;
import java.util.List;

public final class SubstanceMapper {

    private SubstanceMapper() {
    }

    public static Substance toEntity(CreateSubstanceRequest request, Inci euInci, Inci usInci) {
        return Substance.builder().euName(euInci).usName(usInci).allergens26(request.allergens26())
                .regulatoryNotes(request.regulatoryNotes()).build();
        // Note: Identifiers are now processed separately in SubstanceService to handle CAS/EINECS collections
    }

    /**
     * Converts a Substance entity to SubstanceResponse without related classes.
     *
     * @param entity the Substance entity to convert
     * @return SubstanceResponse with null values for class, function, and empty lists
     * @deprecated Use
     * {@link #toResponse(Substance, SubstanceClassAssignmentResponse, List, SubstanceAllergenGroupAssignmentResponse, SubstanceFunctionResponse, List)}
     * instead to include related class data
     */
    @Deprecated(forRemoval = true)
    public static SubstanceResponse toResponse(Substance entity) {
        return toResponse(entity, null, List.of(), null, null, List.of());
    }

    /**
     * Converts a Substance entity to SubstanceResponse with related class data (legacy signature).
     *
     * <p>
     * This method includes class, family, and allergen group assignments that must be fetched separately from their
     * respective repositories by the service layer.
     *
     * @param entity the Substance entity to convert
     * @param substanceClass the substance's class (optional, one-to-one relationship)
     * @param family the substance's family assignment (optional, one-to-one relationship)
     * @param allergenGroups the substance's allergen group assignments (one-to-one relationship)
     * @return SubstanceResponse with class data included (without function data)
     * @deprecated Use
     * {@link #toResponse(Substance, SubstanceClassAssignmentResponse, List, SubstanceAllergenGroupAssignmentResponse, SubstanceFunctionResponse, List)}
     * instead
     */
    @Deprecated(forRemoval = true)
    public static SubstanceResponse toResponse(Substance entity, SubstanceClassAssignmentResponse substanceClass,
            SubstanceFamilyAssignmentResponse family, List<SubstanceAllergenGroupAssignmentResponse> allergenGroups) {
        // Convert single family to list and single allergen group (legacy behavior)
        List<SubstanceFamilyAssignmentResponse> families = family != null ? List.of(family) : List.of();
        SubstanceAllergenGroupAssignmentResponse allergenGroup =
                allergenGroups != null && !allergenGroups.isEmpty() ? allergenGroups.get(0) : null;
        return toResponse(entity, substanceClass, families, allergenGroup, null, List.of());
    }

    /**
     * Converts a Substance entity to SubstanceResponse with complete related data.
     *
     * <p>
     * This method includes all related assignments: - Class (one-to-one) - Families (many-to-many) - Allergen groups
     * (one-to-one stored as List for API compatibility) - Function (one-to-one) - Function inventories (many-to-many)
     *
     * <p>
     * All related data must be fetched separately from their respective repositories by the service layer.
     *
     * @param entity the Substance entity to convert
     * @param substanceClass the substance's class (optional, one-to-one relationship)
     * @param families the substance's family assignments (many-to-many relationship)
     * @param allergenGroup the substance's allergen group assignment (optional, one-to-one relationship)
     * @param function the substance's function assignment (optional, one-to-one relationship)
     * @param functionInventories the substance's function inventory assignments (many-to-many relationship)
     * @return SubstanceResponse with all related data included
     * @since 1.0
     */
    public static SubstanceResponse toResponse(Substance entity, SubstanceClassAssignmentResponse substanceClass,
            List<SubstanceFamilyAssignmentResponse> families, SubstanceAllergenGroupAssignmentResponse allergenGroup,
            SubstanceFunctionResponse function,
            List<SubstanceFunctionInventoryAssignmentResponse> functionInventories) {
        // Convert single allergen group to list for API compatibility
        List<SubstanceAllergenGroupAssignmentResponse> allergenGroups =
                allergenGroup != null ? List.of(allergenGroup) : List.of();

        return new SubstanceResponse(entity.getId(), entity.getEuName().getName(), entity.getUsName().getName(),
                entity.getAllergens26(), entity.getRegulatoryNotes(),
                SubstanceIdentifierMapper.toResponseList(entity.getIdentifiers()), substanceClass,
                families != null ? families : List.of(), allergenGroups, function,
                functionInventories != null ? functionInventories : List.of(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static List<SubstanceResponse> toResponseList(List<Substance> entities) {
        return entities.stream().map(SubstanceMapper::toResponse).toList();
    }

    public static Substance updateEntity(Substance entity, UpdateSubstanceRequest request, Inci euInci, Inci usInci) {
        if (euInci != null) {
            entity.setEuName(euInci);
        }
        if (usInci != null) {
            entity.setUsName(usInci);
        }
        request.allergens26().ifPresent(entity::setAllergens26);
        request.regulatoryNotes().ifPresent(entity::setRegulatoryNotes);
        // Note: Identifiers are now processed separately in SubstanceService to handle CAS/EINECS collections
        return entity;
    }
}
