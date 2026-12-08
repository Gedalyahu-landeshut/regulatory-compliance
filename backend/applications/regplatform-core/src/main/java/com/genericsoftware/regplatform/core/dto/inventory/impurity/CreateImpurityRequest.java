package com.genericsoftware.regplatform.core.dto.inventory.impurity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request DTO for creating a new impurity.
 *
 * @param name Impurity name (required, 1-200 characters)
 * @param casNumbers List of CAS numbers (optional, each must match format XXXXX-XX-X)
 * @param comment Additional comments (optional, max 1000 characters)
 * @since 1.0
 */
public record CreateImpurityRequest(
        @NotBlank(message = "{validation.impurity.name.not.blank}") @Size(max = 200,
                message = "{validation.impurity.name.size}") String name,

        List<@NotBlank(message = "{validation.impurity.cas.number.not.blank}") @Pattern(
                regexp = "^\\d{2,7}-\\d{2}-\\d$",
                message = "{validation.impurity.cas.number.pattern}") String> casNumbers,

        @Size(max = 1000, message = "{validation.impurity.comment.size}") String comment) {
}
