package com.genericsoftware.regplatform.core.mapper.project;

import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.project.ProjectMilestone;
import com.genericsoftware.regplatform.core.domain.project.ProjectStatusHistory;
import com.genericsoftware.regplatform.core.domain.project.ProjectTeamMember;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Currency;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Country;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUse;
import com.genericsoftware.regplatform.core.dto.project.ProjectApplicationUseResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectMilestoneResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectStatusHistoryResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectSummaryResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectTargetMarketResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectTeamMemberResponse;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Static utility mapper for Project entity.
 *
 * @since 1.0
 */
public final class ProjectMapper {

    private static final String MILESTONE_STATUS_DONE = "Done";
    private static final String MILESTONE_STATUS_IN_PROGRESS = "In Progress";

    private ProjectMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a Project entity to a full detail ProjectResponse.
     *
     * <p>
     * Reads the MP-729 LAZY references (currency, the two sample units) and LAZY sets (applications/uses, target
     * markets), so it must run inside the transaction that loaded the entity. {@code ProjectService} loads them with
     * {@code ProjectRepository#findDetailById} - the references and the applications/uses in the same query, the target
     * markets in one further lazy query on first access here; elsewhere they all load lazily on first access.
     *
     * @param entity the entity
     * @param today the current date, used to derive {@code isLate}
     * @return the response DTO
     */
    public static ProjectResponse toResponse(Project entity, LocalDate today) {
        List<ProjectTeamMemberResponse> team =
                entity.getTeam().stream().map(ProjectMapper::toTeamMemberResponse).toList();
        List<ProjectMilestoneResponse> milestones =
                entity.getMilestones().stream().map(ProjectMapper::toMilestoneResponse).toList();
        List<ProjectStatusHistoryResponse> statusHistory =
                entity.getStatusHistory().stream().map(ProjectMapper::toStatusHistoryResponse).toList();
        Currency currency = entity.getCurrency();
        Unit sampleUnit = entity.getSampleQuantityUnit();
        Unit bulkUnit = entity.getBulkWeightUnit();

        return new ProjectResponse(entity.getId(), entity.getName(), entity.getCode(), entity.getRinseStatus().getId(),
                entity.getRinseStatus().getName(), entity.getProjectStatus().getId(),
                entity.getProjectStatus().getName(), entity.getStatusReason(),
                entity.getBrand() != null ? entity.getBrand().getId() : null,
                entity.getBrand() != null ? entity.getBrand().getName() : null,
                entity.getFormulationProductType() != null ? entity.getFormulationProductType().getId() : null,
                entity.getFormulationProductType() != null ? entity.getFormulationProductType().getName() : null,
                entity.getLab() != null ? entity.getLab().getId() : null,
                entity.getLab() != null ? entity.getLab().getName() : null,
                entity.getSubcontractor() != null ? entity.getSubcontractor().getId() : null,
                entity.getSubcontractor() != null ? entity.getSubcontractor().getName() : null,
                entity.getTargetLaunchDate(), entity.isLate(today),
                entity.getSourceTemplate() != null ? entity.getSourceTemplate().getId() : null, entity.getComment(),
                entity.getTargetConsumer(), entity.getClaims(), entity.getFormulationConstraints(),
                entity.getPackagingConstraints(), currency != null ? currency.getCode() : null,
                currency != null ? currency.getName() : null, entity.getCostPriceTarget(),
                entity.getDistributorPriceTarget(), entity.getRetailPriceTarget(), entity.getSampleQuantity(),
                sampleUnit != null ? sampleUnit.getId() : null, sampleUnit != null ? sampleUnit.getCode() : null,
                sampleUnit != null ? sampleUnit.getName() : null, entity.getBulkWeight(),
                bulkUnit != null ? bulkUnit.getId() : null, bulkUnit != null ? bulkUnit.getCode() : null,
                bulkUnit != null ? bulkUnit.getName() : null, toApplicationUseResponses(entity.getApplicationUses()),
                toTargetMarketResponses(entity.getTargetMarkets()), team, milestones, statusHistory,
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Maps a project's applications/uses, sorted by name (case-insensitive, then by id for a stable order) so the
     * Regulatory card does not depend on the {@code Set}'s iteration order.
     *
     * @param applicationUses the linked applications/uses
     * @return the responses, sorted; empty when none
     */
    private static List<ProjectApplicationUseResponse> toApplicationUseResponses(
            Set<SubstanceApplicationAndUse> applicationUses) {
        return applicationUses.stream().map(use -> new ProjectApplicationUseResponse(use.getId(), use.getName()))
                .sorted(Comparator.comparing(ProjectApplicationUseResponse::name, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(ProjectApplicationUseResponse::id))
                .toList();
    }

    /**
     * Maps a project's target markets, sorted by name (case-insensitive, then by code for a stable order).
     *
     * @param targetMarkets the linked countries
     * @return the responses, sorted; empty when none
     */
    private static List<ProjectTargetMarketResponse> toTargetMarketResponses(Set<Country> targetMarkets) {
        return targetMarkets.stream()
                .map(country -> new ProjectTargetMarketResponse(country.getCode(), country.getName()))
                .sorted(Comparator.comparing(ProjectTargetMarketResponse::name, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(ProjectTargetMarketResponse::code))
                .toList();
    }

    /**
     * Converts a Project entity to a lightweight ProjectSummaryResponse for list/card views, reporting no variants.
     *
     * <p>
     * Use this only where the Project provably has none. Every other call site must use
     * {@link #toSummaryResponse(Project, LocalDate, int)} with a count the caller computed, because the variant count
     * is a property of other rows - it cannot be read off the Project entity, and {@code Project} deliberately holds no
     * {@code variants} collection that would let it be.
     *
     * @param entity the entity
     * @param today the current date, used to derive {@code isLate}
     * @return the summary response DTO, with {@code variantsCount} 0
     */
    public static ProjectSummaryResponse toSummaryResponse(Project entity, LocalDate today) {
        return toSummaryResponse(entity, today, 0);
    }

    /**
     * Converts a Project entity to a lightweight ProjectSummaryResponse for list/card views.
     *
     * @param entity the entity
     * @param today the current date, used to derive {@code isLate}
     * @param variantsCount the Project's variant count, computed at read time by the caller
     * @return the summary response DTO
     */
    public static ProjectSummaryResponse toSummaryResponse(Project entity, LocalDate today, int variantsCount) {
        List<ProjectTeamMember> team = entity.getTeam();
        String firstTeamMemberName = team.isEmpty() ? null : team.get(0).getTeamMember().getDisplayName();
        int additionalTeamMemberCount = Math.max(0, team.size() - 1);
        MilestoneProgress progress = computeMilestoneProgress(entity.getMilestones());

        return new ProjectSummaryResponse(entity.getId(), entity.getName(), entity.getCode(),
                entity.getBrand() != null ? entity.getBrand().getId() : null,
                entity.getBrand() != null ? entity.getBrand().getName() : null, entity.getProjectStatus().getId(),
                entity.getProjectStatus().getName(), variantsCount, firstTeamMemberName, additionalTeamMemberCount,
                progress.doneCount(), progress.totalCount(), progress.currentLabel(), entity.getTargetLaunchDate(),
                entity.isLate(today));
    }

    /**
     * Converts a list of Project entities to summary responses, each reporting no variants.
     *
     * <p>
     * Left on the zero-variant overload deliberately: this method has no call site today, and giving it a count map it
     * nothing passes would be API surface with no consumer. A caller that needs real counts should use
     * {@link #toSummaryResponse(Project, LocalDate, int)} with a batch-fetched map, as {@code ProjectService#search}
     * does.
     *
     * @param entities the entities
     * @param today the current date, used to derive {@code isLate}
     * @return the summary response DTOs, each with {@code variantsCount} 0
     */
    public static List<ProjectSummaryResponse> toSummaryResponseList(List<Project> entities, LocalDate today) {
        return entities.stream().map(entity -> toSummaryResponse(entity, today)).toList();
    }

    /**
     * Computes milestone progress for a project's summary card, matching the frontend's {@code computeProjectProgress}
     * pure function exactly.
     *
     * <p>
     * The current milestone label is the label of the last (by {@code sortOrder}) milestone with status "In Progress";
     * if none, the last "Done" milestone; if none, the first milestone. Returns a null label when there are no
     * milestones - the frontend renders its own "No milestones defined" text in that case.
     *
     * @param milestones the project's milestones, in any order
     * @return the computed progress holder
     */
    private static MilestoneProgress computeMilestoneProgress(List<ProjectMilestone> milestones) {
        if (milestones.isEmpty()) {
            return new MilestoneProgress(0, 0, null);
        }

        List<ProjectMilestone> sorted =
                milestones.stream().sorted(Comparator.comparingInt(ProjectMilestone::getSortOrder)).toList();

        int total = sorted.size();
        int done = (int) sorted.stream().filter(m -> MILESTONE_STATUS_DONE.equals(m.getMilestoneStatus().getName()))
                .count();

        String currentLabel = findLastWithStatus(sorted, MILESTONE_STATUS_IN_PROGRESS)
                .or(() -> findLastWithStatus(sorted, MILESTONE_STATUS_DONE)).orElseGet(() -> sorted.get(0).getLabel());

        return new MilestoneProgress(done, total, currentLabel);
    }

    private static Optional<String> findLastWithStatus(List<ProjectMilestone> sortedMilestones, String status) {
        for (int i = sortedMilestones.size() - 1; i >= 0; i--) {
            ProjectMilestone milestone = sortedMilestones.get(i);
            if (status.equals(milestone.getMilestoneStatus().getName())) {
                return Optional.of(milestone.getLabel());
            }
        }
        return Optional.empty();
    }

    /**
     * Holder for computed milestone progress, used only internally by {@link #computeMilestoneProgress(List)}.
     *
     * @param doneCount count of milestones with status "Done"
     * @param totalCount total milestone count
     * @param currentLabel the current milestone label, or null when there are no milestones
     */
    private record MilestoneProgress(int doneCount, int totalCount, String currentLabel) {
    }

    private static ProjectTeamMemberResponse toTeamMemberResponse(ProjectTeamMember ptm) {
        return new ProjectTeamMemberResponse(ptm.getTeamMember().getId(), ptm.getTeamMember().getUsername(),
                ptm.getTeamMember().getDisplayName(), ptm.getTeamMember().getInitials(), ptm.getRole());
    }

    public static ProjectMilestoneResponse toMilestoneResponse(ProjectMilestone milestone) {
        return new ProjectMilestoneResponse(milestone.getId(), milestone.getLabel(), milestone.getTargetDate(),
                milestone.getMilestoneStatus().getId(), milestone.getMilestoneStatus().getName(), milestone.getNotes(),
                milestone.getSortOrder());
    }

    private static ProjectStatusHistoryResponse toStatusHistoryResponse(ProjectStatusHistory history) {
        return new ProjectStatusHistoryResponse(history.getId(),
                history.getFromStatus() != null ? history.getFromStatus().getId() : null,
                history.getFromStatus() != null ? history.getFromStatus().getName() : null,
                history.getToStatus().getId(), history.getToStatus().getName(), history.getReason(),
                history.getChangedAt(), history.getChangedBy());
    }
}
