package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Request DTO for creating a RawMaterialCountryOrigin entry.
 *
 * <p>
 * Tracks country-level sourcing of raw materials with optional percentage breakdown. The raw material ID is provided as
 * a path variable in the request URL, not in the request body.
 *
 * @param countryCode the ISO country code of the origin
 * @param percentage the optional percentage contribution (0.0001 to 100.0000, stored as NUMERIC(7,4) up to 4 decimal
 * places)
 * @param displayOrder the display order for UI rendering
 * @since 4.1.1
 */
public record CreateRawMaterialCountryOriginRequest(
        @NotBlank(message = "{validation.country.code.required}") String countryCode,
        @DecimalMin(value = "0.0001", message = "{validation.percentage.min}") @DecimalMax(value = "100.0000",
                message = "{validation.percentage.max}") BigDecimal percentage,
        @NotNull(message = "{validation.display.order.required}") Integer displayOrder) {
}
