package com.genericsoftware.regplatform.core.dto.project;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for a single ProjectStatusHistory entry.
 *
 * @since 1.0
 */
public record ProjectStatusHistoryResponse(UUID id, UUID fromStatusId, String fromStatusName, UUID toStatusId,
        String toStatusName, String reason, ZonedDateTime changedAt, String changedBy) {
}
