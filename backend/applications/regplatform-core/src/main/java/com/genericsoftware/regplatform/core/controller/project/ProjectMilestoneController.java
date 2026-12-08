package com.genericsoftware.regplatform.core.controller.project;

import com.genericsoftware.regplatform.core.dto.project.ApplyMilestoneTemplateRequest;
import com.genericsoftware.regplatform.core.dto.project.CreateProjectMilestoneRequest;
import com.genericsoftware.regplatform.core.dto.project.CreateProjectMilestoneResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectMilestoneResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectResponse;
import com.genericsoftware.regplatform.core.dto.project.ReorderMilestonesRequest;
import com.genericsoftware.regplatform.core.dto.project.UpdateProjectMilestoneRequest;
import com.genericsoftware.regplatform.core.service.project.ProjectMilestoneService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST controller for a Project's milestone sub-resource (the milestone table on the Project detail page).
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/projects/{projectId}/milestones")
@RequiredArgsConstructor
public class ProjectMilestoneController {

    private final ProjectMilestoneService service;

    /**
     * Appends a milestone to the project's milestone table.
     *
     * @param projectId the project ID
     * @param request the create request
     * @return 201 Created with the milestone, flagged if its label was newly created in the shared library
     */
    @PostMapping
    public ResponseEntity<CreateProjectMilestoneResponse> addMilestone(@PathVariable UUID projectId,
            @Valid @RequestBody CreateProjectMilestoneRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addMilestone(projectId, request));
    }

    /**
     * Updates a single milestone's fields.
     *
     * @param projectId the project ID
     * @param milestoneId the milestone ID
     * @param request the update request
     * @return 200 OK with the updated milestone
     */
    @PatchMapping("/{milestoneId}")
    public ResponseEntity<ProjectMilestoneResponse> updateMilestone(@PathVariable UUID projectId,
            @PathVariable UUID milestoneId, @Valid @RequestBody UpdateProjectMilestoneRequest request) {
        return ResponseEntity.ok(service.updateMilestone(projectId, milestoneId, request));
    }

    /**
     * Deletes a single milestone.
     *
     * @param projectId the project ID
     * @param milestoneId the milestone ID
     * @return 204 No Content
     */
    @DeleteMapping("/{milestoneId}")
    public ResponseEntity<Void> deleteMilestone(@PathVariable UUID projectId, @PathVariable UUID milestoneId) {
        service.deleteMilestone(projectId, milestoneId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Reorders the project's milestones.
     *
     * @param projectId the project ID
     * @param request the reorder request
     * @return 200 OK with the full project reflecting the new order
     */
    @PostMapping("/reorder")
    public ResponseEntity<ProjectResponse> reorder(@PathVariable UUID projectId,
            @Valid @RequestBody ReorderMilestonesRequest request) {
        return ResponseEntity.ok(service.reorderMilestones(projectId, request));
    }

    /**
     * Applies a milestone template to the project, replacing its existing milestones.
     *
     * @param projectId the project ID
     * @param request the apply-template request
     * @return 200 OK with the full project reflecting the applied template
     */
    @PostMapping("/apply-template")
    public ResponseEntity<ProjectResponse> applyTemplate(@PathVariable UUID projectId,
            @Valid @RequestBody ApplyMilestoneTemplateRequest request) {
        return ResponseEntity.ok(service.applyTemplate(projectId, request));
    }
}
