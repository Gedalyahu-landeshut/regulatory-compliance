package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for creating a RawMaterialOrigin entry.
 *
 * <p>
 * The raw material ID is provided as a path variable in the request URL.
 *
 * @param mainOriginId the ID of the main origin reference data
 * @param percentage the optional percentage contribution (0.0001 to 100.0000, stored as NUMERIC(7,4) up to 4 decimal
 * places)
 * @param displayOrder the display order for UI rendering
 * @since 4.1.1
 */
public record CreateRawMaterialOriginRequest(
        @NotNull(message = "{validation.main.origin.id.required}") UUID mainOriginId,
        @DecimalMin(value = "0.0001", message = "{validation.percentage.min}") @DecimalMax(value = "100.0000",
                message = "{validation.percentage.max}") BigDecimal percentage,
        @NotNull(message = "{validation.display.order.required}") Integer displayOrder) {
}
