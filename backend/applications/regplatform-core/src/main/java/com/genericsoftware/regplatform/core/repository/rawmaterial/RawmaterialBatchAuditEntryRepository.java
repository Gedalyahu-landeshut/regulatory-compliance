package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAuditEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for RawmaterialBatchAuditEntry entities.
 *
 * <p>
 * The batch audit trail is append-only: entries are inserted by the service when a batch changes and are never updated.
 * They are removed only by the database cascade when their parent batch is deleted.
 *
 * @since 1.0
 */
@Repository
public interface RawmaterialBatchAuditEntryRepository extends JpaRepository<RawmaterialBatchAuditEntry, UUID> {

    /**
     * Finds the full audit trail for a batch, most recent event first.
     *
     * <p>
     * Returns the whole trail unpaginated, matching MP-604 §7 which displays the history for a single batch in one
     * panel. Served by {@code idx_rawmaterial_batch_audit_entry_batch_id_date}.
     *
     * @param batchId the batch ID
     * @return the batch's audit entries, most recent first
     */
    List<RawmaterialBatchAuditEntry> findByBatchIdOrderByEventDateDesc(UUID batchId);

    /**
     * Counts the audit entries recorded for a batch.
     *
     * @param batchId the batch ID
     * @return number of audit entries for the batch
     */
    long countByBatchId(UUID batchId);
}
