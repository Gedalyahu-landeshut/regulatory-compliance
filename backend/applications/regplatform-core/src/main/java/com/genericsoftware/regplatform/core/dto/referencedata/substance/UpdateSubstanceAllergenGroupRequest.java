package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Size;
import java.util.Optional;

/**
 * Request DTO for updating an allergen group.
 *
 * @param name the allergen group name (optional for partial updates)
 * @param active whether the allergen group is active (optional for partial updates)
 * @since 1.0
 */
public record UpdateSubstanceAllergenGroupRequest(@Size(min = 1, max = 200,
        message = "{validation.allergen.group.name.size}") @JsonInclude(JsonInclude.Include.NON_NULL) String name,
        Optional<Boolean> active) {
}
