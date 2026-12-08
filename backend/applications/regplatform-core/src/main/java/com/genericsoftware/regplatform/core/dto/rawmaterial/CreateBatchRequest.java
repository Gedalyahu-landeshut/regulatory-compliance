package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Request DTO for creating a {@link com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatch} (MP-604).
 *
 * <p>
 * {@code internalLotNo} is optional: when omitted or blank, the service defaults it to {@code supplierLotNo}
 * server-side (MP-604 §8.2) — the client is never relied on to apply this default.
 *
 * <p>
 * {@code statusId} must resolve to a standard {@code QUARANTINE} or {@code RELEASED} batch status; the system-managed
 * {@code EXPIRED} status (and any other {@code system}-flagged status) is rejected by the service, since only the
 * scheduled expiry job may assign it. {@code REJECTED} is likewise not offered at creation per the ticket — it is
 * reached only through the dedicated status-change endpoint.
 *
 * <p>
 * {@code expirationDate} is nullable and, when {@code null}, is treated as "no expiration date, on purpose": the
 * frontend's own "No expiration date" checkbox already gates the case of a user forgetting to fill it in, so by the
 * time this DTO is populated {@code null} always means a deliberate opt-out, never an omission.
 *
 * <p>
 * {@code unitId} references the admin-managed {@code unit} reference table (kg/g/L/mL/lb/oz/gallon-style quantity
 * units) rather than a free string. It carries no {@code @NotNull} here because the field itself is optionally
 * populated at creation — MP-604 §5.2's "required if a quantity is set" rule is a cross-field rule the service
 * enforces, not a shape the DTO alone can express.
 *
 * @since 1.0
 */
public record CreateBatchRequest(@NotNull(message = "{validation.batch.site.id.required}") UUID siteId,
        @NotNull(message = "{validation.batch.supplier.id.required}") UUID supplierId,
        @NotNull(message = "{validation.batch.status.id.required}") UUID statusId,
        @NotBlank(message = "{validation.batch.supplier.lot.no.required}") @Size(max = 100,
                message = "{validation.batch.supplier.lot.no.size}") String supplierLotNo,
        @Size(max = 100, message = "{validation.batch.internal.lot.no.size}") String internalLotNo,
        @DecimalMin(value = "0", message = "{validation.batch.qty.initial.non.negative}") BigDecimal qtyInitial,
        UUID unitId, @NotNull(message = "{validation.batch.receipt.date.required}") LocalDate receiptDate,
        LocalDate expirationDate, LocalDate retestDate,
        @Size(max = 2000, message = "{validation.batch.notes.size}") String notes) {
}
