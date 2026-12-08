package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for updating an existing RawMaterialOriginType.
 *
 * <p>
 * All fields are optional to support partial updates. Validation of originTypeId (not null) and percentage range
 * (0.01-100.00) is performed in the service layer since Jakarta Validation doesn't support validators for Optional
 * wrapper types.
 *
 * @param originTypeId the UUID of the origin type (optional, not null when provided)
 * @param percentage the percentage contribution (optional, 0.01 to 100.00 when provided)
 * @param displayOrder the display order (optional)
 * @since 4.2.0
 */
public record UpdateRawMaterialOriginTypeRequest(Optional<UUID> originTypeId, Optional<BigDecimal> percentage,
        Optional<Integer> displayOrder) {
}
