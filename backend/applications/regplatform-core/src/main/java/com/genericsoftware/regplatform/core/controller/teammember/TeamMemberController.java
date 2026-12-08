package com.genericsoftware.regplatform.core.controller.teammember;

import com.genericsoftware.regplatform.core.dto.teammember.CreateTeamMemberRequest;
import com.genericsoftware.regplatform.core.dto.teammember.TeamMemberResponse;
import com.genericsoftware.regplatform.core.dto.teammember.UpdateTeamMemberRequest;
import com.genericsoftware.regplatform.core.service.teammember.TeamMemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for TeamMember lookup and management.
 *
 * <p>
 * Team members are usually created lazily (e.g. when a Project is created with a team member username), but this
 * controller also exposes a create endpoint for the admin console so an admin can pre-provision someone ahead of their
 * first login.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/team-members")
@RequiredArgsConstructor
public class TeamMemberController {

    private final TeamMemberService teamMemberService;

    /**
     * Creates a team member.
     *
     * @param request the create request
     * @return 201 Created with the created team member response
     */
    @PostMapping
    public ResponseEntity<TeamMemberResponse> create(@Valid @RequestBody CreateTeamMemberRequest request) {
        TeamMemberResponse response = teamMemberService.create(request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Lists team members, optionally filtered by active status.
     *
     * @param active filter by active status, nullable
     * @return 200 OK with the matching team members
     */
    @GetMapping
    public ResponseEntity<List<TeamMemberResponse>> list(@RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(teamMemberService.list(active));
    }

    /**
     * Retrieves a team member by ID.
     *
     * @param id the team member ID
     * @return 200 OK with the team member response
     */
    @GetMapping("/{id}")
    public ResponseEntity<TeamMemberResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(teamMemberService.findById(id));
    }

    /**
     * Updates a team member's display name, email, and/or active status.
     *
     * @param id the team member ID
     * @param request the partial update request
     * @return 200 OK with the updated team member response
     */
    @PutMapping("/{id}")
    public ResponseEntity<TeamMemberResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateTeamMemberRequest request) {
        return ResponseEntity.ok(teamMemberService.update(id, request));
    }

    /**
     * Deletes a team member, blocked if they are currently assigned to any project's team.
     *
     * @param id the team member ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        teamMemberService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
