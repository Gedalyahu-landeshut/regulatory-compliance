package com.genericsoftware.regplatform.core.repository.project;

import com.genericsoftware.regplatform.core.domain.project.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA repository for Project entities.
 *
 * @since 1.0
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID>, JpaSpecificationExecutor<Project> {

    /**
     * Loads one project for the detail view (MP-729), with its LAZY brief references - the currency, the two sample
     * units - and ONE of its two LAZY link sets, the applications/uses, fetched in the same query.
     *
     * <p>
     * Used only by the single-project reads and writes of {@code ProjectService}; the search keeps using the plain
     * specification query, so a page of projects never joins these tables.
     *
     * <p>
     * <b>Only one collection is fetch-joined, on purpose.</b> Joining both link sets would return the product of their
     * sizes as rows - each one repeating the project's brief {@code TEXT} columns - for Hibernate to de-duplicate. The
     * target markets are left LAZY instead and load in ONE further query on first access, which the mapper makes inside
     * the service's transaction ({@code ProjectMapper#toResponse}); nothing reads them after that transaction ends.
     *
     * @param id the project ID
     * @return the project with its references and applications/uses initialised, or empty when it does not exist
     */
    @Query("""
            SELECT p FROM Project p
            LEFT JOIN FETCH p.currency
            LEFT JOIN FETCH p.sampleQuantityUnit
            LEFT JOIN FETCH p.bulkWeightUnit
            LEFT JOIN FETCH p.applicationUses
            WHERE p.id = :id
            """)
    Optional<Project> findDetailById(@Param("id") UUID id);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, UUID id);

    /**
     * Returns the codes of every project whose code starts with the given prefix (case-insensitive). Used by
     * {@code ProjectCodeService} to compute the next unused sequential suffix.
     *
     * @param codePrefix the code prefix to match, e.g. "PRJ"
     * @return the matching codes
     */
    @Query("select p.code from Project p where upper(p.code) like upper(concat(:codePrefix, '%'))")
    List<String> findCodesByCodeStartingWithIgnoreCase(@Param("codePrefix") String codePrefix);

    long countBySourceTemplate_Id(UUID milestoneTemplateId);

    long countByProjectStatus_Id(UUID projectStatusId);

    long countByLab_Id(UUID labId);

    long countByFormulationProductType_Id(UUID formulationProductTypeId);

    long countByRinseStatus_Id(UUID rinseStatusId);

    /**
     * Counts the {@code ProjectMilestone} rows across all projects that reference the given milestone status. Used by
     * {@code MilestoneStatusService}'s delete guard - there is no dedicated {@code ProjectMilestoneRepository}, so this
     * query lives alongside the other in-use guard queries on {@code ProjectRepository}.
     *
     * @param milestoneStatusId the milestone status ID
     * @return the count of referencing milestone rows
     */
    @Query("select count(m) from Project p join p.milestones m where m.milestoneStatus.id = :milestoneStatusId")
    long countMilestonesByMilestoneStatus_Id(@Param("milestoneStatusId") UUID milestoneStatusId);

    /**
     * Counts the projects whose team includes the given team member. Used by {@code TeamMemberService}'s delete guard -
     * there is no dedicated {@code ProjectTeamMemberRepository}, so this query lives alongside the other in-use guard
     * queries on {@code ProjectRepository}.
     *
     * @param teamMemberId the team member ID
     * @return the count of projects with this team member on their team
     */
    @Query("select count(distinct p) from Project p join p.team t where t.teamMember.id = :teamMemberId")
    long countByTeamMember_Id(@Param("teamMemberId") UUID teamMemberId);
}
