package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Size;
import java.util.Optional;

/**
 * Request DTO for updating a substance function inventory.
 *
 * @param name the function inventory name (optional for partial updates)
 * @param active whether the function inventory is active (optional for partial updates)
 * @since 1.0
 */
public record UpdateSubstanceFunctionInventoryRequest(@Size(min = 1, max = 200,
        message = "{validation.substance.function.inventory.name.size}") @JsonInclude(JsonInclude.Include.NON_NULL) String name,
        Optional<Boolean> active) {
}
