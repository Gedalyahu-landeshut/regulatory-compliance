package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new ProductType.
 *
 * @param name the name of the product type, must be unique and 3-200 characters
 * @since 1.0
 */
public record CreateProductTypeRequest(@NotBlank(message = "{validation.product.type.name.required}") @Size(min = 3,
        max = 200, message = "{validation.product.type.name.size}") String name) {
}
