package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for an equipment type.
 *
 * @param id the unique identifier
 * @param name the name
 * @param active whether the equipment type is active
 * @param createdDate the creation timestamp; null for a system write
 * @param modifiedDate the last modification timestamp; null if never modified
 * @param createdBy the user who created it; null for a system write
 * @param modifiedBy the user who last modified it
 * @since 1.0
 */
public record EquipmentTypeResponse(UUID id, String name, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
