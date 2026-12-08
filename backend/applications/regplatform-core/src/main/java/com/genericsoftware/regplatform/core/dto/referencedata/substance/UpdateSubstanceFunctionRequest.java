package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Size;
import java.util.Optional;

/**
 * Request DTO for updating a substance function.
 *
 * @param name the function name (optional for partial updates)
 * @param type the function type/category (optional for partial updates)
 * @param active whether the function is active (optional for partial updates)
 * @since 1.0
 */
public record UpdateSubstanceFunctionRequest(@Size(min = 1, max = 200,
        message = "{validation.substance.function.name.size}") @JsonInclude(JsonInclude.Include.NON_NULL) String name,
        @Size(min = 0, max = 50,
                message = "{validation.substance.function.type.size}") @JsonInclude(JsonInclude.Include.NON_NULL) String type,
        Optional<Boolean> active) {
}
