package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new PackagingType reference data entry.
 *
 * @param code the short machine-readable code (required, max 50 chars, e.g. "DRUM")
 * @param label the human-readable display label (required, max 100 chars, e.g. "Drum")
 * @since 1.0
 */
public record CreatePackagingTypeRequest(
        @NotBlank(message = "{validation.packagingtype.code.required}") @Size(max = 50,
                message = "{validation.packagingtype.code.size}") String code,

        @NotBlank(message = "{validation.packagingtype.label.required}") @Size(max = 100,
                message = "{validation.packagingtype.label.size}") String label) {
}
