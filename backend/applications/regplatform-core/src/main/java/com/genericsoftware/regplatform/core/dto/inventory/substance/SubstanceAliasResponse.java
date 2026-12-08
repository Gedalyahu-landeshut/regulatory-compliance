package com.genericsoftware.regplatform.core.dto.inventory.substance;

import com.genericsoftware.regplatform.core.dto.inventory.inci.InciResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for substance alias operations.
 *
 * <p>
 * Includes the full INCI reference and audit fields for tracking changes.
 *
 * @param id The unique identifier of the alias
 * @param substanceId The ID of the substance
 * @param aliasTypeId The ID of the alias type
 * @param aliasTypeName The name of the alias type (denormalized for convenience)
 * @param inci The INCI ingredient this alias references
 * @param createdDate Timestamp when the alias was created
 * @param createdBy Username who created the alias
 * @param modifiedDate Timestamp of last modification
 * @param modifiedBy Username who last modified the alias
 * @since 1.0
 */
public record SubstanceAliasResponse(@NotNull UUID id, @NotNull UUID substanceId, @NotNull UUID aliasTypeId,
        @NotBlank @Size(max = 200) String aliasTypeName, @NotNull InciResponse inci, @NotNull ZonedDateTime createdDate,
        @NotBlank String createdBy, @NotNull ZonedDateTime modifiedDate, @NotBlank String modifiedBy) {
}
