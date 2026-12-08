package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Request DTO for the batch status-change endpoint (MP-604 §7), {@code PATCH /v1/batches/{id}/status}.
 *
 * <p>
 * {@code statusId} must resolve to a batch status whose {@code system} flag is {@code false}: the {@code EXPIRED}
 * status may only ever be assigned by the scheduled expiry job, never through this manual endpoint. The service rejects
 * such a request with a {@code BusinessRuleException} rather than allowing a user to fake a system-driven transition.
 *
 * @since 1.0
 */
public record ChangeBatchStatusRequest(@NotNull(message = "{validation.batch.status.id.required}") UUID statusId) {
}
