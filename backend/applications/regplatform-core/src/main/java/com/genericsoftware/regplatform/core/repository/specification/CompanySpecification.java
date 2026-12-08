package com.genericsoftware.regplatform.core.repository.specification;

import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.dto.common.TextSearchOperator;
import com.genericsoftware.regplatform.core.dto.company.CompanySearchCriteria;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * JPA Specifications for dynamic Company queries.
 *
 * <p>
 * Supports text search on company name and filtering by company type IDs.
 *
 * @since 1.0
 */
public final class CompanySpecification {

    private CompanySpecification() {
    }

    /**
     * Build a dynamic specification based on search criteria.
     *
     * <p>
     * Supports:
     * <ul>
     * <li>Text search on company name with configurable operator (STARTS_WITH or CONTAINS)</li>
     * <li>Filter by company type IDs using JOIN + IN on the many-to-many assignment table</li>
     * <li>Filter by active status</li>
     * </ul>
     *
     * @param criteria the search criteria
     * @return specification for filtering companies
     */
    public static Specification<Company> bySearchCriteria(CompanySearchCriteria criteria) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Text search on company name
            criteria.text().ifPresent(text -> {
                TextSearchOperator operator = criteria.textOperator().orElse(TextSearchOperator.STARTS_WITH);
                String searchPattern = operator.applyPattern(text.toLowerCase());
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), searchPattern));
            });

            // Filter by company type IDs
            criteria.companyTypeIds().ifPresent(ids -> {
                if (!ids.isEmpty()) {
                    predicates.add(root.join("companyTypes").get("id").in(ids));
                    query.distinct(true);
                }
            });

            // Filter by active status
            criteria.active().ifPresent(active -> predicates.add(criteriaBuilder.equal(root.get("active"), active)));

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
