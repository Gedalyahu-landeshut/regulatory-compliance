package com.genericsoftware.regplatform.core.dto.referencedata.brand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a BrandStatus.
 *
 * @since 1.0
 */
public record CreateBrandStatusRequest(@NotBlank(message = "{validation.brand.status.name.required}") @Size(max = 100,
        message = "{validation.brand.status.name.size}") String name) {
}
