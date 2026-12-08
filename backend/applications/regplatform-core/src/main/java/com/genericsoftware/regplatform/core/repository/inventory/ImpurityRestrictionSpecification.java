package com.genericsoftware.regplatform.core.repository.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityRestriction;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA Specifications for dynamic ImpurityRestriction queries.
 *
 * <p>
 * Supports filtering by impurityId (required), restrictionListId (optional), and comment search (optional,
 * case-insensitive). All methods are static; instantiation is prevented.
 *
 * @since 1.0
 */
public final class ImpurityRestrictionSpecification {

    private ImpurityRestrictionSpecification() {
        // Prevent instantiation
    }

    /**
     * Builds a specification with dynamic filters for impurity restrictions.
     *
     * <p>
     * Creates predicates based on provided parameters: - impurityId (required): Filters by impurity - restrictionListId
     * (optional): Filters by restriction list - search (optional): Case-insensitive search in comment field
     *
     * <p>
     * Example:
     *
     * <pre>
     * var spec = ImpurityRestrictionSpecification.withFilters(impurityId, Optional.of(listId), Optional.of("keyword"));
     * var results = repository.findAll(spec);
     * </pre>
     *
     * @param impurityId the impurity ID (required filter)
     * @param restrictionListId optional restriction list ID filter
     * @param search optional search term for comment field (case-insensitive)
     * @return a Specification that can be used with JpaSpecificationExecutor
     */
    public static Specification<ImpurityRestriction> withFilters(UUID impurityId, Optional<UUID> restrictionListId,
            Optional<String> search) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Required: filter by impurity ID
            predicates.add(criteriaBuilder.equal(root.get("impurity").get("id"), impurityId));

            // Optional: filter by restriction list ID
            restrictionListId.ifPresent(
                    listId -> predicates.add(criteriaBuilder.equal(root.get("restrictionList").get("id"), listId)));

            // Optional: search in comment field (case-insensitive)
            search.ifPresent(searchTerm -> predicates.add(criteriaBuilder
                    .like(criteriaBuilder.lower(root.get("comment")), "%" + searchTerm.toLowerCase() + "%")));

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
