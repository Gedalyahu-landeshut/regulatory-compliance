package com.genericsoftware.regplatform.core.repository.specification;

import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceClassAssignment;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceFamilyAssignment;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceFunctionAssignment;
import com.genericsoftware.regplatform.core.dto.common.TextSearchOperator;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceSearchCriteria;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * JPA Specifications for dynamic Substance queries.
 *
 * <p>
 * Provides sophisticated search capabilities including text search across multiple fields and filtering by reference
 * data associations.
 *
 * @since 1.0
 */
public final class SubstanceSpecification {

    private SubstanceSpecification() {
    }

    /**
     * Build a dynamic specification based on search criteria.
     *
     * <p>
     * Supports:
     * <ul>
     * <li>Text search across EU name, US name, and CAS numbers with configurable operator (STARTS_WITH or
     * CONTAINS)</li>
     * <li>Filter by class IDs</li>
     * <li>Filter by function IDs</li>
     * <li>Filter by family IDs</li>
     * <li>Filter by allergen status</li>
     * </ul>
     *
     * <p>
     * The text search operator defaults to STARTS_WITH if not provided. The operator is applied globally to all text
     * fields (EU name, US name, and CAS numbers).
     *
     * <p>
     * Uses EXISTS subqueries for collection filters (class/function/family) to avoid unnecessary joins and duplicates.
     *
     * @param criteria the search criteria
     * @return specification for filtering substances
     */
    public static Specification<Substance> bySearchCriteria(SubstanceSearchCriteria criteria) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Text search: OR condition across EU name, US name, and CAS numbers
            criteria.text().ifPresent(text -> {
                // Extract operator with default to STARTS_WITH
                TextSearchOperator operator = criteria.textOperator().orElse(TextSearchOperator.STARTS_WITH);
                String searchPattern = operator.applyPattern(text.toLowerCase());
                List<Predicate> textPredicates = new ArrayList<>();

                // Search in EU name
                textPredicates.add(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("euName").get("name")), searchPattern));

                // Search in US name
                textPredicates.add(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("usName").get("name")), searchPattern));

                // Search in CAS numbers (JOIN chain: Substance → identifiers → casNumbers → casNumber)
                var identifiersJoin = root.join("identifiers", jakarta.persistence.criteria.JoinType.LEFT);
                var casNumbersJoin = identifiersJoin.join("casNumbers", jakarta.persistence.criteria.JoinType.LEFT);
                var casNumberJoin = casNumbersJoin.join("casNumber", jakarta.persistence.criteria.JoinType.LEFT);
                textPredicates
                        .add(criteriaBuilder.like(criteriaBuilder.lower(casNumberJoin.get("value")), searchPattern));

                // Combine text predicates with OR
                predicates.add(criteriaBuilder.or(textPredicates.toArray(new Predicate[0])));
            });

            // Filter by class IDs
            criteria.classIds().ifPresent(ids -> {
                if (!ids.isEmpty()) {
                    // Create subquery to check if substance has any of the specified classes
                    var subquery = query.subquery(UUID.class);
                    var subRoot = subquery.from(SubstanceClassAssignment.class);
                    subquery.select(subRoot.get("substance").get("id"))
                            .where(criteriaBuilder.and(
                                    criteriaBuilder.equal(subRoot.get("substance").get("id"), root.get("id")),
                                    subRoot.get("substanceClass").get("id").in(ids)));
                    predicates.add(criteriaBuilder.exists(subquery));
                }
            });

            // Filter by function IDs
            criteria.functionIds().ifPresent(ids -> {
                if (!ids.isEmpty()) {
                    // Create subquery to check if substance has any of the specified functions
                    var subquery = query.subquery(UUID.class);
                    var subRoot = subquery.from(SubstanceFunctionAssignment.class);
                    subquery.select(subRoot.get("substance").get("id"))
                            .where(criteriaBuilder.and(
                                    criteriaBuilder.equal(subRoot.get("substance").get("id"), root.get("id")),
                                    subRoot.get("substanceFunction").get("id").in(ids)));
                    predicates.add(criteriaBuilder.exists(subquery));
                }
            });

            // Filter by family IDs
            criteria.familyIds().ifPresent(ids -> {
                if (!ids.isEmpty()) {
                    // Create subquery to check if substance has any of the specified families
                    var subquery = query.subquery(UUID.class);
                    var subRoot = subquery.from(SubstanceFamilyAssignment.class);
                    subquery.select(subRoot.get("substance").get("id"))
                            .where(criteriaBuilder.and(
                                    criteriaBuilder.equal(subRoot.get("substance").get("id"), root.get("id")),
                                    subRoot.get("substanceFamily").get("id").in(ids)));
                    predicates.add(criteriaBuilder.exists(subquery));
                }
            });

            // Filter by allergen status
            criteria.allergens26().ifPresent(
                    isAllergen -> predicates.add(criteriaBuilder.equal(root.get("allergens26"), isAllergen)));

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
