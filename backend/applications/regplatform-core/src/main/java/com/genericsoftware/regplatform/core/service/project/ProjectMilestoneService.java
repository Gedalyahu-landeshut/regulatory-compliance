package com.genericsoftware.regplatform.core.service.project;

import com.genericsoftware.regplatform.core.domain.milestonetemplate.MilestoneTemplate;
import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.project.ProjectMilestone;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.MilestoneStatus;
import com.genericsoftware.regplatform.core.dto.project.ApplyMilestoneTemplateRequest;
import com.genericsoftware.regplatform.core.dto.project.CreateProjectMilestoneRequest;
import com.genericsoftware.regplatform.core.dto.project.CreateProjectMilestoneResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectMilestoneResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectResponse;
import com.genericsoftware.regplatform.core.dto.project.ReorderMilestonesRequest;
import com.genericsoftware.regplatform.core.dto.project.UpdateProjectMilestoneRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.project.ProjectMapper;
import com.genericsoftware.regplatform.core.repository.milestonetemplate.MilestoneTemplateRepository;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.MilestoneStatusRepository;
import com.genericsoftware.regplatform.core.service.milestonelabel.MilestoneLabelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing a Project's milestone sub-resource (the milestone table on the Project detail page).
 *
 * <p>
 * Milestone labels are resolved via {@link MilestoneLabelService#findOrCreateEntity}, the same autocomplete-with-
 * create semantics used by the milestone template editor - typing a new label creates it in the shared library and the
 * response flags this so the controller can surface "New label added to the library."
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ProjectMilestoneService {

    private static final String DEFAULT_MILESTONE_STATUS_NAME = "Pending";

    private final ProjectRepository projectRepository;
    private final MilestoneLabelService milestoneLabelService;
    private final MilestoneTemplateRepository milestoneTemplateRepository;
    private final MilestoneStatusRepository milestoneStatusRepository;

    /**
     * Appends a milestone to a project's milestone table.
     *
     * @param projectId the project ID
     * @param request the create request
     * @return the created milestone, flagged if its label was newly created in the shared library
     * @throws ResourceNotFoundException if the project does not exist
     */
    public CreateProjectMilestoneResponse addMilestone(UUID projectId, CreateProjectMilestoneRequest request) {
        log.info("Adding milestone to project {}: {}", projectId, request.label());

        Project project = getProjectById(projectId);
        boolean labelExistedBefore = milestoneLabelService.search(request.label(), false).stream()
                .anyMatch(label -> label.name().equalsIgnoreCase(request.label()));
        milestoneLabelService.findOrCreateEntity(request.label());

        int nextSortOrder = project.getMilestones().size();
        ProjectMilestone milestone = ProjectMilestone.builder().project(project).label(request.label())
                .targetDate(request.targetDate()).milestoneStatus(resolveDefaultMilestoneStatus())
                .notes(request.notes()).sortOrder(nextSortOrder).build();
        project.getMilestones().add(milestone);

        projectRepository.save(project);
        log.info("Milestone added to project {}", projectId);

        ProjectMilestone saved = project.getMilestones().get(project.getMilestones().size() - 1);
        return new CreateProjectMilestoneResponse(ProjectMapper.toMilestoneResponse(saved), !labelExistedBefore);
    }

    /**
     * Updates a single milestone's fields.
     *
     * @param projectId the project ID
     * @param milestoneId the milestone ID
     * @param request the update request
     * @return the updated milestone
     * @throws ResourceNotFoundException if the project or milestone does not exist
     */
    public ProjectMilestoneResponse updateMilestone(UUID projectId, UUID milestoneId,
            UpdateProjectMilestoneRequest request) {
        log.info("Updating milestone {} on project {}", milestoneId, projectId);

        Project project = getProjectById(projectId);
        ProjectMilestone milestone = getMilestoneById(project, milestoneId);

        request.label().ifPresent(label -> {
            milestoneLabelService.findOrCreateEntity(label);
            milestone.setLabel(label);
        });
        request.targetDate().ifPresent(milestone::setTargetDate);
        request.milestoneStatusId().ifPresent(
                milestoneStatusId -> milestone.setMilestoneStatus(resolveMilestoneStatus(milestoneStatusId)));
        request.notes().ifPresent(milestone::setNotes);

        projectRepository.save(project);
        log.info("Milestone {} updated on project {}", milestoneId, projectId);
        return ProjectMapper.toMilestoneResponse(milestone);
    }

    /**
     * Deletes a single milestone.
     *
     * @param projectId the project ID
     * @param milestoneId the milestone ID
     * @throws ResourceNotFoundException if the project or milestone does not exist
     */
    public void deleteMilestone(UUID projectId, UUID milestoneId) {
        log.info("Deleting milestone {} from project {}", milestoneId, projectId);

        Project project = getProjectById(projectId);
        ProjectMilestone milestone = getMilestoneById(project, milestoneId);
        project.getMilestones().remove(milestone);

        projectRepository.save(project);
        log.info("Milestone {} deleted from project {}", milestoneId, projectId);
    }

    /**
     * Reorders a project's milestones.
     *
     * @param projectId the project ID
     * @param request the reorder request (must contain exactly the project's existing milestone IDs)
     * @return the full project response reflecting the new order
     * @throws ResourceNotFoundException if the project does not exist
     * @throws BusinessRuleException if the given IDs do not exactly match the project's existing milestone IDs
     */
    public ProjectResponse reorderMilestones(UUID projectId, ReorderMilestonesRequest request) {
        log.info("Reordering milestones for project {}", projectId);

        Project project = getProjectById(projectId);
        List<UUID> existingIds = project.getMilestones().stream().map(ProjectMilestone::getId).toList();

        if (existingIds.size() != request.orderedIds().size() || !existingIds.containsAll(request.orderedIds())) {
            log.warn("Reorder request for project {} does not match its existing milestone IDs", projectId);
            throw new BusinessRuleException("exception.project.milestone.reorder.mismatch", projectId);
        }

        for (int i = 0; i < request.orderedIds().size(); i++) {
            UUID milestoneId = request.orderedIds().get(i);
            getMilestoneById(project, milestoneId).setSortOrder(i);
        }

        Project saved = projectRepository.save(project);
        log.info("Milestones reordered for project {}", projectId);
        return ProjectMapper.toResponse(saved, LocalDate.now());
    }

    /**
     * Applies a milestone template to a project, replacing (never merging) its existing milestones.
     *
     * @param projectId the project ID
     * @param request the apply-template request
     * @return the full project response reflecting the applied template
     * @throws ResourceNotFoundException if the project or template does not exist
     */
    public ProjectResponse applyTemplate(UUID projectId, ApplyMilestoneTemplateRequest request) {
        log.info("Applying milestone template {} to project {}", request.templateId(), projectId);

        Project project = getProjectById(projectId);
        MilestoneTemplate template = milestoneTemplateRepository.findById(request.templateId())
                .orElseThrow(() -> new ResourceNotFoundException("exception.milestone.template.not.found.by.id",
                        request.templateId()));

        MilestoneStatus pendingStatus = resolveDefaultMilestoneStatus();
        List<ProjectMilestone> newMilestones = new ArrayList<>();
        template.getSteps().forEach(step -> newMilestones.add(ProjectMilestone.builder().label(step.getLabelName())
                .milestoneStatus(pendingStatus).sortOrder(step.getSortOrder()).build()));

        project.replaceMilestones(newMilestones);
        project.setSourceTemplate(template);

        Project saved = projectRepository.save(project);
        log.info("Milestone template {} applied to project {}", request.templateId(), projectId);
        return ProjectMapper.toResponse(saved, LocalDate.now());
    }

    private MilestoneStatus resolveDefaultMilestoneStatus() {
        return milestoneStatusRepository.findByNameIgnoreCase(DEFAULT_MILESTONE_STATUS_NAME)
                .orElseThrow(() -> new ResourceNotFoundException("exception.milestone.status.not.found.by.id",
                        DEFAULT_MILESTONE_STATUS_NAME));
    }

    private MilestoneStatus resolveMilestoneStatus(UUID milestoneStatusId) {
        return milestoneStatusRepository.findById(milestoneStatusId).orElseThrow(
                () -> new ResourceNotFoundException("exception.milestone.status.not.found.by.id", milestoneStatusId));
    }

    private Project getProjectById(UUID projectId) {
        return projectRepository.findById(projectId).orElseThrow(() -> {
            log.warn("Project not found with ID: {}", projectId);
            return new ResourceNotFoundException("exception.project.not.found.by.id", projectId);
        });
    }

    private ProjectMilestone getMilestoneById(Project project, UUID milestoneId) {
        return project.getMilestones().stream().filter(milestone -> milestone.getId().equals(milestoneId)).findFirst()
                .orElseThrow(() -> {
                    log.warn("Milestone not found with ID: {} on project {}", milestoneId, project.getId());
                    return new ResourceNotFoundException("exception.project.milestone.not.found.by.id", milestoneId);
                });
    }
}
