package com.genericsoftware.regplatform.core.dto.inventory.impurity;

import com.genericsoftware.regplatform.core.dto.referencedata.impurity.RestrictionListResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceApplicationAndUseResponse;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for impurity restriction entity.
 *
 * <p>
 * Includes expanded reference data (restriction list details and application names) for easier frontend consumption.
 * Denormalizes impurity name and CAS numbers for display.
 *
 * @param id Restriction unique identifier
 * @param impurityId Impurity UUID
 * @param impurityName Impurity name (denormalized)
 * @param casNumbers List of CAS numbers (denormalized)
 * @param restrictionList Full restriction list details (expanded)
 * @param applicationsAndUses List of applicationsAndUses (expanded with names and categories)
 * @param maxConcentration Concentration with unit (nullable)
 * @param comment Additional comments (nullable)
 * @param createdDate Creation timestamp
 * @param modifiedDate Last modification timestamp
 * @param createdBy Username who created the restriction
 * @param modifiedBy Username who last modified the restriction
 * @since 1.0
 */
public record ImpurityRestrictionResponse(UUID id, UUID impurityId, String impurityName, List<String> casNumbers,
        RestrictionListResponse restrictionList, List<SubstanceApplicationAndUseResponse> applicationsAndUses,
        ConcentrationValueDto maxConcentration, String comment, ZonedDateTime createdDate, ZonedDateTime modifiedDate,
        String createdBy, String modifiedBy) {
}
