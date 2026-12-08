package com.genericsoftware.regplatform.core.repository.specification;

import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.dto.project.ProjectSearchCriteria;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * JPA Specifications for dynamic Project queries.
 *
 * <p>
 * Backs both the All Projects search endpoint and the My Work endpoint (which fixes {@code teamMemberId} to the current
 * user server-side rather than exposing it as a public query param).
 *
 * @since 1.0
 */
public final class ProjectSpecification {

    private ProjectSpecification() {
    }

    /**
     * Builds a dynamic specification based on search criteria.
     *
     * @param criteria the search criteria
     * @return specification for filtering projects
     */
    public static Specification<Project> bySearchCriteria(ProjectSearchCriteria criteria) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            criteria.search().ifPresent(search -> {
                if (!search.isBlank()) {
                    String pattern = "%" + search.toLowerCase() + "%";
                    predicates.add(
                            criteriaBuilder.or(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), pattern),
                                    criteriaBuilder.like(criteriaBuilder.lower(root.get("code")), pattern)));
                }
            });

            criteria.statusIds().ifPresent(ids -> {
                if (!ids.isEmpty()) {
                    predicates.add(root.get("projectStatus").get("id").in(ids));
                }
            });

            criteria.brandId()
                    .ifPresent(brandId -> predicates.add(criteriaBuilder.equal(root.get("brand").get("id"), brandId)));

            criteria.teamMemberId().ifPresent(teamMemberId -> {
                var teamJoin = root.join("team", JoinType.INNER);
                predicates.add(criteriaBuilder.equal(teamJoin.get("teamMember").get("id"), teamMemberId));
                query.distinct(true);
            });

            criteria.subcontractorId().ifPresent(subcontractorId -> predicates
                    .add(criteriaBuilder.equal(root.get("subcontractor").get("id"), subcontractorId)));

            criteria.labId()
                    .ifPresent(labId -> predicates.add(criteriaBuilder.equal(root.get("lab").get("id"), labId)));

            criteria.formulationProductTypeId().ifPresent(formulationProductTypeId -> predicates.add(
                    criteriaBuilder.equal(root.get("formulationProductType").get("id"), formulationProductTypeId)));

            // Launch-date range: projects with no launch date are excluded once either bound is set,
            // matching the MP-606 fix ("range filter no longer shows projects with no launch date set").
            if (criteria.launchDateFrom().isPresent() || criteria.launchDateTo().isPresent()) {
                predicates.add(criteriaBuilder.isNotNull(root.get("targetLaunchDate")));
                criteria.launchDateFrom().ifPresent(from -> predicates
                        .add(criteriaBuilder.greaterThanOrEqualTo(root.get("targetLaunchDate"), from)));
                criteria.launchDateTo().ifPresent(
                        to -> predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("targetLaunchDate"), to)));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Combines {@link #bySearchCriteria(ProjectSearchCriteria)} with a predicate restricting to projects whose status
     * is not a terminal status (Completed/Cancelled) - backs the "N active" count shown alongside the total result
     * count on the All Projects header.
     *
     * @param criteria the search criteria
     * @return specification for filtering to active (non-terminal-status) projects matching the criteria
     */
    public static Specification<Project> activeBySearchCriteria(ProjectSearchCriteria criteria) {
        return bySearchCriteria(criteria).and((root, query, criteriaBuilder) -> criteriaBuilder.not(
                criteriaBuilder.lower(root.get("projectStatus").get("name")).in(List.of("completed", "cancelled"))));
    }
}
