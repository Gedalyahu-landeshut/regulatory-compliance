package com.genericsoftware.regplatform.core.dto.inventory.substance;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

/**
 * Request DTO to update substance family assignments.
 *
 * <p>
 * Contains the complete list of family IDs that should be assigned to the substance. The service will calculate the
 * diff to determine which assignments to add and which to delete. The substance ID is provided in the URL path
 * parameter. An empty list will remove all family assignments.
 *
 * @param familyIds the complete list of substance family IDs to assign (empty list clears all assignments)
 */
public record CreateSubstanceFamilyAssignmentRequest(
        @NotNull(message = "validation.family.ids.required") List<UUID> familyIds) {
}
