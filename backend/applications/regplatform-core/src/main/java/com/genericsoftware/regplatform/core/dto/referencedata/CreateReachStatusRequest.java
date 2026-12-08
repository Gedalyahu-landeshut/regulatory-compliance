package com.genericsoftware.regplatform.core.dto.referencedata;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new REACH status reference data.
 *
 * @param code the REACH status code (required, unique, max 100 chars)
 * @param description the REACH status description (required)
 * @param displayOrder the display order for sorting (required, positive)
 * @since 5.1
 */
public record CreateReachStatusRequest(
        @NotBlank(message = "{validation.reach.status.code.required}") @Size(max = 100,
                message = "{validation.reach.status.code.size}") String code,

        @NotBlank(message = "{validation.reach.status.description.required}") String description,

        @NotNull(message = "{validation.reach.status.display.order.required}") @Positive(
                message = "{validation.reach.status.display.order.positive}") Integer displayOrder) {
}
