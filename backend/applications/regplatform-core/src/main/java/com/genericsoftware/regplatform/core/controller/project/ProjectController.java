package com.genericsoftware.regplatform.core.controller.project;

import com.genericsoftware.regplatform.core.dto.project.ChangeProjectStatusRequest;
import com.genericsoftware.regplatform.core.dto.project.CreateProjectRequest;
import com.genericsoftware.regplatform.core.dto.project.ProjectCodeSuggestionResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectSearchCriteria;
import com.genericsoftware.regplatform.core.dto.project.ProjectSearchResponse;
import com.genericsoftware.regplatform.core.dto.project.UpdateProjectRequest;
import com.genericsoftware.regplatform.core.service.project.ProjectCodeService;
import com.genericsoftware.regplatform.core.service.project.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * REST controller for Project management - the top-level entity in the Formulation hierarchy.
 *
 * <p>
 * Search/filter endpoints (All Projects, My Work) and milestone/status sub-resource endpoints are added to this
 * controller incrementally as later slices of the Formulation Projects module.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final ProjectCodeService projectCodeService;

    /**
     * Suggests a new, currently-unused Project Code, optionally driven by a selected product type's galenic code
     * suffix. Pure read - does not reserve the code.
     *
     * @param formulationProductTypeId the selected product type, nullable
     * @return 200 OK with the suggested code
     */
    @GetMapping("/suggest-code")
    public ResponseEntity<ProjectCodeSuggestionResponse> suggestCode(
            @RequestParam(required = false) UUID formulationProductTypeId) {
        return ResponseEntity.ok(projectCodeService.suggestCode(formulationProductTypeId));
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> create(@Valid @RequestBody CreateProjectRequest request) {
        ProjectResponse response = projectService.create(request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(projectService.findById(id));
    }

    /**
     * Searches projects with filters, backing the All Projects grid.
     *
     * @param search free-text search matched against project name and code, nullable
     * @param statusIds filter by one or more project status IDs, nullable
     * @param brandId filter by brand, nullable
     * @param teamMemberId filter by an assigned team member, nullable
     * @param subcontractorId filter by subcontractor company, nullable
     * @param labId filter by lab, nullable
     * @param formulationProductTypeId filter by product type, nullable
     * @param launchDateFrom inclusive lower bound on target launch date, nullable
     * @param launchDateTo inclusive upper bound on target launch date, nullable
     * @param pageable pagination parameters
     * @return 200 OK with the matching project summaries and active count
     */
    @GetMapping("/search")
    public ResponseEntity<ProjectSearchResponse> search(@RequestParam(required = false) String search,
            @RequestParam(required = false) Set<UUID> statusIds, @RequestParam(required = false) UUID brandId,
            @RequestParam(required = false) UUID teamMemberId, @RequestParam(required = false) UUID subcontractorId,
            @RequestParam(required = false) UUID labId, @RequestParam(required = false) UUID formulationProductTypeId,
            @RequestParam(required = false) LocalDate launchDateFrom,
            @RequestParam(required = false) LocalDate launchDateTo,
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        ProjectSearchCriteria criteria = buildSearchCriteria(search, statusIds, brandId, teamMemberId, subcontractorId,
                labId, formulationProductTypeId, launchDateFrom, launchDateTo);
        return ResponseEntity.ok(projectService.search(criteria, pageable));
    }

    private ProjectSearchCriteria buildSearchCriteria(String search, Set<UUID> statusIds, UUID brandId,
            UUID teamMemberId, UUID subcontractorId, UUID labId, UUID formulationProductTypeId,
            LocalDate launchDateFrom, LocalDate launchDateTo) {
        return new ProjectSearchCriteria(Optional.ofNullable(search),
                statusIds == null || statusIds.isEmpty() ? Optional.empty() : Optional.of(statusIds),
                Optional.ofNullable(brandId), Optional.ofNullable(teamMemberId), Optional.ofNullable(subcontractorId),
                Optional.ofNullable(labId), Optional.ofNullable(formulationProductTypeId),
                Optional.ofNullable(launchDateFrom), Optional.ofNullable(launchDateTo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateProjectRequest request) {
        return ResponseEntity.ok(projectService.update(id, request));
    }

    /**
     * Deletes a project, its variants, its attachments and their stored files. Answers 409 when a variant of the
     * project still has a formula.
     *
     * @param id the project ID
     * @return 204 No Content
     * @throws IOException if a stored attachment file cannot be deleted
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) throws IOException {
        projectService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Changes a project's status, appending a status history entry. A reason is required when transitioning to "On
     * Hold" or "Cancelled".
     *
     * @param id the project ID
     * @param request the status change request
     * @return 200 OK with the updated project
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<ProjectResponse> changeStatus(@PathVariable UUID id,
            @Valid @RequestBody ChangeProjectStatusRequest request) {
        return ResponseEntity.ok(projectService.changeStatus(id, request));
    }
}
