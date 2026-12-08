package com.genericsoftware.regplatform.core.dto.referencedata;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Optional;

/**
 * Request DTO for updating a REACH status reference data.
 *
 * @param code the REACH status code (optional, unique if updated, max 100 chars)
 * @param description the REACH status description (optional)
 * @param displayOrder the display order for sorting (optional, positive if provided)
 * @param active whether the REACH status is active (optional)
 * @since 5.1
 */
public record UpdateReachStatusRequest(
        @NotBlank(message = "{validation.reach.status.code.required}") @Size(max = 100,
                message = "{validation.reach.status.code.size}") Optional<String> code,

        @NotBlank(message = "{validation.reach.status.description.required}") Optional<String> description,

        @Positive(message = "{validation.reach.status.display.order.positive}") Optional<Integer> displayOrder,

        Optional<Boolean> active) {
}
