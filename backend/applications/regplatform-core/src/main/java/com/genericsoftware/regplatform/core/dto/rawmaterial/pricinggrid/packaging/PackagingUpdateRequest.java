package com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.packaging;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for partially updating a packaging.
 *
 * <p>
 * All fields are wrapped in {@link Optional} — only present fields are applied to the entity.
 *
 * <p>
 * If {@code packSize} changes, the service re-validates all existing brackets to ensure their qty boundaries remain
 * multiples of the new pack size. A 400 error is returned if any bracket would become invalid.
 *
 * @param packagingTypeId the packaging type reference ID
 * @param packSize new pack size value (must be positive if provided)
 * @param packSizeUnitId unit entity identifier for the pack size
 * @since 1.0
 */
public record PackagingUpdateRequest(Optional<UUID> packagingTypeId, Optional<BigDecimal> packSize,
        Optional<UUID> packSizeUnitId) {
}
