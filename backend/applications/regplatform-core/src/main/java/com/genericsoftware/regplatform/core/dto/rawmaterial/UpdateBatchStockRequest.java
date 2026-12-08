package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Request DTO for the batch stock-update endpoint (MP-604 §6.3), {@code PATCH /v1/batches/{id}/stock}.
 *
 * <p>
 * This is a full replacement of the stock-related fields, not a partial update: the mock's {@code
 * updateBatchStock} contract (which this mirrors) always sends the complete stock panel (quantity, unit, expiration,
 * retest) on every save, so plain nullable fields are used rather than {@code Optional<T>} wrappers. The service
 * applies the §6.3 baseline rule: the first time {@code qtyAvailable} is recorded for a batch whose {@code qtyInitial}
 * is {@code null} or zero, {@code qtyAvailable} also becomes the new {@code qtyInitial}; once a positive initial
 * quantity is set, later calls only change {@code qtyAvailable}.
 *
 * <p>
 * {@code expirationDate} follows the same "{@code null} is a deliberate no-expiration-date" contract as
 * {@link CreateBatchRequest}.
 *
 * <p>
 * {@code unitId} references the admin-managed {@code unit} reference table, matching {@link CreateBatchRequest}'s
 * {@code unitId}. It carries no {@code @NotNull}: MP-604 §5.2's "required if a quantity is set" rule is enforced by the
 * service, which has the cross-field context (the accompanying {@code qtyAvailable}) that the DTO alone lacks.
 *
 * @since 1.0
 */
public record UpdateBatchStockRequest(
        @DecimalMin(value = "0", message = "{validation.batch.qty.available.non.negative}") BigDecimal qtyAvailable,
        UUID unitId, LocalDate expirationDate, LocalDate retestDate) {
}
