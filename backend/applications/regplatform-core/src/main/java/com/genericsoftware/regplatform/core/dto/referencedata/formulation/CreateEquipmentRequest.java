package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Request DTO for creating a piece of equipment.
 *
 * <p>
 * The name is trimmed before it is checked for uniqueness on the chosen site and stored; a name that is empty once
 * trimmed is refused with a 400. A blank description is stored as {@code null}.
 *
 * @param name the equipment name, required, at most 255 characters; unique per site, ignoring case
 * @param description optional free text, at most 2000 characters
 * @param equipmentTypeId the equipment type, required; it must exist and be active
 * @param siteId the site the equipment belongs to, required; it must exist and be active
 * @param active whether the equipment is active; optional, {@code null} means active
 * @since 1.0
 */
public record CreateEquipmentRequest(
        @NotBlank(message = "{validation.equipment.name.required}") @Size(max = 255,
                message = "{validation.equipment.name.size}") String name,
        @Size(max = 2000, message = "{validation.equipment.description.size}") String description,
        @NotNull(message = "{validation.equipment.equipment.type.required}") UUID equipmentTypeId,
        @NotNull(message = "{validation.equipment.site.required}") UUID siteId, Boolean active) {
}
