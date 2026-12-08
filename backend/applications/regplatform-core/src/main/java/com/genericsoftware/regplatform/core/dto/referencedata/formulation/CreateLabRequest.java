package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a Lab.
 *
 * @since 1.0
 */
public record CreateLabRequest(@NotBlank(message = "{validation.lab.name.required}") @Size(max = 255,
        message = "{validation.lab.name.size}") String name) {
}
