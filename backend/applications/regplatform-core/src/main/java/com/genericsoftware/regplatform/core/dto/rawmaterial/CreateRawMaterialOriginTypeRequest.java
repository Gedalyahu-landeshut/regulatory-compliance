package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for creating a RawMaterialOriginType entry.
 *
 * <p>
 * The raw material ID is provided as a path variable in the request URL.
 *
 * @param originTypeId the UUID of the origin type
 * @param percentage the optional percentage contribution (0.0001 to 100.0000, stored as NUMERIC(7,4) up to 4 decimal
 * places)
 * @param displayOrder the display order for UI rendering
 * @since 4.2.0
 */
public record CreateRawMaterialOriginTypeRequest(
        @NotNull(message = "{validation.origin.type.id.required}") UUID originTypeId,
        @DecimalMin(value = "0.0001", message = "{validation.percentage.min}") @DecimalMax(value = "100.0000",
                message = "{validation.percentage.max}") BigDecimal percentage,
        @NotNull(message = "{validation.display.order.required}") Integer displayOrder) {
}
