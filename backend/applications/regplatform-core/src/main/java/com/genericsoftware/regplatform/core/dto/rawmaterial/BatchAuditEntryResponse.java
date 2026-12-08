package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for a single entry in a batch's audit trail (MP-604 §7).
 *
 * <p>
 * {@code description} is fully pre-rendered by the service at write time (e.g. "Status changed from Quarantine to
 * Released") — the client never resolves ids itself. {@code userId} is {@code null} for entries written by the
 * scheduled expiry job.
 *
 * @since 1.0
 */
public record BatchAuditEntryResponse(UUID id, UUID batchId, String eventTypeCode, String eventTypeLabel,
        ZonedDateTime eventDate, String userId, String description) {
}
