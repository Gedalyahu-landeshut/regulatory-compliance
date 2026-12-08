package com.genericsoftware.regplatform.core.dto.referencedata.shared;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a MainOrigin.
 *
 * @param name the origin name (required, max 255 characters)
 * @since 4.1.1
 */
public record CreateMainOriginRequest(@NotBlank(message = "{validation.main.origin.name.not.blank}") @Size(max = 255,
        message = "{validation.main.origin.name.size}") String name) {
}
