package com.genericsoftware.regplatform.core.service.project;

import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.project.ProjectActivityEvent;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.ProjectStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.RinseStatus;
import com.genericsoftware.regplatform.core.domain.teammember.TeamMember;
import com.genericsoftware.regplatform.core.dto.project.ActivityItemResponse;
import com.genericsoftware.regplatform.core.dto.project.PendingActionResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectSearchCriteria;
import com.genericsoftware.regplatform.core.dto.project.ProjectSearchResponse;
import com.genericsoftware.regplatform.core.repository.project.ProjectActivityEventRepository;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.service.teammember.TeamMemberService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("MyWorkService Unit Tests")
class MyWorkServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ProjectActivityEventRepository activityEventRepository;

    @Mock
    private TeamMemberService teamMemberService;

    @Mock
    private ProjectService projectService;

    @InjectMocks
    private MyWorkService service;

    private UUID currentTeamMemberId;
    private ProjectStatus inProgressStatus;
    private ProjectStatus onHoldStatus;
    private RinseStatus leaveOnStatus;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken("jane.doe", null, List.of()));
        currentTeamMemberId = UUID.randomUUID();
        TeamMember teamMember = TeamMember.builder().id(currentTeamMemberId).username("jane.doe")
                .displayName("Jane Doe").initials("JD").build();
        when(teamMemberService.findOrCreateByUsernameAndEmail("jane.doe", null)).thenReturn(teamMember);
        inProgressStatus = ProjectStatus.builder().id(UUID.randomUUID()).name("In Progress").active(true).build();
        onHoldStatus = ProjectStatus.builder().id(UUID.randomUUID()).name("On Hold").active(true).build();
        leaveOnStatus = RinseStatus.builder().id(UUID.randomUUID()).name("Leave-on").active(true).build();
    }

    @Test
    @DisplayName("searchMyProjects fixes teamMemberId to the current user regardless of what the caller passed")
    void searchMyProjects_fixesTeamMemberIdToCurrentUser() {
        Pageable pageable = PageRequest.of(0, 20);
        ProjectSearchResponse expectedResponse = new ProjectSearchResponse(new PageImpl<>(List.of(), pageable, 0), 0);
        ProjectSearchCriteria callerCriteria = new ProjectSearchCriteria(Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.of(UUID.randomUUID()), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty());
        when(projectService.search(any(ProjectSearchCriteria.class), any(Pageable.class))).thenReturn(expectedResponse);

        service.searchMyProjects(callerCriteria, pageable);

        ArgumentCaptor<ProjectSearchCriteria> criteriaCaptor = ArgumentCaptor.forClass(ProjectSearchCriteria.class);
        org.mockito.Mockito.verify(projectService).search(criteriaCaptor.capture(), org.mockito.Mockito.eq(pageable));
        assertThat(criteriaCaptor.getValue().teamMemberId()).contains(currentTeamMemberId);
    }

    @Test
    @DisplayName("findPendingActions returns an urgent action for a late project")
    void findPendingActions_urgentForLateProject() {
        Project lateProject = Project.builder().id(UUID.randomUUID()).name("Late Project").code("PRJ5235MA")
                .rinseStatus(leaveOnStatus).projectStatus(inProgressStatus)
                .targetLaunchDate(LocalDate.now().minusDays(3)).build();
        when(projectRepository.findAll(any(Specification.class))).thenReturn(List.of(lateProject));

        List<PendingActionResponse> result = service.findPendingActions();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).urgency()).isEqualTo("urgent");
        assertThat(result.get(0).urgencyLabel()).isEqualTo("3 days");
    }

    @Test
    @DisplayName("findPendingActions returns a normal action for an on-hold project")
    void findPendingActions_normalForOnHoldProject() {
        Project onHoldProject = Project.builder().id(UUID.randomUUID()).name("On Hold Project").code("PRJ5236MA")
                .rinseStatus(leaveOnStatus).projectStatus(onHoldStatus).build();
        when(projectRepository.findAll(any(Specification.class))).thenReturn(List.of(onHoldProject));

        List<PendingActionResponse> result = service.findPendingActions();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).urgency()).isEqualTo("normal");
        assertThat(result.get(0).urgencyLabel()).isEqualTo("Unresolved");
    }

    @Test
    @DisplayName("findPendingActions omits projects that are neither late nor on-hold")
    void findPendingActions_omitsHealthyProjects() {
        Project healthyProject = Project.builder().id(UUID.randomUUID()).name("Healthy Project").code("PRJ5237MA")
                .rinseStatus(leaveOnStatus).projectStatus(inProgressStatus)
                .targetLaunchDate(LocalDate.now().plusDays(30)).build();
        when(projectRepository.findAll(any(Specification.class))).thenReturn(List.of(healthyProject));

        List<PendingActionResponse> result = service.findPendingActions();

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findRecentActivity returns an empty list without querying activity when the user has no projects")
    void findRecentActivity_emptyWhenNoProjects() {
        when(projectRepository.findAll(any(Specification.class))).thenReturn(List.of());

        List<ActivityItemResponse> result = service.findRecentActivity();

        assertThat(result).isEmpty();
        org.mockito.Mockito.verify(activityEventRepository, org.mockito.Mockito.never())
                .findRecentForProjects(anyList(), any(Pageable.class));
    }

    @Test
    @DisplayName("findRecentActivity returns mapped events for the user's projects")
    void findRecentActivity_returnsMappedEvents() {
        UUID projectId = UUID.randomUUID();
        Project project = Project.builder().id(projectId).name("Acme Mascara").code("PRJ5235MA")
                .rinseStatus(leaveOnStatus).projectStatus(inProgressStatus).build();
        when(projectRepository.findAll(any(Specification.class))).thenReturn(List.of(project));

        ProjectActivityEvent event = ProjectActivityEvent.builder().id(UUID.randomUUID()).entityType("project")
                .entityId(projectId).iconKind("review").title("New formula created").subtitle("Acme Mascara")
                .occurredAt(java.time.ZonedDateTime.now()).build();
        when(activityEventRepository.findRecentForProjects(anyList(), any(Pageable.class))).thenReturn(List.of(event));

        List<ActivityItemResponse> result = service.findRecentActivity();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).title()).isEqualTo("New formula created");
    }
}
