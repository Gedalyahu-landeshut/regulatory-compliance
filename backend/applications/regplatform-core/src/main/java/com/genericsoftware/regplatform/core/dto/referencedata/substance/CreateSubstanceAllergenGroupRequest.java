package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new allergen group.
 *
 * @param name the unique allergen group name
 * @since 1.0
 */
public record CreateSubstanceAllergenGroupRequest(
        @NotBlank(message = "{validation.allergen.group.name.not.blank}") @Size(min = 1, max = 200,
                message = "{validation.allergen.group.name.size}") String name) {
}
