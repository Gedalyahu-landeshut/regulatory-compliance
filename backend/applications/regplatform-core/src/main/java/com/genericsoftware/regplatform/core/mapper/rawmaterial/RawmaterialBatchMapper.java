package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatch;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAuditEntry;
import com.genericsoftware.regplatform.core.dto.rawmaterial.BatchAuditEntryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.BatchResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateBatchRequest;

import java.util.List;
import java.util.UUID;

/**
 * Static utility mapper for the RawmaterialBatch entity and its audit trail (MP-604).
 *
 * <p>
 * {@link #toResponse(RawmaterialBatch)} reads site/supplier/status/unit display fields off the entity's read-only
 * {@code @ManyToOne} associations, so callers must load a batch through a path that populates them (e.g. within an open
 * transaction, or an explicit fetch) rather than construct a detached entity by hand.
 *
 * @since 1.0
 */
public final class RawmaterialBatchMapper {

    private RawmaterialBatchMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Maps a create request to a new entity.
     *
     * <p>
     * Does not resolve {@code internalLotNo}'s server-side default (MP-604 §8.2) — that decision belongs to the
     * service, which knows the business rule; this mapper only copies what the request already carries.
     *
     * @param request the create request
     * @param rawMaterialId the raw material this batch belongs to (from the path, not the body)
     * @param resolvedInternalLotNo the internal lot number already defaulted by the service
     * @param statusId the resolved batch status id
     * @return a new, unsaved RawmaterialBatch entity
     */
    public static RawmaterialBatch toEntity(CreateBatchRequest request, UUID rawMaterialId,
            String resolvedInternalLotNo, UUID statusId) {
        return RawmaterialBatch.builder().rawmaterialId(rawMaterialId).siteId(request.siteId())
                .supplierId(request.supplierId()).batchStatusId(statusId).supplierLotNo(request.supplierLotNo())
                .internalLotNo(resolvedInternalLotNo).qtyInitial(request.qtyInitial())
                .qtyAvailable(request.qtyInitial()).unitId(request.unitId()).receiptDate(request.receiptDate())
                .expirationDate(request.expirationDate()).retestDate(request.retestDate()).notes(request.notes())
                .build();
    }

    public static BatchResponse toResponse(RawmaterialBatch entity) {
        return new BatchResponse(entity.getId(), entity.getRawmaterialId(), entity.getSiteId(),
                entity.getSite() != null ? entity.getSite().getName() : null, entity.getSupplierId(),
                entity.getSupplier() != null ? entity.getSupplier().getName() : null, entity.getBatchStatusId(),
                entity.getBatchStatus() != null ? entity.getBatchStatus().getCode() : null,
                entity.getBatchStatus() != null ? entity.getBatchStatus().getLabel() : null,
                entity.getBatchStatus() != null ? entity.getBatchStatus().getColor() : null, entity.getSupplierLotNo(),
                entity.getInternalLotNo(), entity.getQtyInitial(), entity.getQtyAvailable(), entity.getUnitId(),
                entity.getUnit() != null ? entity.getUnit().getCode() : null,
                entity.getUnit() != null ? entity.getUnit().getName() : null, entity.getReceiptDate(),
                entity.getExpirationDate(), entity.getRetestDate(), entity.getNotes(),
                entity.getReleasedUnderConcession(), entity.getConcessionReason(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static List<BatchResponse> toResponseList(List<RawmaterialBatch> entities) {
        return entities.stream().map(RawmaterialBatchMapper::toResponse).toList();
    }

    public static BatchAuditEntryResponse toAuditResponse(RawmaterialBatchAuditEntry entity) {
        return new BatchAuditEntryResponse(entity.getId(), entity.getBatchId(),
                entity.getEventType() != null ? entity.getEventType().getCode() : null,
                entity.getEventType() != null ? entity.getEventType().getLabel() : null, entity.getEventDate(),
                entity.getUserId(), entity.getDescription());
    }

    public static List<BatchAuditEntryResponse> toAuditResponseList(List<RawmaterialBatchAuditEntry> entities) {
        return entities.stream().map(RawmaterialBatchMapper::toAuditResponse).toList();
    }
}
