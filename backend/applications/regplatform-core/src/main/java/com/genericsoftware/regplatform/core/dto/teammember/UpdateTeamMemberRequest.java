package com.genericsoftware.regplatform.core.dto.teammember;

import jakarta.validation.constraints.Email;

import java.util.Optional;

/**
 * Request DTO for updating a TeamMember (partial update support).
 *
 * @param username the Keycloak username
 * @param displayName the display name
 * @param initials the display initials
 * @param email the Keycloak email
 * @param active whether the team member is active
 * @since 1.0
 */
public record UpdateTeamMemberRequest(Optional<String> username, Optional<String> displayName,
        Optional<String> initials, Optional<@Email String> email, Optional<Boolean> active) {
}
