package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.BatchAuditEntryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.BatchResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.ChangeBatchStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateBatchIdentificationRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateBatchNotesRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateBatchStockRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.ReleaseUnderConcessionRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawmaterialBatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for top-level batch mutation endpoints (MP-604), keyed by batch id alone.
 *
 * <p>
 * These are the paths the frontend's {@code api/batches.ts} and {@code api/batch-analyses.ts} call directly
 * ({@code /v1/batches/{id}/stock}, {@code /v1/batches/{id}/identification}, {@code /v1/batches/{id}/notes},
 * {@code /v1/batches/{id}/status}, {@code /v1/batches/{id}/concession}, {@code DELETE /v1/batches/{id}}). They were
 * chosen to match the mock markers each of those domains carried before its flip, so neither flip changed a path.
 *
 * <p>
 * These endpoints do not scope to a raw material in the path, so each delegates to the service using the batch's own
 * {@code rawmaterialId} looked up from the id — the service still enforces existence via {@code findById}.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/batches")
@RequiredArgsConstructor
public class BatchController {

    private final RawmaterialBatchService service;

    /**
     * Retrieves a single batch by id.
     *
     * @param id the batch ID
     * @return 200 OK with the batch
     */
    @GetMapping("/{id}")
    public ResponseEntity<BatchResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getByIdOnly(id));
    }

    /**
     * Retrieves a batch's audit trail, most recent event first.
     *
     * @param id the batch ID
     * @return 200 OK with the audit entries
     */
    @GetMapping("/{id}/audit-trail")
    public ResponseEntity<List<BatchAuditEntryResponse>> getAuditTrail(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getAuditTrail(id));
    }

    /**
     * Updates a batch's stock (quantity, unit, expiration, retest date).
     *
     * @param id the batch ID
     * @param request the stock update request
     * @return 200 OK with the updated batch
     */
    @PatchMapping("/{id}/stock")
    public ResponseEntity<BatchResponse> updateStock(@PathVariable UUID id,
            @Valid @RequestBody UpdateBatchStockRequest request) {
        return ResponseEntity.ok(service.updateStockByBatchId(id, request));
    }

    /**
     * Updates a batch's identification fields (supplier lot no., internal lot no., supplier, receipt date).
     *
     * @param id the batch ID
     * @param request the identification update request
     * @return 200 OK with the updated batch
     */
    @PatchMapping("/{id}/identification")
    public ResponseEntity<BatchResponse> updateIdentification(@PathVariable UUID id,
            @Valid @RequestBody UpdateBatchIdentificationRequest request) {
        return ResponseEntity.ok(service.updateIdentificationByBatchId(id, request));
    }

    /**
     * Updates a batch's notes.
     *
     * @param id the batch ID
     * @param request the notes update request
     * @return 200 OK with the updated batch
     */
    @PatchMapping("/{id}/notes")
    public ResponseEntity<BatchResponse> updateNotes(@PathVariable UUID id,
            @Valid @RequestBody UpdateBatchNotesRequest request) {
        return ResponseEntity.ok(service.updateNotesByBatchId(id, request));
    }

    /**
     * Changes a batch's status.
     *
     * @param id the batch ID
     * @param request the status-change request
     * @return 200 OK with the updated batch
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<BatchResponse> changeStatus(@PathVariable UUID id,
            @Valid @RequestBody ChangeBatchStatusRequest request) {
        return ResponseEntity.ok(service.changeStatusByBatchId(id, request));
    }

    /**
     * Releases a batch despite a non-conformity, recording the mandatory justification (MP-689 AC8).
     *
     * <p>
     * Returns the batch itself rather than a separate concession object: {@code releasedUnderConcession} and
     * {@code concessionReason} are fields of {@link BatchResponse}, so the caller needs no second read. The endpoint
     * also moves the batch to {@code RELEASED} in the same transaction.
     *
     * @param id the batch ID
     * @param request the mandatory concession reason
     * @return 200 OK with the updated batch
     */
    @PatchMapping("/{id}/concession")
    public ResponseEntity<BatchResponse> releaseUnderConcession(@PathVariable UUID id,
            @Valid @RequestBody ReleaseUnderConcessionRequest request) {
        return ResponseEntity.ok(service.releaseUnderConcession(id, request));
    }

    /**
     * Deletes a batch.
     *
     * @param id the batch ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteByBatchId(id);
        return ResponseEntity.noContent().build();
    }
}
