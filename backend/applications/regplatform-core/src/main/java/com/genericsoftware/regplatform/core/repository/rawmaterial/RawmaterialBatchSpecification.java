package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatch;
import com.genericsoftware.regplatform.core.dto.rawmaterial.BatchSearchCriteria;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * JPA Specification for dynamic RawmaterialBatch list filters (MP-604).
 *
 * <p>
 * Always scopes to a single raw material — the batches list is nested under
 * {@code /v1/raw-materials/{rawMaterialId}/batches} and is never queried across raw materials.
 *
 * @since 1.0
 */
public final class RawmaterialBatchSpecification {

    private RawmaterialBatchSpecification() {
    }

    /**
     * Builds a dynamic specification scoped to one raw material, with optional search/site/status filters layered on
     * top. A filter the caller omitted contributes no predicate.
     *
     * @param rawMaterialId the raw material the batches must belong to
     * @param criteria the optional search/site/status filters
     * @return specification for filtering batches
     */
    public static Specification<RawmaterialBatch> forRawMaterial(UUID rawMaterialId, BatchSearchCriteria criteria) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("rawmaterialId"), rawMaterialId));

            criteria.search().ifPresent(search -> {
                if (!search.isBlank()) {
                    String pattern = "%" + search.toLowerCase() + "%";
                    predicates.add(criteriaBuilder.or(
                            criteriaBuilder.like(criteriaBuilder.lower(root.get("supplierLotNo")), pattern),
                            criteriaBuilder.like(criteriaBuilder.lower(root.get("internalLotNo")), pattern)));
                }
            });

            criteria.siteId().ifPresent(siteId -> predicates.add(criteriaBuilder.equal(root.get("siteId"), siteId)));

            criteria.statusId()
                    .ifPresent(statusId -> predicates.add(criteriaBuilder.equal(root.get("batchStatusId"), statusId)));

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
