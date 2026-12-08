package com.genericsoftware.regplatform.core.dto.project;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Request DTO for changing a Project's status.
 *
 * <p>
 * {@code reason} is required (validated in the service layer, not here, since the requirement is conditional on the
 * target status name) when transitioning to "On Hold" or "Cancelled" - mirrored server-side even though the frontend
 * also validates it, as defense in depth.
 *
 * @param statusId the target project status
 * @param reason the reason for the change, required for On Hold/Cancelled transitions
 * @since 1.0
 */
public record ChangeProjectStatusRequest(@NotNull(message = "{validation.project.status.id.required}") UUID statusId,
        String reason) {
}
