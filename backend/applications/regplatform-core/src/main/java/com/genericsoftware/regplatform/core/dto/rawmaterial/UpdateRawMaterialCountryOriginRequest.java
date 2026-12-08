package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Request DTO for updating an existing RawMaterialCountryOrigin.
 *
 * <p>
 * All fields are optional to support partial updates. Validation of field content (when present) is performed in the
 * service layer to avoid conflicts with Optional type constraints.
 *
 * @param countryCode the ISO country code (optional, must not be blank when provided)
 * @param percentage the percentage contribution (optional, 0.01 to 100.00 when provided)
 * @param displayOrder the display order (optional)
 * @since 4.1.1
 */
public record UpdateRawMaterialCountryOriginRequest(Optional<String> countryCode, Optional<BigDecimal> percentage,
        Optional<Integer> displayOrder) {
}
