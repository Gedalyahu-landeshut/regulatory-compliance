package com.genericsoftware.regplatform.core.dto.inventory.substance;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Request DTO for a single substance alias assignment.
 *
 * <p>
 * Represents a single alias type assignment for a substance. Each substance can have at most one INCI per alias type.
 * If inciId is null, the assignment for this alias type will be removed.
 *
 * @param aliasTypeId the ID of the alias type (required)
 * @param inciId the ID of the INCI ingredient (nullable: null = remove assignment)
 * @since 1.0
 */
public record SubstanceAliasAssignmentRequest(
        @NotNull(message = "validation.substance.alias.type.id.not.null") UUID aliasTypeId, UUID inciId // Nullable:
                                                                                                        // null means
                                                                                                        // remove the
                                                                                                        // assignment
                                                                                                        // for this type
) {
}
