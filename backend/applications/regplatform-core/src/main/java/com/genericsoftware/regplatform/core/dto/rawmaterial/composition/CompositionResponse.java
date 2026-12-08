package com.genericsoftware.regplatform.core.dto.rawmaterial.composition;

import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.CompositionStatus;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for a complete raw material composition with all entries and validation summary.
 *
 * <p>
 * Contains all information for a specific composition version:
 * <ul>
 * <li>Version metadata (ID, version number, status, effective date)</li>
 * <li>Version comment explaining the change</li>
 * <li>All ingredient composition entries</li>
 * <li>All allergen composition entries</li>
 * <li>Allergen groups with aggregated concentrations</li>
 * <li>Validation summary with percentage totals and warnings</li>
 * <li>Audit information</li>
 * </ul>
 *
 * @param id unique identifier of this composition version
 * @param rawMaterialId UUID of the parent raw material
 * @param versionNumber auto-incremented version number for this raw material
 * @param effectiveDate date when this version became effective
 * @param versionComment mandatory comment explaining the version change
 * @param status version status (DRAFT, ACTIVE, or SUPERSEDED)
 * @param ingredients list of ingredient composition entries
 * @param allergens list of allergen composition entries
 * @param allergenGroups list of allergen groups with aggregated total concentrations from all substances
 * @param validationSummary percentage totals and warnings
 * @param createdDate timestamp when composition was created
 * @param modifiedDate timestamp of last modification
 * @param createdBy user who created the composition
 * @param modifiedBy user who last modified the composition
 * @since 1.0
 */
public record CompositionResponse(UUID id, UUID rawMaterialId, Integer versionNumber, LocalDate effectiveDate,
        String versionComment, CompositionStatus status, List<IngredientCompositionResponse> ingredients,
        List<AllergenCompositionResponse> allergens, List<AllergenGroupConcentrationResponse> allergenGroups,
        ValidationSummaryResponse validationSummary, ZonedDateTime createdDate, ZonedDateTime modifiedDate,
        String createdBy, String modifiedBy) {
}
