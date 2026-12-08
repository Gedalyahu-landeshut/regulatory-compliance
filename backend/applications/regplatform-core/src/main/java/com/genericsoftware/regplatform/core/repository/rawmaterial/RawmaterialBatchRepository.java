package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for RawmaterialBatch entities.
 *
 * <p>
 * Provides data access for the Batches &amp; Stock tab (MP-604), including the per-raw-material listing and the
 * candidate scan used by the scheduled expiry job.
 *
 * @since 1.0
 */
@Repository
public interface RawmaterialBatchRepository
        extends JpaRepository<RawmaterialBatch, UUID>, JpaSpecificationExecutor<RawmaterialBatch> {

    /**
     * Finds all batches for a raw material, most recently received first.
     *
     * @param rawmaterialId the raw material ID
     * @return list of batches for the given raw material
     */
    List<RawmaterialBatch> findAllByRawmaterialIdOrderByReceiptDateDesc(UUID rawmaterialId);

    /**
     * Finds all batches for a set of raw material IDs.
     *
     * <p>
     * Used to load batches for several raw materials in one query rather than per row.
     *
     * @param rawmaterialIds the raw material IDs
     * @return list of batches for the given raw materials
     */
    List<RawmaterialBatch> findAllByRawmaterialIdIn(Collection<UUID> rawmaterialIds);

    /**
     * Finds a batch by ID scoped to its raw material.
     *
     * <p>
     * Used by nested endpoints so a batch belonging to another raw material surfaces as a 404 rather than being served
     * under the wrong parent.
     *
     * @param id the batch ID
     * @param rawmaterialId the raw material ID
     * @return optional containing the batch if it belongs to the raw material
     */
    Optional<RawmaterialBatch> findByIdAndRawmaterialId(UUID id, UUID rawmaterialId);

    /**
     * Checks whether a batch belongs to a given raw material.
     *
     * @param id the batch ID
     * @param rawmaterialId the raw material ID
     * @return true if the batch belongs to the raw material
     */
    boolean existsByIdAndRawmaterialId(UUID id, UUID rawmaterialId);

    /**
     * Checks if a batch with the given internal lot number already exists for a raw material.
     *
     * @param rawmaterialId the raw material ID
     * @param internalLotNo the internal lot number
     * @return true if such a batch exists
     */
    boolean existsByRawmaterialIdAndInternalLotNo(UUID rawmaterialId, String internalLotNo);

    /**
     * Checks if a batch with the given internal lot number exists for a raw material, excluding a specific ID.
     *
     * <p>
     * Used during updates to avoid flagging the record being updated as its own duplicate.
     *
     * @param rawmaterialId the raw material ID
     * @param internalLotNo the internal lot number
     * @param id the ID to exclude from the check
     * @return true if a duplicate exists (excluding the given ID)
     */
    boolean existsByRawmaterialIdAndInternalLotNoAndIdNot(UUID rawmaterialId, String internalLotNo, UUID id);

    /**
     * Finds batches whose expiration date has passed and that are not already in the given status.
     *
     * <p>
     * Backs the daily scheduled expiry job (MP-604 §8.1): the caller resolves the {@code EXPIRED} batch status id via
     * {@code BatchStatusRepository.findByCode("EXPIRED")} and passes it here, so the job neither hardcodes an id nor
     * re-processes batches it already expired. Batches with no expiration date are excluded by the {@code
     * expirationDate < :asOfDate} predicate. Served by {@code idx_rawmaterial_batch_expiration_date}.
     *
     * @param asOfDate batches expiring strictly before this date are returned (typically today)
     * @param excludedStatusId the id of the EXPIRED batch status, whose batches are skipped
     * @return list of batches that need to be transitioned to EXPIRED
     */
    @Query("""
            SELECT b FROM RawmaterialBatch b
            WHERE b.expirationDate < :asOfDate AND b.batchStatusId <> :excludedStatusId
            """)
    List<RawmaterialBatch> findExpiryCandidates(@Param("asOfDate") LocalDate asOfDate,
            @Param("excludedStatusId") UUID excludedStatusId);

    /**
     * Counts batches referencing a given batch status.
     *
     * <p>
     * Used before deleting or deactivating an admin-managed status (MP-647) so the service can refuse with a precise
     * business error rather than surfacing a raw foreign-key violation.
     *
     * @param batchStatusId the batch status ID
     * @return number of batches using the status
     */
    long countByBatchStatusId(UUID batchStatusId);

    /**
     * Loads a batch with its status in ONE query. Used when a formula line picks a batch (MP-690 AC20), whose response
     * renders the batch's status code, label and colour.
     *
     * @param id the batch id
     * @return the batch with its status initialised, if it exists
     */
    @Query("SELECT b FROM RawmaterialBatch b LEFT JOIN FETCH b.batchStatus WHERE b.id = :id")
    Optional<RawmaterialBatch> findWithStatusById(@Param("id") UUID id);
}
