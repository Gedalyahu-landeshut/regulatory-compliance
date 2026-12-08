package com.genericsoftware.regplatform.core.repository.specification;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.dto.common.TextSearchOperator;
import com.genericsoftware.regplatform.core.dto.inventory.inci.InciSearchCriteria;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import java.util.ArrayList;
import java.util.List;

public final class InciSpecification {

    private InciSpecification() {
    }

    /**
     * Build search specification with smart parameter override logic.
     *
     * <p>
     * The text parameter searches globally across all fields (name, annexReference, usMonograph, comment, and inventory
     * sources). However, if specific inventory source parameters are provided, they override the global text search for
     * those fields.
     *
     * <p>
     * Examples:
     * <ul>
     * <li>text="water" → Searches "water" in ALL 6 fields</li>
     * <li>text="water", usInventorySource="FDA" → Searches "water" in 5 fields (excludes usInventorySource), US must
     * match "FDA"</li>
     * <li>text="water", usInventorySource="FDA", euInventorySource="ECHA" → Searches "water" in 4 fields (name, annex,
     * monograph, comment), US="FDA", EU="ECHA"</li>
     * </ul>
     *
     * @param criteria the search criteria with optional text and inventory source filters
     * @return Specification for querying INCI records
     * @since 1.0
     */
    public static Specification<Inci> bySearchCriteria(InciSearchCriteria criteria) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            criteria.text().ifPresent(text -> {
                // Extract operator with default to STARTS_WITH
                TextSearchOperator operator = criteria.textOperator().orElse(TextSearchOperator.STARTS_WITH);
                String searchPattern = operator.applyPattern(text.toLowerCase());
                List<Predicate> textPredicates = new ArrayList<>();

                // Always search in core fields
                textPredicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), searchPattern));
                textPredicates
                        .add(criteriaBuilder.like(criteriaBuilder.lower(root.get("annexReference")), searchPattern));
                textPredicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("usMonograph")), searchPattern));
                textPredicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("comment")), searchPattern));

                // Add inventory sources to global search ONLY if not overridden by specific parameters
                if (criteria.usInventorySource().isEmpty()) {
                    textPredicates.add(
                            criteriaBuilder.like(criteriaBuilder.lower(root.get("usInventorySource")), searchPattern));
                }
                if (criteria.euInventorySource().isEmpty()) {
                    textPredicates.add(
                            criteriaBuilder.like(criteriaBuilder.lower(root.get("euInventorySource")), searchPattern));
                }

                predicates.add(criteriaBuilder.or(textPredicates.toArray(new Predicate[0])));
            });

            // Specific US inventory filter (overrides global text for this field)
            criteria.usInventorySource().ifPresent(source -> predicates.add(criteriaBuilder
                    .like(criteriaBuilder.lower(root.get("usInventorySource")), "%" + source.toLowerCase() + "%")));

            // Specific EU inventory filter (overrides global text for this field)
            criteria.euInventorySource().ifPresent(source -> predicates.add(criteriaBuilder
                    .like(criteriaBuilder.lower(root.get("euInventorySource")), "%" + source.toLowerCase() + "%")));

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Build specification to search ONLY by INCI name.
     *
     * <p>
     * This method performs a case-insensitive partial match on the name field only, unlike bySearchCriteria which
     * searches across multiple fields (name, annexReference, usMonograph, comment, and inventory sources).
     *
     * @param name the name to search for (case-insensitive, partial match)
     * @return Specification for querying INCI records by name only
     * @since 1.0
     */
    public static Specification<Inci> byName(String name) {
        return (root, query, criteriaBuilder) -> {
            String searchPattern = "%" + name.toLowerCase() + "%";
            return criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), searchPattern);
        };
    }
}
