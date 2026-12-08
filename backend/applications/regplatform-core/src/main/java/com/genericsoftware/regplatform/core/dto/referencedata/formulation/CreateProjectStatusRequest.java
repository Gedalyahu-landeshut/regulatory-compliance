package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a ProjectStatus.
 *
 * @since 1.0
 */
public record CreateProjectStatusRequest(
        @NotBlank(message = "{validation.project.status.name.required}") @Size(max = 100,
                message = "{validation.project.status.name.size}") String name,
        @NotBlank(message = "{validation.project.status.color.required}") @Pattern(regexp = "^#[0-9A-Fa-f]{6}$",
                message = "{validation.project.status.color.pattern}") String color) {
}
