package com.genericsoftware.regplatform.core.dto.inventory.substance;

import com.genericsoftware.regplatform.core.dto.inventory.inci.InciResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for a substance alias value (INCI assignment).
 *
 * <p>
 * Represents a single INCI ingredient assigned to a substance through an alias type. Includes the assignment audit
 * fields tracking when this specific alias was created/modified.
 *
 * @param assignmentId the unique identifier of the alias assignment
 * @param inci the INCI ingredient being assigned
 * @param createdDate timestamp when the alias was assigned to the substance
 * @param createdBy username who assigned the alias
 * @param modifiedDate timestamp of last modification to this assignment
 * @param modifiedBy username who last modified this assignment
 * @since 1.0
 */
public record SubstanceAliasValueResponse(@NotNull UUID assignmentId, @NotNull @Valid InciResponse inci,
        @NotNull ZonedDateTime createdDate, @NotBlank String createdBy, @NotNull ZonedDateTime modifiedDate,
        @NotBlank String modifiedBy) {
}
