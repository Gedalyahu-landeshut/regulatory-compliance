package com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.packaging;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for adding a packaging to a price offer.
 *
 * @param packagingTypeId the packaging type reference ID (must be active)
 * @param packSize pack size value — also used as the MOQ (must be positive)
 * @param packSizeUnitId unit entity identifier for the pack size (e.g. kg unit ID)
 * @since 1.0
 */
public record PackagingCreateRequest(@NotNull(message = "{validation.packaging.type.required}") UUID packagingTypeId,

        @NotNull(message = "{validation.packaging.pack.size.required}") @Positive(
                message = "{validation.packaging.pack.size.positive}") BigDecimal packSize,

        @NotNull(message = "{validation.packaging.pack.size.unit.required}") UUID packSizeUnitId) {
}
