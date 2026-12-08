package com.genericsoftware.regplatform.core.dto.inventory.substance.restriction;

import java.util.List;

/**
 * Response DTO for duplicate validation check.
 *
 * <p>
 * Indicates whether a restriction would be a duplicate before actually creating or updating it. Used for pre-validation
 * in the UI. Includes detailed information about ALL duplicate restrictions found to help users identify conflicts.
 *
 * <p>
 * Example:
 *
 * <pre>
 * ValidateDuplicateSubstanceRestrictionResponse response = new ValidateDuplicateSubstanceRestrictionResponse(true,
 *         List.of(duplicateDetail1, duplicateDetail2), "Found 2 duplicate restriction(s)");
 * </pre>
 *
 * @param isDuplicate true if the restriction would be a duplicate
 * @param duplicateRestrictions list of all duplicate restriction details (empty if isDuplicate is false)
 * @param message human-readable validation message
 * @since 1.0
 */
public record ValidateDuplicateSubstanceRestrictionResponse(boolean isDuplicate,
        List<DuplicateRestrictionDetail> duplicateRestrictions, String message) {
}
