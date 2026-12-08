package com.genericsoftware.regplatform.core.mapper.teammember;

import com.genericsoftware.regplatform.core.domain.teammember.TeamMember;
import com.genericsoftware.regplatform.core.dto.teammember.CreateTeamMemberRequest;
import com.genericsoftware.regplatform.core.dto.teammember.TeamMemberResponse;
import com.genericsoftware.regplatform.core.dto.teammember.UpdateTeamMemberRequest;

import java.util.List;

/**
 * Static utility mapper for TeamMember entity.
 *
 * @since 1.0
 */
public final class TeamMemberMapper {

    private TeamMemberMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateTeamMemberRequest to a new TeamMember entity.
     *
     * @param request the create request
     * @return the new (unsaved) entity
     */
    public static TeamMember toEntity(CreateTeamMemberRequest request) {
        return TeamMember.builder().username(request.username()).displayName(request.displayName())
                .initials(request.initials()).email(request.email()).build();
    }

    /**
     * Converts a TeamMember entity to a TeamMemberResponse.
     *
     * @param entity the entity
     * @return the response DTO
     */
    public static TeamMemberResponse toResponse(TeamMember entity) {
        return new TeamMemberResponse(entity.getId(), entity.getUsername(), entity.getEmail(), entity.getDisplayName(),
                entity.getInitials(), entity.getActive(), entity.getCreatedDate(), entity.getModifiedDate(),
                entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of TeamMember entities to a list of responses.
     *
     * @param entities the entities
     * @return list of response DTOs
     */
    public static List<TeamMemberResponse> toResponseList(List<TeamMember> entities) {
        return entities.stream().map(TeamMemberMapper::toResponse).toList();
    }

    /**
     * Applies a partial update request onto an existing entity.
     *
     * @param request the update request
     * @param entity the entity to mutate
     */
    public static void updateEntity(UpdateTeamMemberRequest request, TeamMember entity) {
        request.username().ifPresent(entity::setUsername);
        request.displayName().ifPresent(entity::setDisplayName);
        request.initials().ifPresent(entity::setInitials);
        request.email().ifPresent(entity::setEmail);
        request.active().ifPresent(entity::setActive);
    }
}
