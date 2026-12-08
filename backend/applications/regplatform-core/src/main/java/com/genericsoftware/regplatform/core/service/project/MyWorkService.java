package com.genericsoftware.regplatform.core.service.project;

import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.project.ProjectActivityEvent;
import com.genericsoftware.regplatform.core.domain.teammember.TeamMember;
import com.genericsoftware.regplatform.core.dto.project.ActivityItemResponse;
import com.genericsoftware.regplatform.core.dto.project.PendingActionResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectSearchCriteria;
import com.genericsoftware.regplatform.core.dto.project.ProjectSearchResponse;
import com.genericsoftware.regplatform.core.mapper.project.ProjectActivityEventMapper;
import com.genericsoftware.regplatform.core.repository.project.ProjectActivityEventRepository;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.specification.ProjectSpecification;
import com.genericsoftware.regplatform.core.service.teammember.TeamMemberService;
import com.genericsoftware.regplatform.core.util.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Service backing the My Work tab (MP-605): the current user's scoped project list, Pending Actions, and Recent
 * Activity.
 *
 * <p>
 * Pending Actions are computed at query time from current Project state (late / on-hold) - never stored, matching the
 * frontend mock's {@code project-actions-provider}. Recent Activity reads the entity-agnostic
 * {@code project_activity_event} table, filtered to projects the current user is on the team of.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class MyWorkService {

    private static final int RECENT_ACTIVITY_LIMIT = 20;
    private static final String ON_HOLD_STATUS_NAME = "On Hold";

    private final ProjectRepository projectRepository;
    private final ProjectActivityEventRepository activityEventRepository;
    private final TeamMemberService teamMemberService;
    private final ProjectService projectService;

    /**
     * Searches the current user's projects (team membership fixed to the current user server-side), with the same
     * filter surface as All Projects minus {@code teamMemberId} - matching the MP-642 note that "All team members" is
     * redundant on My Work since the list is already scoped to the current user.
     *
     * @param criteria the search criteria; any {@code teamMemberId} the caller sets is overwritten with the current
     * user's team member id
     * @param pageable pagination
     * @return the paged project summaries plus active count
     */
    public ProjectSearchResponse searchMyProjects(ProjectSearchCriteria criteria, Pageable pageable) {
        UUID currentTeamMemberId = resolveCurrentTeamMemberId();
        ProjectSearchCriteria scopedCriteria = withTeamMember(criteria, currentTeamMemberId);
        return projectService.search(scopedCriteria, pageable);
    }

    /**
     * Computes Pending Actions for the current user: projects they are on the team of that are either late or on-hold.
     *
     * @return the pending action items
     */
    public List<PendingActionResponse> findPendingActions() {
        List<Project> myProjects = findMyProjects();
        LocalDate today = LocalDate.now();
        return myProjects.stream().map(project -> toPendingAction(project, today)).filter(Objects::nonNull).toList();
    }

    /**
     * Finds the most recent activity events for projects the current user is on the team of.
     *
     * @return the recent activity items, most recent first, capped at {@value #RECENT_ACTIVITY_LIMIT}
     */
    public List<ActivityItemResponse> findRecentActivity() {
        List<UUID> myProjectIds = findMyProjects().stream().map(Project::getId).toList();

        if (myProjectIds.isEmpty()) {
            return List.of();
        }

        List<ProjectActivityEvent> events =
                activityEventRepository.findRecentForProjects(myProjectIds, PageRequest.of(0, RECENT_ACTIVITY_LIMIT));
        return ProjectActivityEventMapper.toResponseList(events);
    }

    private List<Project> findMyProjects() {
        UUID currentTeamMemberId = resolveCurrentTeamMemberId();
        return projectRepository
                .findAll(ProjectSpecification.bySearchCriteria(scopedToTeamMember(currentTeamMemberId)));
    }

    private PendingActionResponse toPendingAction(Project project, LocalDate today) {
        if (project.isLate(today)) {
            long daysLate = ChronoUnit.DAYS.between(project.getTargetLaunchDate(), today);
            String urgencyLabel = daysLate == 0 ? "Due today" : daysLate + " days";
            return new PendingActionResponse(project.getId(), "alert", "Project launch date passed", project.getName(),
                    "urgent", urgencyLabel);
        }
        if (ON_HOLD_STATUS_NAME.equalsIgnoreCase(project.getProjectStatus().getName())) {
            return new PendingActionResponse(project.getId(), "warning", "Project is on hold", project.getName(),
                    "normal", "Unresolved");
        }
        return null;
    }

    private UUID resolveCurrentTeamMemberId() {
        String username = SecurityContextHelper.getCurrentUsername();
        String email = SecurityContextHelper.getCurrentUserEmail();
        TeamMember teamMember = teamMemberService.findOrCreateByUsernameAndEmail(username, email);
        return teamMember.getId();
    }

    private ProjectSearchCriteria scopedToTeamMember(UUID teamMemberId) {
        return new ProjectSearchCriteria(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.of(teamMemberId), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty());
    }

    private ProjectSearchCriteria withTeamMember(ProjectSearchCriteria criteria, UUID teamMemberId) {
        return new ProjectSearchCriteria(criteria.search(), criteria.statusIds(), criteria.brandId(),
                Optional.of(teamMemberId), criteria.subcontractorId(), criteria.labId(),
                criteria.formulationProductTypeId(), criteria.launchDateFrom(), criteria.launchDateTo());
    }
}
