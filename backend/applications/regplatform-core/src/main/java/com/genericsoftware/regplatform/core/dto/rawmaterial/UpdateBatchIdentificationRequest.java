package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Request DTO for the batch identification-update endpoint (MP-604 §7), {@code PATCH /v1/batches/{id}/identification}.
 *
 * <p>
 * Covers supplier lot no., internal lot no., supplier, and receipt date. {@code siteId} is deliberately absent: a batch
 * is scoped to one site permanently and site is never editable after creation.
 *
 * <p>
 * As with {@link CreateBatchRequest}, a blank/omitted {@code internalLotNo} is defaulted server-side to {@code
 * supplierLotNo}.
 *
 * @since 1.0
 */
public record UpdateBatchIdentificationRequest(
        @NotBlank(message = "{validation.batch.supplier.lot.no.required}") @Size(max = 100,
                message = "{validation.batch.supplier.lot.no.size}") String supplierLotNo,
        @Size(max = 100, message = "{validation.batch.internal.lot.no.size}") String internalLotNo,
        @NotNull(message = "{validation.batch.supplier.id.required}") UUID supplierId,
        @NotNull(message = "{validation.batch.receipt.date.required}") LocalDate receiptDate) {
}
