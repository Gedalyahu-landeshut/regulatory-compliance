package com.genericsoftware.regplatform.core.dto.inventory.substance;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Request DTO for bulk updating substance aliases.
 *
 * <p>
 * Contains the desired final state of aliases for a substance. Each alias type can have at most one INCI assignment.
 * Sending a null inciId removes the assignment for that type. This is an idempotent operation: calling twice with the
 * same data produces the same result.
 *
 * @param assignments list of alias type assignments (null INCI = remove)
 * @since 1.0
 */
public record UpdateSubstanceAliasesRequest(@NotNull(
        message = "validation.substance.aliases.assignments.not.null") @Valid List<SubstanceAliasAssignmentRequest> assignments) {
}
