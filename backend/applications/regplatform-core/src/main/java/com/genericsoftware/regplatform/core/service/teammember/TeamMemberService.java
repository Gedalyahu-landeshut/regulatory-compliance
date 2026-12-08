package com.genericsoftware.regplatform.core.service.teammember;

import com.genericsoftware.regplatform.core.domain.teammember.TeamMember;
import com.genericsoftware.regplatform.core.dto.teammember.CreateTeamMemberRequest;
import com.genericsoftware.regplatform.core.dto.teammember.TeamMemberResponse;
import com.genericsoftware.regplatform.core.dto.teammember.UpdateTeamMemberRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.teammember.TeamMemberMapper;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.teammember.TeamMemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing team members.
 *
 * <p>
 * TeamMember rows are usually created lazily the first time a Keycloak username is assigned to a Project team, so that
 * the project-team join table has a stable id to reference. The admin console additionally exposes full CRUD
 * ({@link #create}, {@link #update}, {@link #delete}) so an admin can pre-provision someone with a real name/email
 * ahead of their first login, correct a typo'd username, or remove someone no longer with the company.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class TeamMemberService {

    private final TeamMemberRepository repository;
    private final ProjectRepository projectRepository;

    /**
     * Creates a team member from the admin console (pre-provisioning ahead of a person's first login).
     *
     * @param request the create request
     * @return the created team member response
     * @throws DuplicateResourceException if the username or email is already in use
     */
    public TeamMemberResponse create(CreateTeamMemberRequest request) {
        log.info("Creating new team member: {}", request.username());

        if (repository.existsByUsernameIgnoreCase(request.username())) {
            log.warn("Team member with username already exists: {}", request.username());
            throw new DuplicateResourceException("exception.team.member.username.already.exists", request.username());
        }
        if (request.email() != null && !request.email().isBlank()
                && repository.findByEmailIgnoreCase(request.email()).isPresent()) {
            log.warn("Team member with email already exists: {}", request.email());
            throw new DuplicateResourceException("exception.team.member.email.already.exists", request.email());
        }

        TeamMember saved = repository.save(TeamMemberMapper.toEntity(request));
        log.info("Team member created with ID: {}", saved.getId());
        return TeamMemberMapper.toResponse(saved);
    }

    /**
     * Finds an active team member by id, or an inactive one if it exists.
     *
     * @param id the team member id
     * @return the team member response
     * @throws ResourceNotFoundException if no team member exists with the given id
     */
    @Transactional(readOnly = true)
    public TeamMemberResponse findById(UUID id) {
        TeamMember entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Team member not found with ID: {}", id);
            return new ResourceNotFoundException("exception.team.member.not.found.by.id", id);
        });
        return TeamMemberMapper.toResponse(entity);
    }

    /**
     * Lists team members, optionally filtered by active status.
     *
     * @param active if present, filters to team members with this active status
     * @return the matching team member responses
     */
    @Transactional(readOnly = true)
    public List<TeamMemberResponse> list(Boolean active) {
        List<TeamMember> entities = active == null ? repository.findAll() : repository.findByActive(active);
        return TeamMemberMapper.toResponseList(entities);
    }

    /**
     * Finds an existing team member by username, or creates one on the fly.
     *
     * <p>
     * The display name and initials are derived from the username, since no Keycloak profile lookup is available at
     * this layer. This mirrors the frontend mock, which treats "any active user" as assignable without a separate
     * provisioning step.
     *
     * @param username the Keycloak username
     * @return the resolved team member entity (persisted)
     */
    public TeamMember findOrCreateByUsername(String username) {
        return findOrCreateByUsernameAndEmail(username, null);
    }

    /**
     * Finds an existing team member by email (falling back to username for rows created before the email claim was
     * captured), or creates one on the fly.
     *
     * <p>
     * Email is the stable identity used to match the authenticated Keycloak user to a team member (e.g. for "My Work"
     * project scoping): a person keeps the same email across username changes. A legacy row found by username with no
     * email on file is backfilled with the given email so future lookups can match on it directly.
     *
     * @param username the Keycloak {@code preferred_username} claim
     * @param email the Keycloak {@code email} claim, nullable
     * @return the resolved team member entity (persisted)
     */
    public TeamMember findOrCreateByUsernameAndEmail(String username, String email) {
        if (email != null && !email.isBlank()) {
            Optional<TeamMember> byEmail = repository.findByEmailIgnoreCase(email);
            if (byEmail.isPresent()) {
                return byEmail.get();
            }
        }

        Optional<TeamMember> byUsername = repository.findByUsernameIgnoreCase(username);
        if (byUsername.isPresent()) {
            TeamMember existing = byUsername.get();
            if (email != null && !email.isBlank() && existing.getEmail() == null) {
                log.info("Backfilling email for team member: {}", username);
                existing.setEmail(email);
                return repository.save(existing);
            }
            return existing;
        }

        log.info("Creating new team member for username: {}", username);
        TeamMember created = TeamMember.builder().username(username).email(email)
                .displayName(deriveDisplayName(username)).initials(deriveInitials(username)).build();
        return repository.save(created);
    }

    /**
     * Updates a team member's display name, email, and/or active status.
     *
     * @param id the team member id
     * @param request the partial update request
     * @return the updated team member response
     * @throws ResourceNotFoundException if no team member exists with the given id
     * @throws DuplicateResourceException if the email is already used by another team member
     */
    public TeamMemberResponse update(UUID id, UpdateTeamMemberRequest request) {
        log.info("Updating team member with ID: {}", id);

        TeamMember entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Team member not found with ID: {}", id);
            return new ResourceNotFoundException("exception.team.member.not.found.by.id", id);
        });

        request.username().ifPresent(username -> {
            if (repository.existsByUsernameIgnoreCaseAndIdNot(username, id)) {
                log.warn("Team member with username already exists: {}", username);
                throw new DuplicateResourceException("exception.team.member.username.already.exists", username);
            }
        });
        request.email().ifPresent(email -> {
            if (repository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
                log.warn("Team member with email already exists: {}", email);
                throw new DuplicateResourceException("exception.team.member.email.already.exists", email);
            }
        });

        TeamMemberMapper.updateEntity(request, entity);
        TeamMember updated = repository.save(entity);
        log.info("Team member updated with ID: {}", id);
        return TeamMemberMapper.toResponse(updated);
    }

    /**
     * Deletes a team member, blocked if they are currently assigned to any project's team.
     *
     * @param id the team member id
     * @throws ResourceNotFoundException if no team member exists with the given id
     * @throws ResourceInUseException if the team member is assigned to at least one project
     */
    public void delete(UUID id) {
        log.info("Deleting team member with ID: {}", id);

        TeamMember entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Team member not found with ID: {}", id);
            return new ResourceNotFoundException("exception.team.member.not.found.by.id", id);
        });

        long projectCount = projectRepository.countByTeamMember_Id(id);
        if (projectCount > 0) {
            log.warn("Team member '{}' is in use and cannot be deleted", entity.getUsername());
            throw new ResourceInUseException("exception.team.member.in.use", entity.getDisplayName(), projectCount);
        }

        repository.deleteById(id);
        log.info("Team member deleted with ID: {}", id);
    }

    /**
     * Resolves team member entities for a set of ids, validating that every id exists.
     *
     * @param ids the team member ids
     * @return the resolved entities
     * @throws ResourceNotFoundException if any id does not correspond to an existing team member
     */
    @Transactional(readOnly = true)
    public List<TeamMember> resolveByIds(List<UUID> ids) {
        List<TeamMember> found = repository.findByIdIn(ids);
        if (found.size() != ids.size()) {
            UUID missingId = ids.stream().filter(id -> found.stream().noneMatch(tm -> tm.getId().equals(id)))
                    .findFirst().orElseThrow();
            log.warn("Team member not found with ID: {}", missingId);
            throw new ResourceNotFoundException("exception.team.member.not.found.by.id", missingId);
        }
        return found;
    }

    private String deriveDisplayName(String username) {
        String[] parts = username.replace('.', ' ').replace('_', ' ').split("\\s+");
        StringBuilder displayName = new StringBuilder();
        for (String part : parts) {
            if (part.isBlank()) {
                continue;
            }
            if (!displayName.isEmpty()) {
                displayName.append(' ');
            }
            displayName.append(Character.toUpperCase(part.charAt(0)))
                    .append(part.substring(1).toLowerCase(Locale.ROOT));
        }
        return displayName.isEmpty() ? username : displayName.toString();
    }

    private String deriveInitials(String username) {
        String displayName = deriveDisplayName(username);
        String initials = Arrays.stream(displayName.split("\\s+")).filter(part -> !part.isBlank())
                .map(part -> String.valueOf(Character.toUpperCase(part.charAt(0)))).reduce("", String::concat);
        return initials.isBlank() ? username.substring(0, Math.min(2, username.length())).toUpperCase(Locale.ROOT)
                : initials;
    }
}
