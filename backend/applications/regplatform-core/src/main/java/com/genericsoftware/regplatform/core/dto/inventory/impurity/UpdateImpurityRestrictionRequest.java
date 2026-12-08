package com.genericsoftware.regplatform.core.dto.inventory.impurity;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for updating an existing impurity restriction (partial update).
 *
 * <p>
 * Note: The restriction list cannot be changed after creation. If a different restriction list is needed, delete the
 * existing restriction and create a new one.
 *
 * @param applicationsAndUsesIds Optional list of application IDs (replaces existing list)
 * @param maxConcentration Optional concentration (null to remove, value to set/update)
 * @param comment Optional comment (max 1000 characters if provided)
 * @since 1.0
 */
public record UpdateImpurityRestrictionRequest(Optional<List<UUID>> applicationsAndUsesIds,

        Optional<@Valid ConcentrationValueDto> maxConcentration,

        Optional<@Size(max = 1000, message = "{validation.impurity.restriction.comment.size}") String> comment) {
}
