package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a FormulationProductType.
 *
 * @param name the product type name (required, unique)
 * @param galenicCode the galenic code suffix used in project code suggestion (optional, e.g. "MA")
 * @since 1.0
 */
public record CreateFormulationProductTypeRequest(
        @NotBlank(message = "{validation.formulation.product.type.name.required}") @Size(max = 255,
                message = "{validation.formulation.product.type.name.size}") String name,
        @Size(max = 10, message = "{validation.formulation.product.type.galenic.code.size}") String galenicCode) {
}
