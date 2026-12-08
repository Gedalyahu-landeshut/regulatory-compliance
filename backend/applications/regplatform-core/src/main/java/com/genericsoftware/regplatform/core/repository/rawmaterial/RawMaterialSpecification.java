package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialDescription;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ChemicalCategory;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialSearchCriteria;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA Specifications for dynamic RawMaterial queries.
 *
 * <p>
 * Supports flexible search criteria including:
 * <ul>
 * <li>Global search across commercial name, description, details of origins and manufacturing process - NOT INCI names
 * nor CAS numbers</li>
 * <li>Specific field filters (commercial name, category, product type, dates)</li>
 * <li>Quick filter presets (active, natural, recent, cosmetic, high-score)</li>
 * </ul>
 *
 * <p>
 * All methods are static; instantiation is prevented.
 *
 * @since 1.0
 */
public final class RawMaterialSpecification {

    private RawMaterialSpecification() {
        // Prevent instantiation
    }

    /**
     * Builds a specification from raw material search criteria.
     *
     * <p>
     * Supports:
     * <ul>
     * <li><strong>Global search</strong>: Searches commercial name, description, details of origins and manufacturing
     * process. It does NOT search INCI names or CAS numbers.</li>
     * <li><strong>Advanced filters</strong>: Chemical category, product type, launch date range</li>
     * <li><strong>Quick presets</strong>: active, natural, recent, cosmetic, high-score</li>
     * </ul>
     *
     * <p>
     * Example - Global search:
     * 
     * <pre>
     * var criteria = RawMaterialSearchCriteria.globalSearch("titanium");
     * var spec = RawMaterialSpecification.bySearchCriteria(criteria);
     * var results = repository.findAll(spec, pageable);
     * </pre>
     *
     * <p>
     * Example - Advanced search:
     * 
     * <pre>
     * var criteria = new RawMaterialSearchCriteria(Optional.empty(), Optional.of("Glycerin"), Optional.of(categoryId),
     *         Optional.of(productTypeId), Optional.of(LocalDate.now().minusMonths(6)), Optional.of(LocalDate.now()),
     *         Optional.empty());
     * var spec = RawMaterialSpecification.bySearchCriteria(criteria);
     * var results = repository.findAll(spec, pageable);
     * </pre>
     *
     * @param criteria the search criteria containing optional filter fields
     * @return a Specification that can be used with JpaSpecificationExecutor
     */
    public static Specification<RawMaterial> bySearchCriteria(RawMaterialSearchCriteria criteria) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Apply preset filters first (they can be combined with other filters)
            criteria.preset().ifPresent(preset -> {
                switch (preset.toLowerCase()) {
                    case "recent" -> {
                        // Materials launched in last 6 months
                        Join<RawMaterial, RawMaterialDescription> descJoin =
                                root.join("rawMaterialDescription", JoinType.LEFT);
                        LocalDate sixMonthsAgo = LocalDate.now().minusMonths(6);
                        predicates.add(criteriaBuilder.greaterThanOrEqualTo(descJoin.get("launchDate"), sixMonthsAgo));
                    }
                    case "cosmetic" -> {
                        // Materials with "Cosmetic" in category name
                        Join<RawMaterial, ChemicalCategory> categoryJoin = root.join("chemicalCategory", JoinType.LEFT);
                        predicates.add(
                                criteriaBuilder.like(criteriaBuilder.lower(categoryJoin.get("name")), "%cosmetic%"));
                    }
                    case "natural" -> {
                        // Materials with "natural" in details of origins
                        predicates.add(
                                criteriaBuilder.like(criteriaBuilder.lower(root.get("detailsOfOrigins")), "%natural%"));
                    }
                    case "active" -> {
                        // Recently launched materials (same as "recent" preset)
                        Join<RawMaterial, RawMaterialDescription> descJoin =
                                root.join("rawMaterialDescription", JoinType.LEFT);
                        LocalDate sixMonthsAgo = LocalDate.now().minusMonths(6);
                        predicates.add(criteriaBuilder.greaterThanOrEqualTo(descJoin.get("launchDate"), sixMonthsAgo));
                    }
                    // "high-score" preset would require health score field - not implemented yet
                }
            });

            // Global search (searches across multiple fields with OR condition)
            criteria.globalSearch().ifPresent(searchTerm -> {
                String lowerSearchTerm = "%" + searchTerm.toLowerCase() + "%";

                // Join with description to search its free-text description (no INCI or CAS field is searched here)
                Join<RawMaterial, RawMaterialDescription> descJoin = root.join("rawMaterialDescription", JoinType.LEFT);

                Predicate commercialNameMatch =
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("commercialName")), lowerSearchTerm);

                Predicate descriptionMatch =
                        criteriaBuilder.like(criteriaBuilder.lower(descJoin.get("description")), lowerSearchTerm);

                Predicate detailsOfOriginsMatch =
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("detailsOfOrigins")), lowerSearchTerm);

                Predicate manufacturingProcessMatch =
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("manufacturingProcess")), lowerSearchTerm);

                // Combine with OR
                predicates.add(criteriaBuilder.or(commercialNameMatch, descriptionMatch, detailsOfOriginsMatch,
                        manufacturingProcessMatch));
            });

            // Specific field filters (AND conditions)
            criteria.commercialName().ifPresent(name -> predicates.add(criteriaBuilder
                    .like(criteriaBuilder.lower(root.get("commercialName")), "%" + name.toLowerCase() + "%")));

            criteria.chemicalCategoryId().ifPresent(categoryId -> predicates
                    .add(criteriaBuilder.equal(root.get("chemicalCategory").get("id"), categoryId)));

            // Product type filter (requires join with description)
            criteria.productTypeId().ifPresent(productTypeId -> {
                Join<RawMaterial, RawMaterialDescription> descJoin = root.join("rawMaterialDescription", JoinType.LEFT);
                predicates.add(criteriaBuilder.equal(descJoin.get("productType").get("id"), productTypeId));
            });

            // Launch date range filters (require join with description)
            if (criteria.launchDateFrom().isPresent() || criteria.launchDateTo().isPresent()) {
                Join<RawMaterial, RawMaterialDescription> descJoin = root.join("rawMaterialDescription", JoinType.LEFT);

                criteria.launchDateFrom().ifPresent(dateFrom -> predicates
                        .add(criteriaBuilder.greaterThanOrEqualTo(descJoin.get("launchDate"), dateFrom)));

                criteria.launchDateTo().ifPresent(dateTo -> predicates
                        .add(criteriaBuilder.lessThanOrEqualTo(descJoin.get("launchDate"), dateTo)));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
