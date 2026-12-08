package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Optional;

/**
 * Request DTO for creating a new unit type.
 *
 * @param code the unique code for the unit type (e.g., "WEIGHT", "VOLUME")
 * @param name the descriptive name of the unit type (e.g., "Weight", "Volume")
 * @param active active status; defaults to true if not specified
 * @since 4.3
 */
public record CreateUnitTypeRequest(
        @NotBlank(message = "{validation.unit.type.code.required}") @Size(max = 50,
                message = "{validation.unit.type.code.size}") @Pattern(regexp = "^[A-Za-z0-9_]+$",
                        message = "{validation.unit.type.code.pattern}") String code,

        @NotBlank(message = "{validation.unit.type.name.required}") @Size(max = 200,
                message = "{validation.unit.type.name.size}") String name,

        Optional<Boolean> active) {
}
