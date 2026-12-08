package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatch;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAuditEntry;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSite;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchAuditEventType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.dto.rawmaterial.BatchAuditEntryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.BatchResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.BatchSearchCriteria;
import com.genericsoftware.regplatform.core.dto.rawmaterial.ChangeBatchStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateBatchRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateBatchIdentificationRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateBatchNotesRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateBatchStockRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateSiteDefaultSupplierRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.ReleaseUnderConcessionRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawmaterialBatchMapper;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.formula.FormulaPhaseLineRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchAuditEntryRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchSpecification;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSiteRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.BatchAuditEventTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.BatchStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitRepository;
import com.genericsoftware.regplatform.core.util.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Service for managing raw material batches and their stock/audit trail (MP-604).
 *
 * <p>
 * Every mutating action here writes at least one {@link RawmaterialBatchAuditEntry} with a fully pre-rendered,
 * human-readable {@code description} (names resolved, never raw ids) per MP-604 §7 — this mirrors the frontend mock's
 * {@code api/batches.ts}, which is the source of truth for the exact wording and per-field granularity this service
 * reproduces server-side.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawmaterialBatchService {

    private static final String EVENT_CREATED = "CREATED";
    private static final String EVENT_STATUS_CHANGED = "STATUS_CHANGED";
    private static final String EVENT_QUANTITY_UPDATED = "QUANTITY_UPDATED";
    private static final String EVENT_EXPIRATION_UPDATED = "EXPIRATION_UPDATED";
    private static final String EVENT_RETEST_UPDATED = "RETEST_UPDATED";
    private static final String EVENT_NOTES_UPDATED = "NOTES_UPDATED";
    private static final String EVENT_IDENTIFICATION_UPDATED = "IDENTIFICATION_UPDATED";
    private static final String EVENT_SITECODE_SUPPLIER_UPDATED = "SITECODE_SUPPLIER_UPDATED";
    private static final String EVENT_RELEASED_UNDER_CONCESSION = "RELEASED_UNDER_CONCESSION";

    /** The status a release — under concession or otherwise — puts a batch into. */
    private static final String STATUS_RELEASED = "RELEASED";

    /** The system-managed status only {@link #expireOverdueBatches()} may assign. */
    private static final String STATUS_EXPIRED = "EXPIRED";

    private static final String NO_VALUE_PLACEHOLDER = "—";

    private final RawmaterialBatchRepository repository;
    private final RawmaterialBatchAuditEntryRepository auditRepository;
    private final RawMaterialRepository rawMaterialRepository;
    private final SiteReferenceDataRepository siteRepository;
    private final CompanyRepository companyRepository;
    private final BatchStatusRepository batchStatusRepository;
    private final BatchAuditEventTypeRepository eventTypeRepository;
    private final RawmaterialSiteRepository rawmaterialSiteRepository;
    private final UnitRepository unitRepository;
    private final FormulaPhaseLineRepository formulaPhaseLineRepository;

    /**
     * Lists every batch for a raw material, most recently received first, with optional search/site/status filters.
     *
     * <p>
     * Expired batches are always included — hiding them is a client display concern (MP-604 spec).
     *
     * @param rawMaterialId the raw material ID
     * @param criteria the optional search/site/status filters
     * @return the matching batches
     * @throws ResourceNotFoundException if the raw material does not exist
     */
    @Transactional(readOnly = true)
    public List<BatchResponse> list(UUID rawMaterialId, BatchSearchCriteria criteria) {
        log.debug("Listing batches for raw material ID: {}", rawMaterialId);
        requireRawMaterial(rawMaterialId);
        return RawmaterialBatchMapper.toResponseList(
                repository.findAll(RawmaterialBatchSpecification.forRawMaterial(rawMaterialId, criteria)).stream()
                        .sorted((a, b) -> b.getReceiptDate().compareTo(a.getReceiptDate())).toList());
    }

    /**
     * Retrieves a single batch scoped to its raw material.
     *
     * @param rawMaterialId the raw material ID
     * @param batchId the batch ID
     * @return the batch response
     * @throws ResourceNotFoundException if no such batch exists for that raw material
     */
    @Transactional(readOnly = true)
    public BatchResponse getById(UUID rawMaterialId, UUID batchId) {
        return RawmaterialBatchMapper.toResponse(requireBatch(rawMaterialId, batchId));
    }

    /**
     * Retrieves a single batch by id alone, for the top-level {@code /v1/batches/{id}} endpoints.
     *
     * @param batchId the batch ID
     * @return the batch response
     * @throws ResourceNotFoundException if no such batch exists
     */
    @Transactional(readOnly = true)
    public BatchResponse getByIdOnly(UUID batchId) {
        return RawmaterialBatchMapper.toResponse(requireBatchById(batchId));
    }

    /**
     * Retrieves the audit trail for a batch, most recent event first.
     *
     * @param batchId the batch ID
     * @return the batch's audit entries
     */
    @Transactional(readOnly = true)
    public List<BatchAuditEntryResponse> getAuditTrail(UUID batchId) {
        return RawmaterialBatchMapper.toAuditResponseList(auditRepository.findByBatchIdOrderByEventDateDesc(batchId));
    }

    /**
     * Creates a new batch.
     *
     * <p>
     * Applies the §8.2 internal-lot default (blank/omitted {@code internalLotNo} becomes {@code supplierLotNo}) and
     * rejects a {@code statusId} that resolves to a {@code system}-managed status (only {@code EXPIRED} today).
     *
     * @param rawMaterialId the raw material ID
     * @param request the create request
     * @return the created batch response
     * @throws ResourceNotFoundException if the raw material, site, supplier, status, or unit do not exist
     * @throws BusinessRuleException if the requested status is system-managed, the referenced unit is inactive, or a
     * quantity is supplied without a unit (MP-604 §5.2)
     */
    public BatchResponse create(UUID rawMaterialId, CreateBatchRequest request) {
        log.info("Creating batch for raw material ID: {}", rawMaterialId);

        requireRawMaterial(rawMaterialId);
        Site site = requireSite(request.siteId());
        Company supplier = requireSupplier(request.supplierId());
        BatchStatus status = requireBatchStatus(request.statusId());
        rejectSystemStatus(status);
        requireUnitIfQuantityPresent(request.qtyInitial(), request.unitId());

        String internalLotNo = defaultInternalLotNo(request.internalLotNo(), request.supplierLotNo());

        RawmaterialBatch entity =
                RawmaterialBatchMapper.toEntity(request, rawMaterialId, internalLotNo, status.getId());
        RawmaterialBatch saved = repository.save(entity);
        saved.setSite(site);
        saved.setSupplier(supplier);
        saved.setBatchStatus(status);

        String description = "Batch created — status %s, supplier %s, site %s, received %s."
                .formatted(status.getLabel(), supplier.getName(), site.getName(), saved.getReceiptDate());
        writeAuditEntry(saved.getId(), EVENT_CREATED, description, currentUser());

        log.info("Batch created with ID: {}", saved.getId());
        return RawmaterialBatchMapper.toResponse(saved);
    }

    /**
     * Updates a batch's stock (quantity, unit, expiration, retest date), applying the §6.3 baseline rule and writing
     * one audit entry per field that actually changed.
     *
     * @param rawMaterialId the raw material ID
     * @param batchId the batch ID
     * @param request the stock update request
     * @return the updated batch response
     * @throws ResourceNotFoundException if no such batch or unit exists for that raw material
     * @throws BusinessRuleException if the referenced unit is inactive, or a quantity is supplied without a unit
     * (MP-604 §5.2)
     */
    public BatchResponse updateStock(UUID rawMaterialId, UUID batchId, UpdateBatchStockRequest request) {
        log.info("Updating stock for batch ID: {}", batchId);

        RawmaterialBatch entity = requireBatch(rawMaterialId, batchId);
        String user = currentUser();
        requireUnitIfQuantityPresent(request.qtyAvailable(), request.unitId());

        // §6.3: the first time real stock is recorded for a batch with no initial quantity yet (null OR zero), that
        // quantity also becomes the initial quantity — the baseline the stock bar fills against. Once a positive
        // baseline exists, it is preserved so later edits read as consumption against the original amount.
        boolean isFirstStock = isZeroOrNull(entity.getQtyInitial()) && request.qtyAvailable() != null;

        if (!Objects.equals(entity.getQtyAvailable(), request.qtyAvailable())) {
            UUID resolvedUnitId = request.unitId() != null ? request.unitId() : entity.getUnitId();
            String unitCode = resolveUnitCode(resolvedUnitId);
            String unitSuffix = unitCode != null ? " " + unitCode : "";
            writeAuditEntry(batchId, EVENT_QUANTITY_UPDATED,
                    "Quantity updated from %s to %s%s.".formatted(formatQuantity(entity.getQtyAvailable()),
                            formatQuantity(request.qtyAvailable()), unitSuffix),
                    user);
        }
        if (!Objects.equals(entity.getExpirationDate(), request.expirationDate())) {
            writeAuditEntry(batchId, EVENT_EXPIRATION_UPDATED, "Expiration date modified from %s to %s."
                    .formatted(formatDate(entity.getExpirationDate()), formatDate(request.expirationDate())), user);
        }
        if (!Objects.equals(entity.getRetestDate(), request.retestDate())) {
            writeAuditEntry(batchId, EVENT_RETEST_UPDATED, "Retest date modified from %s to %s."
                    .formatted(formatDate(entity.getRetestDate()), formatDate(request.retestDate())), user);
        }

        entity.setQtyAvailable(request.qtyAvailable());
        if (isFirstStock) {
            entity.setQtyInitial(request.qtyAvailable());
        }
        entity.setUnitId(request.unitId());
        entity.setExpirationDate(request.expirationDate());
        entity.setRetestDate(request.retestDate());

        RawmaterialBatch saved = repository.save(entity);
        log.info("Stock updated for batch ID: {}", batchId);
        return RawmaterialBatchMapper.toResponse(reload(saved));
    }

    /**
     * Updates a batch's identification fields (supplier lot no., internal lot no., supplier, receipt date).
     *
     * <p>
     * Site is intentionally not part of this request: a batch is scoped to one site permanently.
     *
     * @param rawMaterialId the raw material ID
     * @param batchId the batch ID
     * @param request the identification update request
     * @return the updated batch response
     * @throws ResourceNotFoundException if no such batch or supplier exists
     */
    public BatchResponse updateIdentification(UUID rawMaterialId, UUID batchId,
            UpdateBatchIdentificationRequest request) {
        log.info("Updating identification for batch ID: {}", batchId);

        RawmaterialBatch entity = requireBatch(rawMaterialId, batchId);
        Company newSupplier = requireSupplier(request.supplierId());
        Company oldSupplier =
                entity.getSupplier() != null ? entity.getSupplier() : requireSupplier(entity.getSupplierId());

        String internalLotNo = defaultInternalLotNo(request.internalLotNo(), request.supplierLotNo());

        StringBuilder changes = new StringBuilder();
        if (!Objects.equals(entity.getSupplierLotNo(), request.supplierLotNo())) {
            appendChange(changes,
                    "supplier lot no. from %s to %s".formatted(entity.getSupplierLotNo(), request.supplierLotNo()));
        }
        if (!Objects.equals(entity.getInternalLotNo(), internalLotNo)) {
            appendChange(changes, "internal lot no. from %s to %s".formatted(entity.getInternalLotNo(), internalLotNo));
        }
        if (!Objects.equals(entity.getSupplierId(), request.supplierId())) {
            appendChange(changes, "supplier from %s to %s".formatted(oldSupplier.getName(), newSupplier.getName()));
        }
        if (!Objects.equals(entity.getReceiptDate(), request.receiptDate())) {
            appendChange(changes,
                    "receipt date from %s to %s".formatted(entity.getReceiptDate(), request.receiptDate()));
        }
        if (!changes.isEmpty()) {
            writeAuditEntry(batchId, EVENT_IDENTIFICATION_UPDATED, "Identification updated — " + changes + ".",
                    currentUser());
        }

        entity.setSupplierLotNo(request.supplierLotNo());
        entity.setInternalLotNo(internalLotNo);
        entity.setSupplierId(request.supplierId());
        entity.setReceiptDate(request.receiptDate());

        RawmaterialBatch saved = repository.save(entity);
        log.info("Identification updated for batch ID: {}", batchId);
        return RawmaterialBatchMapper.toResponse(reload(saved));
    }

    /**
     * Updates a batch's notes. The audit entry records only that notes changed, never the content (privacy, per
     * ticket).
     *
     * @param rawMaterialId the raw material ID
     * @param batchId the batch ID
     * @param request the notes update request
     * @return the updated batch response
     * @throws ResourceNotFoundException if no such batch exists for that raw material
     */
    public BatchResponse updateNotes(UUID rawMaterialId, UUID batchId, UpdateBatchNotesRequest request) {
        log.info("Updating notes for batch ID: {}", batchId);

        RawmaterialBatch entity = requireBatch(rawMaterialId, batchId);
        if (!Objects.equals(entity.getNotes(), request.notes())) {
            writeAuditEntry(batchId, EVENT_NOTES_UPDATED, "Notes updated.", currentUser());
        }
        entity.setNotes(request.notes());

        RawmaterialBatch saved = repository.save(entity);
        log.info("Notes updated for batch ID: {}", batchId);
        return RawmaterialBatchMapper.toResponse(reload(saved));
    }

    /**
     * Changes a batch's status through the manual status-change endpoint.
     *
     * <p>
     * The system-managed {@code EXPIRED} status can never be set here — only {@link #expireOverdueBatches()} may assign
     * it. An audit entry is written only when the status actually differs from the current one.
     *
     * <p>
     * <strong>A status that revokes the release also revokes the concession (MP-689 §3.5).</strong> Moving a batch
     * released under concession to anything other than {@code RELEASED} or {@code EXPIRED} clears both concession
     * columns in the same update — otherwise the row reads "Rejected · Under concession", a contradiction the database
     * CHECK happily accepts. The rule is stated as "neither {@code RELEASED} nor {@code EXPIRED}" rather than "not
     * {@code RELEASED}" on purpose: {@code batch_status} is admin-managed, so it has to answer for a status nobody has
     * created yet. Expiry is carved out because the lot really was released under concession and has since expired —
     * "Expired · Under concession" states exactly that — which is also why {@link #expireOverdueBatches()}, the other
     * writer of this column, needs no change.
     *
     * @param rawMaterialId the raw material ID
     * @param batchId the batch ID
     * @param request the status-change request
     * @return the updated batch response
     * @throws ResourceNotFoundException if no such batch or status exists
     * @throws BusinessRuleException if the requested status is system-managed
     */
    public BatchResponse changeStatus(UUID rawMaterialId, UUID batchId, ChangeBatchStatusRequest request) {
        log.info("Changing status for batch ID: {} to status ID: {}", batchId, request.statusId());

        RawmaterialBatch entity = requireBatch(rawMaterialId, batchId);
        BatchStatus newStatus = requireBatchStatus(request.statusId());
        rejectSystemStatus(newStatus);

        if (!Objects.equals(entity.getBatchStatusId(), newStatus.getId())) {
            BatchStatus previousStatus = entity.getBatchStatus() != null ? entity.getBatchStatus()
                    : requireBatchStatus(entity.getBatchStatusId());
            writeAuditEntry(batchId, EVENT_STATUS_CHANGED,
                    "Status changed from %s to %s.".formatted(previousStatus.getLabel(), newStatus.getLabel()),
                    currentUser());
            entity.setBatchStatusId(newStatus.getId());
        }
        clearConcessionIfStatusRevokesRelease(entity, newStatus);

        RawmaterialBatch saved = repository.save(entity);
        log.info("Status changed for batch ID: {}", batchId);
        return RawmaterialBatchMapper.toResponse(reload(saved));
    }

    /**
     * Confirms the §5.3/§8.3 SiteCode supplier-coherence suggestion: updates the site's default supplier for this raw
     * material and records it against the batch that triggered the suggestion.
     *
     * @param rawMaterialId the raw material ID
     * @param siteId the site whose default supplier is being updated
     * @param request the confirmation request
     * @throws ResourceNotFoundException if the site, supplier, or batch do not exist. The raw material/site association
     * itself is created if it does not already exist (§5.3 Scenario 2).
     */
    public void updateSiteDefaultSupplier(UUID rawMaterialId, UUID siteId, UpdateSiteDefaultSupplierRequest request) {
        log.info("Updating default supplier for raw material ID: {} site ID: {}", rawMaterialId, siteId);

        // §5.3 Scenario 2: SiteCode has no supplier defined yet — there may be no RawmaterialSite
        // association at all for this (rawMaterial, site) pair (one is only created when a code,
        // price, or supplier is first set for that site). Confirming the suggestion must create it,
        // not require it to already exist — matches RawmaterialSiteService.generateCode's
        // find-or-create for the same pair.
        RawmaterialSite rawmaterialSite = rawmaterialSiteRepository.findByRawmaterialIdAndSiteId(rawMaterialId, siteId)
                .orElseGet(() -> RawmaterialSite.builder().rawmaterialId(rawMaterialId).siteId(siteId)
                        .site(requireSite(siteId)).build());
        Company supplier = requireSupplier(request.supplierId());
        requireBatch(rawMaterialId, request.batchId());

        rawmaterialSite.setSupplierCompanyId(request.supplierId());
        rawmaterialSiteRepository.save(rawmaterialSite);

        writeAuditEntry(request.batchId(), EVENT_SITECODE_SUPPLIER_UPDATED,
                "Default supplier for the site updated to %s.".formatted(supplier.getName()), currentUser());

        log.info("Default supplier updated for raw material ID: {} site ID: {}", rawMaterialId, siteId);
    }

    /**
     * Deletes a batch. Its audit trail is removed by the database cascade.
     *
     * @param rawMaterialId the raw material ID
     * @param batchId the batch ID
     * @throws ResourceNotFoundException if no such batch exists for that raw material
     * @throws ResourceInUseException if a formula line still links the batch (MP-690, AC24 as amended)
     */
    public void delete(UUID rawMaterialId, UUID batchId) {
        log.info("Deleting batch ID: {}", batchId);
        requireBatch(rawMaterialId, batchId);
        refuseIfPickedByFormulas(batchId);
        repository.deleteById(batchId);
        log.info("Batch deleted with ID: {}", batchId);
    }

    /**
     * Scheduled daily job (MP-604 §8.1): transitions every batch whose {@code expirationDate} has passed and whose
     * current status is not already {@code EXPIRED} into the {@code EXPIRED} status, writing a system audit entry
     * ({@code userId = null}) for each.
     *
     * <p>
     * Runs with no authenticated user, so it never calls {@link SecurityContextHelper} — the recorded {@code userId} is
     * {@code null}, distinguishing job-driven transitions from user-driven ones per the ticket.
     */
    public void expireOverdueBatches() {
        BatchStatus expiredStatus = batchStatusRepository.findByCode(STATUS_EXPIRED).orElseThrow(
                () -> new ResourceNotFoundException("exception.batch.status.not.found.by.code", STATUS_EXPIRED));

        List<RawmaterialBatch> candidates =
                repository.findExpiryCandidates(java.time.LocalDate.now(), expiredStatus.getId());
        log.info("Scheduled expiry job: found {} batch(es) to expire", candidates.size());

        for (RawmaterialBatch batch : candidates) {
            BatchStatus previousStatus = batch.getBatchStatus() != null ? batch.getBatchStatus()
                    : requireBatchStatus(batch.getBatchStatusId());
            batch.setBatchStatusId(expiredStatus.getId());
            repository.save(batch);
            writeAuditEntry(batch.getId(), EVENT_STATUS_CHANGED, "Status changed from %s to %s (automatic)."
                    .formatted(previousStatus.getLabel(), expiredStatus.getLabel()), null);
        }
    }

    /**
     * Updates a batch's stock by batch id alone, for the top-level {@code /v1/batches/{id}/stock} endpoint.
     *
     * @param batchId the batch ID
     * @param request the stock update request
     * @return the updated batch response
     * @throws ResourceNotFoundException if no such batch exists
     */
    public BatchResponse updateStockByBatchId(UUID batchId, UpdateBatchStockRequest request) {
        return updateStock(requireBatchById(batchId).getRawmaterialId(), batchId, request);
    }

    /**
     * Updates a batch's identification by batch id alone, for the top-level {@code /v1/batches/{id}/identification}
     * endpoint.
     *
     * @param batchId the batch ID
     * @param request the identification update request
     * @return the updated batch response
     * @throws ResourceNotFoundException if no such batch or supplier exists
     */
    public BatchResponse updateIdentificationByBatchId(UUID batchId, UpdateBatchIdentificationRequest request) {
        return updateIdentification(requireBatchById(batchId).getRawmaterialId(), batchId, request);
    }

    /**
     * Updates a batch's notes by batch id alone, for the top-level {@code /v1/batches/{id}/notes} endpoint.
     *
     * @param batchId the batch ID
     * @param request the notes update request
     * @return the updated batch response
     * @throws ResourceNotFoundException if no such batch exists
     */
    public BatchResponse updateNotesByBatchId(UUID batchId, UpdateBatchNotesRequest request) {
        return updateNotes(requireBatchById(batchId).getRawmaterialId(), batchId, request);
    }

    /**
     * Changes a batch's status by batch id alone, for the top-level {@code /v1/batches/{id}/status} endpoint.
     *
     * @param batchId the batch ID
     * @param request the status-change request
     * @return the updated batch response
     * @throws ResourceNotFoundException if no such batch or status exists
     * @throws BusinessRuleException if the requested status is system-managed
     */
    public BatchResponse changeStatusByBatchId(UUID batchId, ChangeBatchStatusRequest request) {
        return changeStatus(requireBatchById(batchId).getRawmaterialId(), batchId, request);
    }

    /**
     * Deletes a batch by batch id alone, for the top-level {@code DELETE /v1/batches/{id}} endpoint.
     *
     * @param batchId the batch ID
     * @throws ResourceNotFoundException if no such batch exists
     */
    public void deleteByBatchId(UUID batchId) {
        delete(requireBatchById(batchId).getRawmaterialId(), batchId);
    }

    /**
     * Releases a batch despite a non-conformity, recording the mandatory justification on the batch itself (MP-689
     * AC8), for {@code PATCH /v1/batches/{id}/concession}.
     *
     * <p>
     * <strong>The release happens here, in the same transaction as the flag.</strong> Concession is an attribute of the
     * batch rather than a fifth status, but "released under concession while still in quarantine" is not a state the
     * feature means anything in — so this endpoint moves the batch to {@code RELEASED} itself rather than requiring the
     * caller to have done so first. That ordering is not hypothetical: the approved proposal dialog records the
     * concession <em>before</em> it changes the status, so a precondition would refuse the very flow this endpoint
     * exists for. A subsequent status change to {@code RELEASED} is then a no-op that leaves the concession standing,
     * since {@link #changeStatus} exempts {@code RELEASED}.
     *
     * <p>
     * Two audit entries are written when the batch was not already released — the status change and the concession —
     * and one when it was, so the trail never claims a transition that did not happen.
     *
     * @param batchId the batch ID
     * @param request the mandatory concession reason
     * @return the updated batch response
     * @throws ResourceNotFoundException if no such batch exists, or the {@code RELEASED} status is missing
     */
    public BatchResponse releaseUnderConcession(UUID batchId, ReleaseUnderConcessionRequest request) {
        log.info("Releasing batch ID: {} under concession", batchId);

        RawmaterialBatch entity = requireBatchById(batchId);
        BatchStatus releasedStatus = batchStatusRepository.findByCode(STATUS_RELEASED).orElseThrow(
                () -> new ResourceNotFoundException("exception.batch.status.not.found.by.code", STATUS_RELEASED));
        String user = currentUser();
        String reason = request.reason().trim();

        if (!Objects.equals(entity.getBatchStatusId(), releasedStatus.getId())) {
            BatchStatus previousStatus = entity.getBatchStatus() != null ? entity.getBatchStatus()
                    : requireBatchStatus(entity.getBatchStatusId());
            writeAuditEntry(batchId, EVENT_STATUS_CHANGED,
                    "Status changed from %s to %s.".formatted(previousStatus.getLabel(), releasedStatus.getLabel()),
                    user);
            entity.setBatchStatusId(releasedStatus.getId());
        }

        entity.setReleasedUnderConcession(true);
        entity.setConcessionReason(reason);
        RawmaterialBatch saved = repository.save(entity);

        writeAuditEntry(batchId, EVENT_RELEASED_UNDER_CONCESSION,
                "Batch released under concession — %s.".formatted(reason), user);

        log.info("Batch released under concession with ID: {}", batchId);
        return RawmaterialBatchMapper.toResponse(reload(saved));
    }

    // ── helpers ──────────────────────────────────────────────────────────

    /**
     * Clears both concession columns when the new status revokes the release the concession justified.
     *
     * <p>
     * Both columns move together because {@code chk_rawmaterial_batch_concession} forbids clearing only one of them,
     * and because a reason without a flag would be a justification for a release that no longer stands.
     *
     * @param entity the batch being transitioned
     * @param newStatus the status it is moving to
     */
    private void clearConcessionIfStatusRevokesRelease(RawmaterialBatch entity, BatchStatus newStatus) {
        boolean statusKeepsRelease =
                STATUS_RELEASED.equals(newStatus.getCode()) || STATUS_EXPIRED.equals(newStatus.getCode());
        if (!statusKeepsRelease && Boolean.TRUE.equals(entity.getReleasedUnderConcession())) {
            log.info("Clearing concession on batch {} — status {} revokes the release", entity.getId(),
                    newStatus.getCode());
            entity.setReleasedUnderConcession(false);
            entity.setConcessionReason(null);
        }
    }

    private RawmaterialBatch requireBatchById(UUID batchId) {
        return repository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.batch.not.found.by.id", batchId));
    }

    private void requireRawMaterial(UUID rawMaterialId) {
        if (!rawMaterialRepository.existsById(rawMaterialId)) {
            throw new ResourceNotFoundException("exception.rawmaterial.not.found.by.id", rawMaterialId);
        }
    }

    private RawmaterialBatch requireBatch(UUID rawMaterialId, UUID batchId) {
        return repository.findByIdAndRawmaterialId(batchId, rawMaterialId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.batch.not.found.by.id", batchId));
    }

    private RawmaterialBatch reload(RawmaterialBatch saved) {
        return repository.findById(saved.getId())
                .orElseThrow(() -> new ResourceNotFoundException("exception.batch.not.found.by.id", saved.getId()));
    }

    private Site requireSite(UUID siteId) {
        return siteRepository.findById(siteId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.site.not.found.by.id", siteId));
    }

    /**
     * Resolves a batch's supplier as a {@link Company}, matching the MP-600 convention already used by
     * {@link RawmaterialSiteService} for {@code supplierCompanyId}: any active or inactive company may be referenced —
     * this service does not additionally enforce {@code companyType = Supplier}, because {@code RawmaterialSiteService}
     * does not enforce it either for the same {@code supplier_company_id} column.
     *
     * @param supplierId the company ID
     * @return the resolved company
     * @throws ResourceNotFoundException if no company exists with that id
     */
    private Company requireSupplier(UUID supplierId) {
        return companyRepository.findById(supplierId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.company.not.found.by.id", supplierId));
    }

    private BatchStatus requireBatchStatus(UUID statusId) {
        return batchStatusRepository.findById(statusId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.batch.status.not.found.by.id", statusId));
    }

    /**
     * Validates a submitted unit against the MP-604 §5.2 cross-field rule: a unit is required once a quantity is set,
     * and — when submitted — must reference an existing, active {@link Unit}.
     *
     * @param quantity the quantity accompanying the unit (e.g. {@code qtyInitial} or {@code qtyAvailable})
     * @param unitId the submitted unit ID, or {@code null} if none was submitted
     * @throws BusinessRuleException if a quantity is present but no unit was submitted, or the unit is inactive
     * @throws ResourceNotFoundException if {@code unitId} does not reference an existing unit
     */
    private void requireUnitIfQuantityPresent(BigDecimal quantity, UUID unitId) {
        if (quantity != null && unitId == null) {
            throw new BusinessRuleException("exception.batch.unit.required.when.quantity.set");
        }
        if (unitId != null) {
            Unit unit = unitRepository.findById(unitId)
                    .orElseThrow(() -> new ResourceNotFoundException("exception.unit.not.found.by.id", unitId));
            if (!unit.getActive()) {
                throw new BusinessRuleException("exception.reference.data.inactive", unit.getName());
            }
        }
    }

    /**
     * Resolves a unit's display code for an audit description, tolerating a {@code null} id (batch has no unit
     * recorded) and an id that no longer resolves.
     *
     * @param unitId the unit ID, or {@code null}
     * @return the unit's code, or {@code null} if {@code unitId} is {@code null} or unresolvable
     */
    private String resolveUnitCode(UUID unitId) {
        return unitId != null ? unitRepository.findById(unitId).map(Unit::getCode).orElse(null) : null;
    }

    private void rejectSystemStatus(BatchStatus status) {
        if (Boolean.TRUE.equals(status.getSystem())) {
            log.warn("Rejected attempt to manually set system-managed batch status '{}'", status.getCode());
            throw new BusinessRuleException("exception.batch.status.system.managed.not.settable", status.getLabel());
        }
    }

    private String defaultInternalLotNo(String internalLotNo, String supplierLotNo) {
        return internalLotNo != null && !internalLotNo.isBlank() ? internalLotNo.trim() : supplierLotNo.trim();
    }

    private boolean isZeroOrNull(BigDecimal value) {
        return value == null || value.compareTo(BigDecimal.ZERO) == 0;
    }

    private String formatQuantity(BigDecimal value) {
        return value != null ? value.toPlainString() : NO_VALUE_PLACEHOLDER;
    }

    private String formatDate(Object value) {
        return value != null ? value.toString() : NO_VALUE_PLACEHOLDER;
    }

    private void appendChange(StringBuilder changes, String change) {
        if (!changes.isEmpty()) {
            changes.append("; ");
        }
        changes.append(change);
    }

    private String currentUser() {
        return SecurityContextHelper.getCurrentUsername();
    }

    private void writeAuditEntry(UUID batchId, String eventTypeCode, String description, String userId) {
        BatchAuditEventType eventType = eventTypeRepository.findByCode(eventTypeCode)
                .orElseThrow(() -> new ResourceNotFoundException("exception.batch.audit.event.type.not.found.by.code",
                        eventTypeCode));
        RawmaterialBatchAuditEntry entry =
                RawmaterialBatchAuditEntry.builder().batchId(batchId).eventTypeId(eventType.getId())
                        .eventDate(ZonedDateTime.now(ZoneOffset.UTC)).userId(userId).description(description).build();
        auditRepository.save(entry);
    }

    /**
     * Refuses to delete a batch that a formula line still links (MP-690, AC24 as amended by the PO): the batch must be
     * unpicked in those formulas first. Names the formulas; the {@code ON DELETE RESTRICT} foreign key on
     * {@code formula_phase_line.rawmaterial_batch_id} is the backstop.
     *
     * @param batchId the batch id
     * @throws ResourceInUseException if any formula line links the batch
     */
    private void refuseIfPickedByFormulas(UUID batchId) {
        List<String> formulaCodes = formulaPhaseLineRepository.findFormulaCodesByBatchId(batchId);
        if (!formulaCodes.isEmpty()) {
            log.warn("Refusing to delete batch {}: picked in formulas {}", batchId, formulaCodes);
            throw new ResourceInUseException("exception.batch.in.use.by.formulas", formulaCodes.size(),
                    String.join(", ", formulaCodes));
        }
    }
}
