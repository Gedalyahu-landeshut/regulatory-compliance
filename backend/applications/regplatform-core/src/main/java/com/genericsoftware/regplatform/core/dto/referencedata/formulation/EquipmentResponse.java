package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for a piece of equipment.
 *
 * @param id the unique identifier
 * @param name the equipment name
 * @param description the optional free-text description; null when not set
 * @param equipmentTypeId the identifier of the equipment's type
 * @param equipmentTypeName the display name of the equipment's type (the list's type column)
 * @param siteId the identifier of the site the equipment belongs to
 * @param siteName the display name of the site (the list's site column)
 * @param active whether the equipment is active
 * @param createdDate the creation timestamp; null for a system write
 * @param modifiedDate the last modification timestamp; null if never modified
 * @param createdBy the user who created it; null for a system write
 * @param modifiedBy the user who last modified it
 * @since 1.0
 */
public record EquipmentResponse(UUID id, String name, String description, UUID equipmentTypeId,
        String equipmentTypeName, UUID siteId, String siteName, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
