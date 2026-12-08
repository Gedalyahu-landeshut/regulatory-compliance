package com.genericsoftware.regplatform.core.repository.specification;

import com.genericsoftware.regplatform.core.domain.rawmaterial.DocumentStatus;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialDocument;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialDocumentSearchCriteria;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * JPA Specification for dynamic filtering of RawMaterialDocument entities.
 *
 * <p>
 * Provides flexible filtering by document type, language, status, and expiration date ranges.
 * </p>
 *
 * @since 1.0
 */
public final class RawMaterialDocumentSpecification {

    private RawMaterialDocumentSpecification() {
        // Prevent instantiation
    }

    /**
     * Creates a specification from search criteria.
     *
     * @param criteria the search criteria
     * @return JPA specification for dynamic queries
     */
    public static Specification<RawMaterialDocument> withCriteria(RawMaterialDocumentSearchCriteria criteria) {
        return withFilters(criteria.rawMaterialId(), criteria.documentTypeId(), criteria.languageCode(),
                criteria.status(), criteria.expiringAfter(), criteria.expiringBefore());
    }

    /**
     * Creates a specification with the provided filter criteria.
     *
     * @param rawMaterialId raw material ID (required)
     * @param documentTypeId document type ID (optional)
     * @param languageCode language code (optional)
     * @param status document status (optional)
     * @param expirationDateFrom expiration date range start (optional)
     * @param expirationDateTo expiration date range end (optional)
     * @return JPA specification for dynamic queries
     */
    public static Specification<RawMaterialDocument> withFilters(UUID rawMaterialId, UUID documentTypeId,
            String languageCode, DocumentStatus status, LocalDate expirationDateFrom, LocalDate expirationDateTo) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Always filter by raw material if provided
            if (rawMaterialId != null) {
                predicates.add(criteriaBuilder.equal(root.get("rawMaterialId"), rawMaterialId));
            }

            // Document type filter
            if (documentTypeId != null) {
                predicates.add(criteriaBuilder.equal(root.get("documentType").get("id"), documentTypeId));
            }

            // Language filter
            if (languageCode != null && !languageCode.isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("language").get("code"), languageCode));
            }

            // Status filter
            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }

            // Expiration date range filter
            if (expirationDateFrom != null) {
                predicates.add(
                        criteriaBuilder.greaterThanOrEqualTo(root.get("documentExpirationDate"), expirationDateFrom));
            }
            if (expirationDateTo != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("documentExpirationDate"), expirationDateTo));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
