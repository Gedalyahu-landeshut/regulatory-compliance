package com.genericsoftware.regplatform.core.mapper.project;

import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.project.ProjectMilestone;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.MilestoneStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.ProjectStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.RinseStatus;
import com.genericsoftware.regplatform.core.dto.project.ProjectSummaryResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for ProjectMapper, focused on the milestone-progress fields of {@link ProjectSummaryResponse}
 * ({@code doneMilestonesCount}, {@code totalMilestonesCount}, {@code currentMilestoneLabel}), which must match the
 * frontend's {@code computeProjectProgress} pure function exactly (MP-606).
 *
 * @since 1.0
 */
@DisplayName("ProjectMapper Unit Tests")
class ProjectMapperTest {

    private ProjectStatus inProgressStatus;
    private RinseStatus leaveOnStatus;
    private MilestoneStatus pendingStatus;
    private MilestoneStatus inProgressMilestoneStatus;
    private MilestoneStatus doneStatus;
    private LocalDate today;

    @BeforeEach
    void setUp() {
        inProgressStatus = ProjectStatus.builder().id(UUID.randomUUID()).name("In Progress").active(true).build();
        leaveOnStatus = RinseStatus.builder().id(UUID.randomUUID()).name("Leave-on").active(true).build();
        pendingStatus = MilestoneStatus.builder().id(UUID.randomUUID()).name("Pending").active(true).build();
        inProgressMilestoneStatus =
                MilestoneStatus.builder().id(UUID.randomUUID()).name("In Progress").active(true).build();
        doneStatus = MilestoneStatus.builder().id(UUID.randomUUID()).name("Done").active(true).build();
        today = LocalDate.of(2026, 7, 29);
    }

    private Project projectWithMilestones(ProjectMilestone... milestones) {
        Project project = Project.builder().id(UUID.randomUUID()).name("Acme Mascara").code("PRJ5235MA")
                .rinseStatus(leaveOnStatus).projectStatus(inProgressStatus).build();
        project.getMilestones().addAll(List.of(milestones));
        return project;
    }

    private ProjectMilestone milestone(String label, String status, int sortOrder) {
        return ProjectMilestone.builder().id(UUID.randomUUID()).label(label).milestoneStatus(statusByName(status))
                .sortOrder(sortOrder).build();
    }

    private MilestoneStatus statusByName(String name) {
        return switch (name) {
            case "pending" -> pendingStatus;
            case "in-progress" -> inProgressMilestoneStatus;
            case "done" -> doneStatus;
            default -> throw new IllegalArgumentException("Unknown status: " + name);
        };
    }

    @Test
    @DisplayName("toSummaryResponse returns zero counts and a null label when the project has no milestones")
    void toSummaryResponse_zeroMilestones() {
        Project project = projectWithMilestones();

        ProjectSummaryResponse response = ProjectMapper.toSummaryResponse(project, today);

        assertThat(response.doneMilestonesCount()).isZero();
        assertThat(response.totalMilestonesCount()).isZero();
        assertThat(response.currentMilestoneLabel()).isNull();
    }

    @Test
    @DisplayName("toSummaryResponse carries the caller's variant count through to the response")
    void toSummaryResponse_carriesVariantsCount_when_countProvided() {
        Project project = projectWithMilestones();

        assertThat(ProjectMapper.toSummaryResponse(project, today, 4).variantsCount()).isEqualTo(4);
    }

    @Test
    @DisplayName("toSummaryResponse reports zero variants on the two-argument overload")
    void toSummaryResponse_reportsZeroVariants_when_countOmitted() {
        Project project = projectWithMilestones();

        assertThat(ProjectMapper.toSummaryResponse(project, today).variantsCount()).isZero();
    }

    @Test
    @DisplayName("toSummaryResponse falls back to the first milestone's label when all milestones are pending")
    void toSummaryResponse_allPending_fallsBackToFirstMilestone() {
        Project project = projectWithMilestones(milestone("Brief received", "pending", 0),
                milestone("Formula approved", "pending", 1), milestone("Launch", "pending", 2));

        ProjectSummaryResponse response = ProjectMapper.toSummaryResponse(project, today);

        assertThat(response.doneMilestonesCount()).isZero();
        assertThat(response.totalMilestonesCount()).isEqualTo(3);
        assertThat(response.currentMilestoneLabel()).isEqualTo("Brief received");
    }

    @Test
    @DisplayName("toSummaryResponse uses the last in-progress milestone's label when some are done and one is in "
            + "progress")
    void toSummaryResponse_someDoneOneInProgress_usesInProgressLabel() {
        Project project = projectWithMilestones(milestone("Brief received", "done", 0),
                milestone("Formula approved", "in-progress", 1), milestone("Launch", "pending", 2));

        ProjectSummaryResponse response = ProjectMapper.toSummaryResponse(project, today);

        assertThat(response.doneMilestonesCount()).isEqualTo(1);
        assertThat(response.totalMilestonesCount()).isEqualTo(3);
        assertThat(response.currentMilestoneLabel()).isEqualTo("Formula approved");
    }

    @Test
    @DisplayName("toSummaryResponse uses the last done milestone's label when all milestones are done")
    void toSummaryResponse_allDone_usesLastDoneLabel() {
        Project project = projectWithMilestones(milestone("Brief received", "done", 0),
                milestone("Formula approved", "done", 1), milestone("Launch", "done", 2));

        ProjectSummaryResponse response = ProjectMapper.toSummaryResponse(project, today);

        assertThat(response.doneMilestonesCount()).isEqualTo(3);
        assertThat(response.totalMilestonesCount()).isEqualTo(3);
        assertThat(response.currentMilestoneLabel()).isEqualTo("Launch");
    }

    @Test
    @DisplayName("toSummaryResponse picks the last in-progress milestone by sortOrder when multiple are in "
            + "progress, ignoring entity list order")
    void toSummaryResponse_multipleInProgress_usesLastBySortOrderNotListOrder() {
        // Deliberately built out of sortOrder sequence to prove the mapper sorts before scanning.
        Project project = projectWithMilestones(milestone("Later step", "in-progress", 2),
                milestone("Earlier step", "in-progress", 1), milestone("First step", "done", 0));

        ProjectSummaryResponse response = ProjectMapper.toSummaryResponse(project, today);

        assertThat(response.currentMilestoneLabel()).isEqualTo("Later step");
    }
}
