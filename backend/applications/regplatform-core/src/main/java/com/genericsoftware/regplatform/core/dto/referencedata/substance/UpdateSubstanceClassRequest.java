package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Size;
import java.util.Optional;

/**
 * Request DTO for updating a substance class.
 *
 * @param name the class name (optional for partial updates)
 * @param active whether the class is active (optional for partial updates)
 * @since 1.0
 */
public record UpdateSubstanceClassRequest(
        @Size(min = 1, max = 200,
                message = "{validation.class.name.size}") @JsonInclude(JsonInclude.Include.NON_NULL) String name,
        Optional<Boolean> active) {
}
