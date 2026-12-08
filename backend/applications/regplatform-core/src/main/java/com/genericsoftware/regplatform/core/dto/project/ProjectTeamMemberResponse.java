package com.genericsoftware.regplatform.core.dto.project;

import java.util.UUID;

/**
 * Response DTO for a single team member assignment within a Project.
 *
 * @since 1.0
 */
public record ProjectTeamMemberResponse(UUID teamMemberId, String username, String displayName, String initials,
        String role) {
}
