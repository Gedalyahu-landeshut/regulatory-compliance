package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for updating a piece of equipment (partial update).
 *
 * <p>
 * A field that is omitted, or sent as JSON {@code null}, is left untouched - {@code null} does <strong>not</strong>
 * clear a value. Two consequences:
 * <ul>
 * <li>the description is cleared by sending a blank string ({@code ""} or spaces), which is stored as
 * {@code null};</li>
 * <li>the name, the type and the site cannot be cleared - a name that is empty once trimmed is refused with a 400.</li>
 * </ul>
 *
 * <p>
 * Choosing an inactive equipment type or site is refused, but only when it actually changes: sending the type or site
 * the equipment already has is accepted even if it has since been deactivated.
 *
 * @param name the new name, trimmed before the per-site uniqueness check; at most 255 characters
 * @param description the new description, at most 2000 characters; blank clears it
 * @param equipmentTypeId the new equipment type; it must exist, and be active if it differs from the current one
 * @param siteId the new site; it must exist, and be active if it differs from the current one
 * @param active the new active flag
 * @since 1.0
 */
@Schema(description = "Partial update. An omitted field or JSON null leaves the value untouched (null does not clear). Send a blank description to clear it; the name, type and site cannot be cleared. An inactive equipment type or site is refused only when the type or site changes.")
public record UpdateEquipmentRequest(
        Optional<@Size(max = 255, message = "{validation.equipment.name.size}") String> name,
        Optional<@Size(max = 2000, message = "{validation.equipment.description.size}") String> description,
        Optional<UUID> equipmentTypeId, Optional<UUID> siteId, Optional<Boolean> active) {
}
