package com.genericsoftware.regplatform.core.dto.inventory.impurity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Optional;

/**
 * Request DTO for updating an existing impurity (partial update).
 *
 * @param name Optional impurity name (1-200 characters if provided)
 * @param casNumbers Optional list of CAS numbers (full replacement, each must match format if provided)
 * @param comment Optional comment (max 1000 characters if provided)
 * @since 1.0
 */
public record UpdateImpurityRequest(
        Optional<@Size(min = 1, max = 200, message = "{validation.impurity.name.size}") String> name,

        Optional<List<@NotBlank(message = "{validation.impurity.cas.number.not.blank}") @Pattern(
                regexp = "^\\d{2,7}-\\d{2}-\\d$",
                message = "{validation.impurity.cas.number.pattern}") String>> casNumbers,

        Optional<@Size(max = 1000, message = "{validation.impurity.comment.size}") String> comment) {
}
