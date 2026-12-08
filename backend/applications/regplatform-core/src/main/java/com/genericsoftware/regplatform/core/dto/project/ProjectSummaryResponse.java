package com.genericsoftware.regplatform.core.dto.project;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Lightweight response DTO for Project list/card views (All Projects grid, My Work list).
 *
 * <p>
 * {@code variantsCount} is derived at read time by counting the project's variants - never stored, and backed by no
 * column. {@code ProjectService} computes it for a whole page in one grouped query, so the projects list costs a
 * constant number of queries whatever the page size; {@code Project} deliberately holds no {@code variants}
 * {@code @OneToMany}, since counting through one would reintroduce a query per project.
 *
 * <p>
 * {@code doneMilestonesCount}, {@code totalMilestonesCount}, and {@code currentMilestoneLabel} are derived at read time
 * from the project's milestones - never stored - matching the {@code isLate} convention below. They mirror the
 * frontend's {@code computeProjectProgress} pure function exactly, so the progress bar and "current milestone" label
 * rendered on the project cards are computed identically whether driven by the client (detail page, which still
 * receives the full milestone list) or this summary (list/card views).
 *
 * @param isLate derived at read time - never stored
 * @param variantsCount the project's variant count, derived at read time - never stored. 0 when it has no variants
 * @param firstTeamMemberName the first team member's display name, or null if the project has no team
 * @param additionalTeamMemberCount the number of team members beyond the first (0 if 1 or fewer members)
 * @param doneMilestonesCount the count of milestones with status "Done"
 * @param totalMilestonesCount the total milestone count
 * @param currentMilestoneLabel null when the project has no milestones; otherwise the label of the last (by sortOrder)
 * milestone with status "In Progress", falling back to the last "Done" milestone, falling back to the first milestone
 * @since 1.0
 */
public record ProjectSummaryResponse(UUID id, String name, String code, UUID brandId, String brandName,
        UUID projectStatusId, String projectStatusName, int variantsCount, String firstTeamMemberName,
        int additionalTeamMemberCount, int doneMilestonesCount, int totalMilestonesCount, String currentMilestoneLabel,
        LocalDate targetLaunchDate, boolean isLate) {
}
