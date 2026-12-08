package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating an InternalStatus.
 *
 * @param code the internal status code (required, max 100 characters)
 * @param color the internal status color as hex code (required, format: #RRGGBB)
 * @since 1.0
 */
public record CreateInternalStatusRequest(
        @NotBlank(message = "{validation.internal.status.code.not.blank}") @Size(max = 100,
                message = "{validation.internal.status.code.size}") String code,
        @NotBlank(message = "{validation.internal.status.color.not.blank}") @Pattern(regexp = "^#[0-9A-Fa-f]{6}$",
                message = "{validation.internal.status.color.pattern}") String color) {
}
