package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for a {@link com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatch} (MP-604).
 *
 * <p>
 * Site, supplier, status and unit are resolved to id + display fields ({@code siteName}, {@code supplierName},
 * {@code statusLabel}, {@code statusColor}, {@code unitCode}, {@code unitName}) so the frontend never needs a second
 * lookup to render the list or detail panel. {@code unitId}/{@code unitCode}/{@code unitName} are {@code null} together
 * when the batch has no unit recorded.
 *
 * <p>
 * {@code releasedUnderConcession} / {@code concessionReason} (MP-689 AC8) ride on this response rather than on a
 * separate concession read: concession is an attribute of the batch, so the batch list already carries what the
 * <em>Under concession</em> badge needs. They are set together by {@code PATCH /v1/batches/{id}/concession} and cleared
 * together by a status change to anything other than {@code RELEASED} or {@code EXPIRED}; the reason is non-null
 * exactly when the flag is true.
 *
 * @since 1.0
 */
public record BatchResponse(UUID id, UUID rawMaterialId, UUID siteId, String siteName, UUID supplierId,
        String supplierName, UUID statusId, String statusCode, String statusLabel, String statusColor,
        String supplierLotNo, String internalLotNo, BigDecimal qtyInitial, BigDecimal qtyAvailable, UUID unitId,
        String unitCode, String unitName, LocalDate receiptDate, LocalDate expirationDate, LocalDate retestDate,
        String notes, Boolean releasedUnderConcession, String concessionReason, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
