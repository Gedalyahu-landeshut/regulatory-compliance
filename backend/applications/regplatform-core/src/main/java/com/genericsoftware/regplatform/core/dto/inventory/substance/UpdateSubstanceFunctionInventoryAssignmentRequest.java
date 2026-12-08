package com.genericsoftware.regplatform.core.dto.inventory.substance;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

/**
 * Request DTO to update substance function inventory assignments.
 *
 * <p>
 * The request contains the complete desired list of function inventories for a substance. The backend calculates the
 * difference and performs both add and remove operations as needed.
 *
 * @param inventoryIds the complete desired list of substance function inventory IDs (multi-select)
 */
public record UpdateSubstanceFunctionInventoryAssignmentRequest(
        @NotNull(message = "validation.function.inventory.ids.required") List<UUID> inventoryIds) {
}
