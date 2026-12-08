package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

import java.util.Optional;

/**
 * Request DTO for updating an equipment type (partial update).
 *
 * <p>
 * A field that is omitted, or sent as JSON {@code null}, is left untouched - {@code null} does <strong>not</strong>
 * clear a value. The name cannot be cleared at all: a name that is empty once trimmed is refused with a 400.
 *
 * @param name the new name, trimmed before the uniqueness check; at most 255 characters
 * @param active the new active flag
 * @since 1.0
 */
@Schema(description = "Partial update. An omitted field or JSON null leaves the value untouched (null does not clear). The name cannot be cleared.")
public record UpdateEquipmentTypeRequest(
        Optional<@Size(max = 255, message = "{validation.equipment.type.name.size}") String> name,
        Optional<Boolean> active) {
}
