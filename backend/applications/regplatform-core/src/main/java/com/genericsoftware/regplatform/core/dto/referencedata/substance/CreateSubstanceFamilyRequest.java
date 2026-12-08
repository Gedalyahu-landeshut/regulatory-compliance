package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new substance family.
 *
 * @param name the unique family name
 * @since 1.0
 */
public record CreateSubstanceFamilyRequest(@NotBlank(message = "{validation.substance.family.name.not.blank}") @Size(
        min = 1, max = 200, message = "{validation.substance.family.name.size}") String name) {
}
