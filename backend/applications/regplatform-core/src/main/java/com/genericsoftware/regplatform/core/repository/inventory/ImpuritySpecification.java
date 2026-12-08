package com.genericsoftware.regplatform.core.repository.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.impurity.Impurity;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityCasNumber;
import com.genericsoftware.regplatform.core.domain.inventory.substance.CasNumber;
import com.genericsoftware.regplatform.core.dto.common.TextSearchOperator;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ImpuritySearchCriteria;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA Specifications for dynamic impurity search queries.
 *
 * @since 1.0
 */
public final class ImpuritySpecification {

    private ImpuritySpecification() {
        // Prevent instantiation
    }

    /**
     * Builds text search specification that searches across name, CAS numbers, and comment fields.
     *
     * <p>
     * Performs case-insensitive search across multiple fields using OR logic with configurable text operator
     * (STARTS_WITH or CONTAINS). Searches in the related ImpurityCasNumber table via a LEFT JOIN to find matching CAS
     * numbers. If text is not provided, returns all records.
     *
     * <p>
     * The text search operator defaults to STARTS_WITH if not provided.
     *
     * @param criteria Search criteria containing text and optional textOperator
     * @return Specification for impurity text search
     */
    public static Specification<Impurity> buildSearchSpec(ImpuritySearchCriteria criteria) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            criteria.text().ifPresent(text -> {
                // Extract operator with default to STARTS_WITH
                TextSearchOperator operator = criteria.textOperator().orElse(TextSearchOperator.STARTS_WITH);
                String searchPattern = operator.applyPattern(text.toLowerCase());

                List<Predicate> textPredicates = new ArrayList<>();

                // Search in name (case-insensitive)
                textPredicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), searchPattern));

                // Search in CAS numbers (case-insensitive) via LEFT JOIN through ImpurityCasNumber to CasNumber
                Join<Impurity, ImpurityCasNumber> impurityCasJoin =
                        root.join("casNumbers", jakarta.persistence.criteria.JoinType.LEFT);
                Join<ImpurityCasNumber, CasNumber> casNumberJoin =
                        impurityCasJoin.join("casNumber", jakarta.persistence.criteria.JoinType.LEFT);
                textPredicates
                        .add(criteriaBuilder.like(criteriaBuilder.lower(casNumberJoin.get("value")), searchPattern));

                // Search in comment (case-insensitive)
                textPredicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("comment")), searchPattern));

                predicates.add(criteriaBuilder.or(textPredicates.toArray(new Predicate[0])));
            });

            // Use DISTINCT to avoid duplicate results from the LEFT JOIN
            if (query != null) {
                query.distinct(true);
            }

            return predicates.isEmpty() ? criteriaBuilder.conjunction()
                    : criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Builds text search specification that searches across name, CAS numbers, and comment fields.
     *
     * <p>
     * Legacy method maintained for backward compatibility. Delegates to buildSearchSpec with STARTS_WITH operator.
     *
     * @param text Search text to match against name, CAS numbers, or comment (case-insensitive), nullable
     * @return Specification for impurity text search
     * @deprecated Use {@link #buildSearchSpec(ImpuritySearchCriteria)} instead
     */
    @Deprecated(since = "1.0")
    public static Specification<Impurity> buildTextSearchSpec(String text) {
        ImpuritySearchCriteria criteria = new ImpuritySearchCriteria(
                text == null || text.isBlank() ? java.util.Optional.empty() : java.util.Optional.of(text),
                java.util.Optional.empty());
        return buildSearchSpec(criteria);
    }
}
