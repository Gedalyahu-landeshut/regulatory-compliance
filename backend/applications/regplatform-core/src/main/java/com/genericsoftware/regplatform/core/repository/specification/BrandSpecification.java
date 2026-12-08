package com.genericsoftware.regplatform.core.repository.specification;

import com.genericsoftware.regplatform.core.domain.brand.Brand;
import com.genericsoftware.regplatform.core.dto.brand.BrandSearchCriteria;
import com.genericsoftware.regplatform.core.dto.common.TextSearchOperator;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * JPA Specifications for dynamic Brand queries.
 *
 * <p>
 * Supports text search on brand name / brand code, filter by brand type, and archive visibility.
 *
 * @since 1.0
 */
public final class BrandSpecification {

    private static final String ARCHIVED_STATUS_NAME = "Archived";

    private BrandSpecification() {
    }

    /**
     * Build a dynamic specification based on search criteria.
     *
     * @param criteria the search criteria
     * @return specification for filtering brands
     */
    public static Specification<Brand> bySearchCriteria(BrandSearchCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            criteria.text().ifPresent(text -> {
                if (!text.isBlank()) {
                    TextSearchOperator operator = criteria.textOperator().orElse(TextSearchOperator.CONTAINS);
                    String pattern = operator.applyPattern(text.toLowerCase());
                    Predicate byName = cb.like(cb.lower(root.get("name")), pattern);
                    Predicate byCode = cb.like(cb.lower(root.get("brandCode")), pattern);
                    predicates.add(cb.or(byName, byCode));
                }
            });

            criteria.brandTypeId()
                    .ifPresent(typeId -> predicates.add(cb.equal(root.get("brandType").get("id"), typeId)));

            boolean includeArchived = criteria.includeArchived().orElse(false);
            if (!includeArchived) {
                predicates.add(
                        cb.notEqual(cb.lower(root.get("brandStatus").get("name")), ARCHIVED_STATUS_NAME.toLowerCase()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
