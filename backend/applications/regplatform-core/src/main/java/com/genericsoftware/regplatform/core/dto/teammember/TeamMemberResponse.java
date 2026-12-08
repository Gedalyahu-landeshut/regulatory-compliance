package com.genericsoftware.regplatform.core.dto.teammember;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for TeamMember.
 *
 * @param id the unique identifier
 * @param username the Keycloak username
 * @param email the Keycloak email, nullable for team members created before this claim was captured
 * @param displayName the display name
 * @param initials the display initials
 * @param active whether the team member is active
 * @param createdDate when the team member was created
 * @param modifiedDate when the team member was last modified
 * @param createdBy the user who created the team member
 * @param modifiedBy the user who last modified the team member
 * @since 1.0
 */
public record TeamMemberResponse(UUID id, String username, String email, String displayName, String initials,
        Boolean active, ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
