package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Request DTO for adding a raw material to an existing Multisourcing group.
 *
 * <p>
 * The target group carries the whole of the payload: the raw material is the path variable, and the composition
 * identity is re-derived server-side and re-checked against the target. The candidate list is a read and can go stale,
 * so a group that was compatible when it was listed is checked again here.
 *
 * <p>
 * Usage example:
 *
 * <pre>
 * PUT /v1/raw-materials/6b1f.../multisourcing-group
 * {
 *   "groupId": "d4c2..."
 * }
 * </pre>
 *
 * @param groupId the group to join; required. An id naming no group is a 404, an inactive group is refused, and a
 * composition that no longer matches the group's identity is refused
 * @since 1.0
 */
public record JoinMultisourcingGroupRequest(
        @NotNull(message = "{validation.multisourcing.group.id.required}") UUID groupId) {
}
