package com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.bracket;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Request DTO for partially updating a price bracket.
 *
 * <p>
 * {@code qtyFrom} is read-only and cannot be changed. Only {@code qtyTo} and {@code price} are updatable.
 *
 * <p>
 * If {@code qtyTo} changes: the service validates that the new value is a multiple of the packaging's pack size, is
 * greater than {@code qtyFrom}, and equals the {@code qtyFrom} of the next bracket (if one exists).
 *
 * @param qtyTo new upper bound (Optional.empty() preserves existing; Optional.of(null) clears it)
 * @param price new unit price (must be positive if provided)
 * @since 1.0
 */
public record BracketUpdateRequest(Optional<BigDecimal> qtyTo, Optional<BigDecimal> price) {
}
