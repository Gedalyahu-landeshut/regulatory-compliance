package com.genericsoftware.regplatform.core.dto.inventory.substance.restriction;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

/**
 * Request DTO for copying restrictions between substances.
 *
 * <p>
 * Copies one or more restrictions from a source substance to multiple target substances. The source substance ID is
 * provided via the URL path parameter. All fields from source restrictions are copied as-is. Duplicate detection is
 * performed per target substance.
 *
 * <p>
 * Example: Copying 2 restrictions to 5 target substances = 10 new restrictions created.
 *
 * @param sourceRestrictionIds list of restriction IDs to copy from the source substance (required, min 1)
 * @param targetSubstanceIds list of target substance IDs to copy restrictions to (required, min 1)
 * @since 1.0
 */
public record CopySubstanceRestrictionsRequest(
        @NotEmpty(message = "At least one source restriction ID is required") List<UUID> sourceRestrictionIds,

        @NotEmpty(message = "At least one target substance ID is required") List<UUID> targetSubstanceIds) {
}
