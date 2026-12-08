package com.genericsoftware.regplatform.core.dto.inventory.substance;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Request DTO for creating a substance alias.
 *
 * <p>
 * Links a substance to an INCI ingredient through a specific alias type (e.g., Trade Name, ECHA Name).
 *
 * @param substanceId The ID of the substance (must match path parameter)
 * @param aliasTypeId The ID of the alias type (e.g., Trade Name, ECHA Name)
 * @param inciId The ID of the INCI ingredient this alias references
 * @since 1.0
 */
public record CreateSubstanceAliasRequest(
        @NotNull(message = "{validation.substance.alias.substance.id.not.null}") UUID substanceId,
        @NotNull(message = "{validation.substance.alias.alias.type.id.not.null}") UUID aliasTypeId,
        @NotNull(message = "{validation.substance.alias.inci.id.not.null}") UUID inciId) {
}
