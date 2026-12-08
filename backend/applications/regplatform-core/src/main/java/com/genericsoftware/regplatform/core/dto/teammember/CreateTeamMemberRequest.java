package com.genericsoftware.regplatform.core.dto.teammember;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a TeamMember from the admin console.
 *
 * <p>
 * This is a separate creation path from the lazy find-or-create used when a Keycloak username is first assigned to a
 * project team - it lets an admin pre-provision someone (e.g. before their first login) so they can be assigned to a
 * project right away.
 *
 * @param username the Keycloak username, must be unique
 * @param displayName the display name
 * @param initials the display initials
 * @param email the Keycloak email, optional (may be filled in on first login if left blank)
 * @since 1.0
 */
public record CreateTeamMemberRequest(
        @NotBlank(message = "{validation.team.member.username.required}") @Size(max = 100,
                message = "{validation.team.member.username.size}") String username,
        @NotBlank(message = "{validation.team.member.display.name.required}") @Size(max = 255,
                message = "{validation.team.member.display.name.size}") String displayName,
        @NotBlank(message = "{validation.team.member.initials.required}") @Size(max = 10,
                message = "{validation.team.member.initials.size}") String initials,
        @Email(message = "{validation.team.member.email.invalid}") @Size(max = 255,
                message = "{validation.team.member.email.size}") String email) {
}
