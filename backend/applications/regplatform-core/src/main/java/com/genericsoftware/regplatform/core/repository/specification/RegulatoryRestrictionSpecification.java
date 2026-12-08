package com.genericsoftware.regplatform.core.repository.specification;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceRestriction;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.SubstanceRestrictionSearchCriteria;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * JPA Specification builder for dynamic search queries on regulatory restrictions.
 *
 * <p>
 * Constructs predicates based on provided search criteria. Supports filtering by country code and restriction type.
 * Combines multiple predicates with AND logic.
 *
 * @since 1.0
 */
public final class RegulatoryRestrictionSpecification {

    private RegulatoryRestrictionSpecification() {
        // Private constructor to prevent instantiation
    }

    /**
     * Builds a specification from search criteria.
     *
     * <p>
     * Returns a predicate that combines all provided criteria with AND logic. Empty criteria fields are ignored,
     * allowing selective filtering.
     *
     * @param criteria the search criteria with optional filter values
     * @return JPA Specification matching the provided criteria
     */
    public static Specification<SubstanceRestriction> bySearchCriteria(SubstanceRestrictionSearchCriteria criteria) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            criteria.countryCode().ifPresent(
                    countryCode -> predicates.add(criteriaBuilder.equal(root.get("country").get("code"), countryCode)));

            criteria.substanceRestrictionType().ifPresent(restrictionType -> predicates
                    .add(criteriaBuilder.equal(root.get("substanceRestrictionType"), restrictionType)));

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
