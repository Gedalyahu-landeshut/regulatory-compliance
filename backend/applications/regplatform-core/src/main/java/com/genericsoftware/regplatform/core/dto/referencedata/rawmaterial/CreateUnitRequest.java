package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Request DTO for creating a new unit.
 *
 * @param code the unique code for the unit (e.g., "Kg", "L"), uppercase letters, numbers, and underscores only
 * @param name the descriptive name of the unit (e.g., "Kilogram", "Liter")
 * @param unitTypeId the {@code unit_type} reference-data category for the unit (only one default per type)
 * @param isDefault whether this unit is the default for its type (only one per type can be default)
 * @since 1.0
 */
public record CreateUnitRequest(
        @NotBlank(message = "{validation.unit.code.required}") @Size(max = 50,
                message = "{validation.unit.code.size}") @Pattern(regexp = "^[A-Za-z0-9_]+$",
                        message = "{validation.unit.code.pattern}") String code,

        @NotBlank(message = "{validation.unit.name.required}") @Size(max = 200,
                message = "{validation.unit.name.size}") String name,

        @NotNull(message = "{validation.unit.type.required}") UUID unitTypeId,

        Boolean isDefault) {
}
