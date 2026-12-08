package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.AllergenComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.CompositionStatus;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.IngredientComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.RawMaterialComposition;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.CompositionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.CompositionVersionHistoryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.CreateCompositionRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.ValidationSummaryResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Static utility mapper for RawMaterialComposition entities and DTOs.
 *
 * <p>
 * Provides mapping between composition domain entities and their corresponding DTOs. Handles composition creation,
 * response transformation, and validation summary calculation.
 *
 * @since 1.0
 */
public final class RawMaterialCompositionMapper {

    private RawMaterialCompositionMapper() {
    }

    /**
     * Map create request to domain entity for a new composition version.
     *
     * @param rawMaterial the parent raw material
     * @param request the creation request with version comment
     * @param versionNumber the auto-incremented version number
     * @param createdBy the user creating the composition
     * @return new RawMaterialComposition entity with DRAFT status
     */
    public static RawMaterialComposition toEntity(RawMaterial rawMaterial, CreateCompositionRequest request,
            Integer versionNumber, String createdBy) {
        return RawMaterialComposition.builder().rawMaterial(rawMaterial).rawMaterialId(rawMaterial.getId())
                .versionNumber(versionNumber).effectiveDate(LocalDate.now()).versionComment(request.versionComment())
                .status(CompositionStatus.DRAFT).ingredientCompositions(new ArrayList<>())
                .allergenCompositions(new ArrayList<>()).build();
    }

    /**
     * Map composition entity to response DTO with all entries and validation summary.
     *
     * @param entity the composition entity
     * @param ingredients list of mapped ingredient responses
     * @param allergens list of mapped allergen responses
     * @param allergenGroups list of allergen group concentrations
     * @return CompositionResponse DTO
     */
    public static CompositionResponse toResponse(RawMaterialComposition entity,
            List<com.genericsoftware.regplatform.core.dto.rawmaterial.composition.IngredientCompositionResponse> ingredients,
            List<com.genericsoftware.regplatform.core.dto.rawmaterial.composition.AllergenCompositionResponse> allergens,
            List<com.genericsoftware.regplatform.core.dto.rawmaterial.composition.AllergenGroupConcentrationResponse> allergenGroups) {
        ValidationSummaryResponse validationSummary =
                calculateValidationSummary(entity.getIngredientCompositions(), entity.getAllergenCompositions());

        return new CompositionResponse(entity.getId(), entity.getRawMaterialId(), entity.getVersionNumber(),
                entity.getEffectiveDate(), entity.getVersionComment(), entity.getStatus(), ingredients, allergens,
                allergenGroups, validationSummary, entity.getCreatedDate(), entity.getModifiedDate(),
                entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Map composition entity to version history response (lightweight, without entries).
     *
     * @param entity the composition entity
     * @return CompositionVersionHistoryResponse DTO
     */
    public static CompositionVersionHistoryResponse toVersionHistoryResponse(RawMaterialComposition entity) {
        return new CompositionVersionHistoryResponse(entity.getId(), entity.getVersionNumber(),
                entity.getEffectiveDate(), entity.getVersionComment(), entity.getStatus(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Calculate validation summary for ingredient and allergen percentages.
     *
     * @param ingredients list of ingredient compositions
     * @param allergens list of allergen compositions
     * @return ValidationSummaryResponse with totals and warnings
     */
    private static ValidationSummaryResponse calculateValidationSummary(List<IngredientComposition> ingredients,
            List<AllergenComposition> allergens) {
        // Calculate ingredient total
        BigDecimal ingredientTotal = ingredients.stream().map(IngredientComposition::getPercentageUsed)
                .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate allergen total
        BigDecimal allergenTotal = allergens.stream().map(AllergenComposition::getPercentageUsed)
                .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);

        // Check if totals equal 100
        BigDecimal hundred = new BigDecimal("100.00");
        boolean ingredientEquals100 = ingredientTotal.compareTo(hundred) == 0;
        boolean allergenEquals100 = allergenTotal.compareTo(hundred) == 0;

        // Generate warnings
        List<String> warnings = new ArrayList<>();
        if (!ingredientEquals100 && ingredientTotal.compareTo(BigDecimal.ZERO) > 0) {
            warnings.add("validation.composition.ingredient.total.warning");
        }
        if (!allergenEquals100 && allergenTotal.compareTo(BigDecimal.ZERO) > 0) {
            warnings.add("validation.composition.allergen.total.warning");
        }

        return new ValidationSummaryResponse(ingredientTotal, allergenTotal, ingredientEquals100, allergenEquals100,
                warnings);
    }
}
