package com.genericsoftware.regplatform.core.dto.referencedata.impurity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new restriction list.
 *
 * @param name Display name (required, unique)
 * @param description Description (optional)
 * @since 1.0
 */
public record CreateRestrictionListRequest(
        @NotBlank(message = "{validation.restriction.list.name.not.blank}") @Size(max = 255,
                message = "{validation.restriction.list.name.size}") String name,

        String description) {
}
