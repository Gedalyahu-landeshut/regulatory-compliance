package com.genericsoftware.regplatform.core.dto.referencedata.brand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a BrandType.
 *
 * @param name the brand type name (required, max 100 characters)
 * @since 1.0
 */
public record CreateBrandTypeRequest(@NotBlank(message = "{validation.brand.type.name.required}") @Size(max = 100,
        message = "{validation.brand.type.name.size}") String name) {
}
