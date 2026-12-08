package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new substance alias type.
 *
 * @param name the unique alias type name
 * @param description the optional description
 * @since 1.0
 */
public record CreateSubstanceAliasTypeRequest(
        @NotBlank(message = "{validation.alias.type.name.not.blank}") @Size(min = 1, max = 50,
                message = "{validation.alias.type.name.size}") String name,
        @Size(min = 0, max = 200, message = "{validation.alias.type.description.size}") String description) {
}
