package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new supplier.
 *
 * @param code the supplier code (required, max 100 characters)
 * @param name the supplier name (required, max 255 characters)
 * @since 3.1.1
 */
public record CreateSupplierRequest(
        @NotBlank(message = "{validation.supplier.code.not.blank}") @Size(max = 100,
                message = "{validation.supplier.code.size}") String code,
        @NotBlank(message = "{validation.supplier.name.not.blank}") @Size(max = 255,
                message = "{validation.supplier.name.size}") String name) {
}
