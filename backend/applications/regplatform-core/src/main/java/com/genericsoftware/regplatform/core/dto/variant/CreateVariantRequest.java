package com.genericsoftware.regplatform.core.dto.variant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Request DTO for creating a Variant.
 *
 * <p>
 * Only {@code projectId}, {@code name}, and {@code code} are required. {@code shade} and {@code description} are
 * optional at creation. {@code texture} and {@code fragrance} are deliberately absent from this record - per the MP-610
 * spec they are only ever set afterward via {@link UpdateVariantRequest} on the Variant detail page.
 *
 * @param projectId the parent project (required)
 * @param name the variant name (required, unique within the parent project)
 * @param code the variant code (required, globally unique)
 * @param shade the shade/colour descriptor (optional)
 * @param description a free-text description (optional)
 * @since 1.0
 */
public record CreateVariantRequest(@NotNull(message = "{validation.variant.project.id.required}") UUID projectId,
        @NotBlank(message = "{validation.variant.name.required}") @Size(max = 255,
                message = "{validation.variant.name.size}") String name,
        @NotBlank(message = "{validation.variant.code.required}") @Size(max = 20,
                message = "{validation.variant.code.size}") String code,
        @Size(max = 255, message = "{validation.variant.shade.size}") String shade, String description) {
}
