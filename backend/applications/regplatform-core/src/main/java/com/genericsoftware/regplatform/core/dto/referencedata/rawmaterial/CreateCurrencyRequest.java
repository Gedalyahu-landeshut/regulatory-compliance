package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a Currency reference data entry.
 *
 * @param code the ISO 4217 currency code (required, exactly 3 uppercase letters)
 * @param name the currency display name (required, max 100 characters)
 * @since 1.0
 */
public record CreateCurrencyRequest(
        @NotBlank(message = "{validation.currency.code.required}") @Pattern(regexp = "[A-Z]{3}",
                message = "{validation.currency.code.format}") String code,

        @NotBlank(message = "{validation.currency.name.required}") @Size(max = 100,
                message = "{validation.currency.name.size}") String name) {
}
