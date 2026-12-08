package com.genericsoftware.regplatform.core.service.project;

import com.genericsoftware.regplatform.core.domain.milestonetemplate.MilestoneTemplate;
import com.genericsoftware.regplatform.core.domain.milestonetemplate.MilestoneTemplateStep;
import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.project.ProjectMilestone;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.MilestoneStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.ProjectStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.RinseStatus;
import com.genericsoftware.regplatform.core.dto.milestonelabel.MilestoneLabelResponse;
import com.genericsoftware.regplatform.core.dto.project.ApplyMilestoneTemplateRequest;
import com.genericsoftware.regplatform.core.dto.project.CreateProjectMilestoneRequest;
import com.genericsoftware.regplatform.core.dto.project.CreateProjectMilestoneResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectResponse;
import com.genericsoftware.regplatform.core.dto.project.ReorderMilestonesRequest;
import com.genericsoftware.regplatform.core.dto.project.UpdateProjectMilestoneRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.milestonetemplate.MilestoneTemplateRepository;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.MilestoneStatusRepository;
import com.genericsoftware.regplatform.core.service.milestonelabel.MilestoneLabelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProjectMilestoneService Unit Tests")
class ProjectMilestoneServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private MilestoneLabelService milestoneLabelService;

    @Mock
    private MilestoneTemplateRepository milestoneTemplateRepository;

    @Mock
    private MilestoneStatusRepository milestoneStatusRepository;

    @InjectMocks
    private ProjectMilestoneService service;

    private UUID projectId;
    private Project project;
    private MilestoneStatus pendingStatus;

    @BeforeEach
    void setUp() {
        projectId = UUID.randomUUID();
        ProjectStatus inProgress =
                ProjectStatus.builder().id(UUID.randomUUID()).name("In Progress").active(true).build();
        RinseStatus leaveOn = RinseStatus.builder().id(UUID.randomUUID()).name("Leave-on").active(true).build();
        project = Project.builder().id(projectId).name("Acme Mascara").code("PRJ5235MA").rinseStatus(leaveOn)
                .projectStatus(inProgress).build();
        pendingStatus = MilestoneStatus.builder().id(UUID.randomUUID()).name("Pending").active(true).build();
        lenient().when(milestoneStatusRepository.findByNameIgnoreCase("Pending"))
                .thenReturn(Optional.of(pendingStatus));
    }

    @Test
    @DisplayName("addMilestone flags labelNewlyCreated=true when no matching label exists yet")
    void addMilestone_flagsNewLabel_when_noneExists() {
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(milestoneLabelService.search("New Label", false)).thenReturn(List.of());
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CreateProjectMilestoneResponse result =
                service.addMilestone(projectId, new CreateProjectMilestoneRequest("New Label", null, null));

        assertThat(result.labelNewlyCreated()).isTrue();
        assertThat(result.milestone().label()).isEqualTo("New Label");
        assertThat(result.milestone().sortOrder()).isZero();
    }

    @Test
    @DisplayName("addMilestone flags labelNewlyCreated=false when a matching label already exists")
    void addMilestone_flagsExistingLabel_when_matchFound() {
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(milestoneLabelService.search("Brief received", false)).thenReturn(List
                .of(new MilestoneLabelResponse(UUID.randomUUID(), "Brief received", true, null, null, null, null)));
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CreateProjectMilestoneResponse result =
                service.addMilestone(projectId, new CreateProjectMilestoneRequest("Brief received", null, null));

        assertThat(result.labelNewlyCreated()).isFalse();
    }

    @Test
    @DisplayName("addMilestone assigns sequential sort order across multiple additions")
    void addMilestone_assignsSequentialSortOrder() {
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(milestoneLabelService.search(anyString(), eq(false))).thenReturn(List.of());
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.addMilestone(projectId, new CreateProjectMilestoneRequest("Step 1", null, null));
        CreateProjectMilestoneResponse second =
                service.addMilestone(projectId, new CreateProjectMilestoneRequest("Step 2", null, null));

        assertThat(second.milestone().sortOrder()).isEqualTo(1);
    }

    @Test
    @DisplayName("addMilestone throws ResourceNotFoundException when project does not exist")
    void addMilestone_throwsNotFound_when_projectMissing() {
        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.addMilestone(projectId, new CreateProjectMilestoneRequest("x", null, null)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("updateMilestone updates status and notes without touching the label")
    void updateMilestone_updatesStatusAndNotes() {
        ProjectMilestone milestone = ProjectMilestone.builder().id(UUID.randomUUID()).project(project)
                .label("Brief received").milestoneStatus(pendingStatus).sortOrder(0).build();
        project.getMilestones().add(milestone);
        MilestoneStatus doneStatus = MilestoneStatus.builder().id(UUID.randomUUID()).name("Done").active(true).build();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(milestoneStatusRepository.findById(doneStatus.getId())).thenReturn(Optional.of(doneStatus));
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.updateMilestone(projectId, milestone.getId(), new UpdateProjectMilestoneRequest(
                Optional.empty(), Optional.empty(), Optional.of(doneStatus.getId()), Optional.of("Reviewed")));

        assertThat(result.milestoneStatusName()).isEqualTo("Done");
        assertThat(result.notes()).isEqualTo("Reviewed");
        assertThat(result.label()).isEqualTo("Brief received");
    }

    @Test
    @DisplayName("updateMilestone throws ResourceNotFoundException when milestone does not belong to the project")
    void updateMilestone_throwsNotFound_when_milestoneMissing() {
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> service.updateMilestone(projectId, UUID.randomUUID(),
                new UpdateProjectMilestoneRequest(Optional.empty(), Optional.empty(), Optional.empty(),
                        Optional.empty()))).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("deleteMilestone removes the milestone from the project")
    void deleteMilestone_removesMilestone() {
        ProjectMilestone milestone =
                ProjectMilestone.builder().id(UUID.randomUUID()).project(project).label("x").sortOrder(0).build();
        project.getMilestones().add(milestone);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.deleteMilestone(projectId, milestone.getId());

        assertThat(project.getMilestones()).isEmpty();
    }

    @Test
    @DisplayName("reorderMilestones applies the new sort order")
    void reorderMilestones_appliesNewOrder() {
        ProjectMilestone first = ProjectMilestone.builder().id(UUID.randomUUID()).project(project).label("A")
                .milestoneStatus(pendingStatus).sortOrder(0).build();
        ProjectMilestone second = ProjectMilestone.builder().id(UUID.randomUUID()).project(project).label("B")
                .milestoneStatus(pendingStatus).sortOrder(1).build();
        project.getMilestones().add(first);
        project.getMilestones().add(second);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.reorderMilestones(projectId, new ReorderMilestonesRequest(List.of(second.getId(), first.getId())));

        assertThat(second.getSortOrder()).isZero();
        assertThat(first.getSortOrder()).isEqualTo(1);
    }

    @Test
    @DisplayName("reorderMilestones rejects an order that doesn't match the project's existing milestone IDs")
    void reorderMilestones_rejectsMismatchedIds() {
        ProjectMilestone existing =
                ProjectMilestone.builder().id(UUID.randomUUID()).project(project).label("A").sortOrder(0).build();
        project.getMilestones().add(existing);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        assertThatThrownBy(
                () -> service.reorderMilestones(projectId, new ReorderMilestonesRequest(List.of(UUID.randomUUID()))))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    @DisplayName("applyTemplate replaces existing milestones wholesale, not merges them")
    void applyTemplate_replacesMilestonesWholesale() {
        ProjectMilestone existing = ProjectMilestone.builder().id(UUID.randomUUID()).project(project).label("Old Step")
                .sortOrder(0).build();
        project.getMilestones().add(existing);

        UUID templateId = UUID.randomUUID();
        MilestoneTemplate template = MilestoneTemplate.builder().id(templateId).name("Standard").active(true).build();
        template.replaceSteps(List.of(MilestoneTemplateStep.builder().labelName("New Step 1").sortOrder(0).build(),
                MilestoneTemplateStep.builder().labelName("New Step 2").sortOrder(1).build()));

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(milestoneTemplateRepository.findById(templateId)).thenReturn(Optional.of(template));
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProjectResponse result = service.applyTemplate(projectId, new ApplyMilestoneTemplateRequest(templateId));

        assertThat(result.milestones()).hasSize(2);
        assertThat(result.milestones()).extracting("label").containsExactly("New Step 1", "New Step 2");
        assertThat(result.sourceTemplateId()).isEqualTo(templateId);
    }

    @Test
    @DisplayName("applyTemplate throws ResourceNotFoundException when template does not exist")
    void applyTemplate_throwsNotFound_when_templateMissing() {
        UUID templateId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(milestoneTemplateRepository.findById(templateId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.applyTemplate(projectId, new ApplyMilestoneTemplateRequest(templateId)))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
