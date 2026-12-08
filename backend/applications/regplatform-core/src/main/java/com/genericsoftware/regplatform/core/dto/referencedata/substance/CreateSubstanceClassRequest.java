package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new substance class.
 *
 * @param name the unique class name
 * @since 1.0
 */
public record CreateSubstanceClassRequest(@NotBlank(message = "{validation.class.name.not.blank}") @Size(min = 1,
        max = 200, message = "{validation.class.name.size}") String name) {
}
