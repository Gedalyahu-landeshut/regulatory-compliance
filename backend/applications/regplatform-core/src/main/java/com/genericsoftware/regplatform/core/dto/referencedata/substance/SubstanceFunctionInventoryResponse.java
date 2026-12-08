package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for substance function inventory reference data.
 *
 * @param id the unique identifier
 * @param name the function inventory name (e.g., "EU Cosmetic Inventory", "US FDA List")
 * @param active whether the function inventory is active
 * @param createdDate when the inventory was created
 * @param modifiedDate when the inventory was last modified
 * @param createdBy the user who created the inventory
 * @param modifiedBy the user who last modified the inventory
 * @since 1.0
 */
public record SubstanceFunctionInventoryResponse(UUID id, String name, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
