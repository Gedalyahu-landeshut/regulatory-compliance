package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new substance function inventory.
 *
 * @param name the unique function inventory name (e.g., "EU Cosmetic Inventory", "US FDA List")
 * @since 1.0
 */
public record CreateSubstanceFunctionInventoryRequest(
        @NotBlank(message = "{validation.substance.function.inventory.name.not.blank}") @Size(min = 1, max = 200,
                message = "{validation.substance.function.inventory.name.size}") String name) {
}
