package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new substance function.
 *
 * @param name the unique function name
 * @param type the optional function type/category
 * @since 1.0
 */
public record CreateSubstanceFunctionRequest(
        @NotBlank(message = "{validation.substance.function.name.not.blank}") @Size(min = 1, max = 200,
                message = "{validation.substance.function.name.size}") String name,
        @Size(min = 0, max = 50, message = "{validation.substance.function.type.size}") String type) {
}
