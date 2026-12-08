package com.genericsoftware.regplatform.core.repository.specification;

import com.genericsoftware.regplatform.core.domain.variant.Variant;
import com.genericsoftware.regplatform.core.dto.variant.VariantSearchCriteria;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * JPA Specifications for dynamic Variant queries.
 *
 * @since 1.0
 */
public final class VariantSpecification {

    private VariantSpecification() {
    }

    /**
     * Builds a dynamic specification based on search criteria.
     *
     * @param criteria the search criteria
     * @return specification for filtering variants
     */
    public static Specification<Variant> bySearchCriteria(VariantSearchCriteria criteria) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            criteria.projectId().ifPresent(
                    projectId -> predicates.add(criteriaBuilder.equal(root.get("project").get("id"), projectId)));

            criteria.search().ifPresent(search -> {
                if (!search.isBlank()) {
                    String pattern = "%" + search.toLowerCase() + "%";
                    predicates.add(
                            criteriaBuilder.or(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), pattern),
                                    criteriaBuilder.like(criteriaBuilder.lower(root.get("code")), pattern)));
                }
            });

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
