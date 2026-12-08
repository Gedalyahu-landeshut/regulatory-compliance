package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for BatchStatus reference data (MP-647).
 *
 * @param standard true for the four statuses seeded with the product (Quarantine, Released, Rejected, Expired)
 * @param system true only for the {@code EXPIRED} status, which the scheduled expiry job assigns and which can never be
 * set through the manual status-change endpoint
 * @since 1.0
 */
public record BatchStatusResponse(UUID id, String code, String label, String color, Boolean standard, Boolean system,
        Boolean active, ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
