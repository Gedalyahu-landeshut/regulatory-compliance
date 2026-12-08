package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link RawmaterialBatchAnalysis} entities (MP-689).
 *
 * <p>
 * There is deliberately no {@code JpaSpecificationExecutor} here: the feature performs no dynamic search. The single
 * read the UI needs is "every analysis recorded on any batch of this raw material", which the design (§4.1) fixes as
 * one call returning the full result rows rather than a summary read plus a detail read.
 *
 * @since 4.5
 */
@Repository
public interface RawmaterialBatchAnalysisRepository extends JpaRepository<RawmaterialBatchAnalysis, UUID> {

    /**
     * Returns every analysis recorded against any batch of a raw material, newest first.
     *
     * <p>
     * There is no {@code rawmaterial_id} column on the analysis — it would be a derivable column with two writers — so
     * this joins the batch and filters its existing indexed {@code rawmaterial_id}. Ordering is explicit because the
     * card stack renders newest first and a query without {@code ORDER BY} has no defined order.
     *
     * @param rawMaterialId the raw material ID
     * @return the analyses, ordered by analysis date then record creation, both descending
     */
    @Query("""
            SELECT a FROM RawmaterialBatchAnalysis a
            JOIN a.batch b
            WHERE b.rawmaterialId = :rawMaterialId
            ORDER BY a.analysisDate DESC, a.createdDate DESC
            """)
    List<RawmaterialBatchAnalysis> findByRawMaterialId(@Param("rawMaterialId") UUID rawMaterialId);

    /**
     * Returns every analysis recorded on one batch, newest first.
     *
     * @param batchId the batch ID
     * @return the batch's analyses, ordered by analysis date then record creation, both descending
     */
    List<RawmaterialBatchAnalysis> findByBatchIdOrderByAnalysisDateDescCreatedDateDesc(UUID batchId);

    /**
     * Checks whether any analysis references a batch analysis type.
     *
     * <p>
     * Backs the service-level pre-check for the {@code fk_rm_batch_analysis_type} {@code ON DELETE RESTRICT} edge, so
     * deleting a referenced type surfaces as a precise 409 rather than a raw integrity violation.
     *
     * @param analysisTypeId the batch analysis type ID
     * @return {@code true} if at least one analysis uses the type
     */
    boolean existsByAnalysisTypeId(UUID analysisTypeId);
}
