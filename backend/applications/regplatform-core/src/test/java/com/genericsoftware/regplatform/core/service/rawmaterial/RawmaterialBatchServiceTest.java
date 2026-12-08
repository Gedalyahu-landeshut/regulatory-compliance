package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.repository.formula.FormulaPhaseLineRepository;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchAuditEventType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatch;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSite;
import com.genericsoftware.regplatform.core.dto.rawmaterial.ChangeBatchStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateBatchRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateBatchIdentificationRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateBatchNotesRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateBatchStockRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateSiteDefaultSupplierRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.ReleaseUnderConcessionRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchAuditEntryRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSiteRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.BatchAuditEventTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.BatchStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RawmaterialBatchService Unit Tests")
class RawmaterialBatchServiceTest {

    @Mock
    private RawmaterialBatchRepository repository;

    @Mock
    private RawmaterialBatchAuditEntryRepository auditRepository;

    @Mock
    private RawMaterialRepository rawMaterialRepository;

    @Mock
    private SiteReferenceDataRepository siteRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private BatchStatusRepository batchStatusRepository;

    @Mock
    private BatchAuditEventTypeRepository eventTypeRepository;

    @Mock
    private RawmaterialSiteRepository rawmaterialSiteRepository;

    @Mock
    private UnitRepository unitRepository;

    @Mock
    private FormulaPhaseLineRepository formulaPhaseLineRepository;

    @InjectMocks
    private RawmaterialBatchService service;

    private UUID rawMaterialId;
    private UUID siteId;
    private UUID supplierId;
    private UUID quarantineStatusId;
    private UUID releasedStatusId;
    private UUID expiredStatusId;
    private UUID unitId;

    private Site site;
    private Company supplier;
    private BatchStatus quarantineStatus;
    private BatchStatus releasedStatus;
    private BatchStatus expiredStatus;
    private BatchAuditEventType anyEventType;
    private Unit unit;

    @BeforeEach
    void setUp() {
        rawMaterialId = UUID.randomUUID();
        siteId = UUID.randomUUID();
        supplierId = UUID.randomUUID();
        quarantineStatusId = UUID.randomUUID();
        releasedStatusId = UUID.randomUUID();
        expiredStatusId = UUID.randomUUID();
        unitId = UUID.randomUUID();

        site = Site.builder().id(siteId).code("PAR").name("Paris Site").active(true).build();
        supplier = Company.builder().id(supplierId).name("Acme Supplier").build();
        quarantineStatus = BatchStatus.builder().id(quarantineStatusId).code("QUARANTINE").label("Quarantine")
                .color("#FDE68A").standard(true).system(false).active(true).build();
        releasedStatus = BatchStatus.builder().id(releasedStatusId).code("RELEASED").label("Released").color("#BBF7D0")
                .standard(true).system(false).active(true).build();
        expiredStatus = BatchStatus.builder().id(expiredStatusId).code("EXPIRED").label("Expired").color("#E2E8F0")
                .standard(true).system(true).active(true).build();
        unit = Unit.builder().id(unitId).code("kg").name("Kilogram").active(true).build();

        anyEventType =
                BatchAuditEventType.builder().id(UUID.randomUUID()).code("EVT").label("Event").active(true).build();
        lenient().when(eventTypeRepository.findByCode(org.mockito.ArgumentMatchers.anyString()))
                .thenReturn(Optional.of(anyEventType));
        lenient().when(auditRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        lenient().when(repository.save(any(RawmaterialBatch.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        lenient().when(unitRepository.findById(unitId)).thenReturn(Optional.of(unit));
    }

    private RawmaterialBatch existingBatch(BigDecimal qtyInitial, BigDecimal qtyAvailable) {
        RawmaterialBatch batch = RawmaterialBatch.builder().id(UUID.randomUUID()).rawmaterialId(rawMaterialId)
                .siteId(siteId).supplierId(supplierId).batchStatusId(quarantineStatusId).supplierLotNo("SUP-001")
                .internalLotNo("SUP-001").qtyInitial(qtyInitial).qtyAvailable(qtyAvailable).unitId(unitId)
                .receiptDate(LocalDate.of(2026, 1, 10)).build();
        batch.setSupplier(supplier);
        batch.setSite(site);
        batch.setBatchStatus(quarantineStatus);
        batch.setUnit(unit);
        return batch;
    }

    // ── create ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("create defaults internal lot number to supplier lot number when blank")
    void create_defaultsInternalLotNo_when_internalLotNoBlank() {
        when(rawMaterialRepository.existsById(rawMaterialId)).thenReturn(true);
        when(siteRepository.findById(siteId)).thenReturn(Optional.of(site));
        when(companyRepository.findById(supplierId)).thenReturn(Optional.of(supplier));
        when(batchStatusRepository.findById(quarantineStatusId)).thenReturn(Optional.of(quarantineStatus));

        CreateBatchRequest request = new CreateBatchRequest(siteId, supplierId, quarantineStatusId, "SUP-2026-01",
                "  ", null, unitId, LocalDate.of(2026, 1, 1), null, null, null);

        var response = service.create(rawMaterialId, request);

        assertThat(response.internalLotNo()).isEqualTo("SUP-2026-01");
    }

    @Test
    @DisplayName("create keeps explicit internal lot number when provided")
    void create_keepsExplicitInternalLotNo_when_provided() {
        when(rawMaterialRepository.existsById(rawMaterialId)).thenReturn(true);
        when(siteRepository.findById(siteId)).thenReturn(Optional.of(site));
        when(companyRepository.findById(supplierId)).thenReturn(Optional.of(supplier));
        when(batchStatusRepository.findById(quarantineStatusId)).thenReturn(Optional.of(quarantineStatus));

        CreateBatchRequest request = new CreateBatchRequest(siteId, supplierId, quarantineStatusId, "SUP-2026-01",
                "INT-0099", null, unitId, LocalDate.of(2026, 1, 1), null, null, null);

        var response = service.create(rawMaterialId, request);

        assertThat(response.internalLotNo()).isEqualTo("INT-0099");
    }

    @Test
    @DisplayName("create rejects a system-managed status")
    void create_rejectsSystemManagedStatus_when_statusIsExpired() {
        when(rawMaterialRepository.existsById(rawMaterialId)).thenReturn(true);
        when(siteRepository.findById(siteId)).thenReturn(Optional.of(site));
        when(companyRepository.findById(supplierId)).thenReturn(Optional.of(supplier));
        when(batchStatusRepository.findById(expiredStatusId)).thenReturn(Optional.of(expiredStatus));

        CreateBatchRequest request = new CreateBatchRequest(siteId, supplierId, expiredStatusId, "SUP-2026-01", null,
                null, unitId, LocalDate.of(2026, 1, 1), null, null, null);

        assertThatThrownBy(() -> service.create(rawMaterialId, request)).isInstanceOf(BusinessRuleException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create writes a CREATED audit entry")
    void create_writesCreatedAuditEntry_when_batchCreated() {
        when(rawMaterialRepository.existsById(rawMaterialId)).thenReturn(true);
        when(siteRepository.findById(siteId)).thenReturn(Optional.of(site));
        when(companyRepository.findById(supplierId)).thenReturn(Optional.of(supplier));
        when(batchStatusRepository.findById(releasedStatusId)).thenReturn(Optional.of(releasedStatus));

        CreateBatchRequest request = new CreateBatchRequest(siteId, supplierId, releasedStatusId, "SUP-2026-01", null,
                null, unitId, LocalDate.of(2026, 1, 1), null, null, null);

        service.create(rawMaterialId, request);

        verify(auditRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("create throws ResourceNotFoundException when raw material does not exist")
    void create_throwsResourceNotFoundException_when_rawMaterialMissing() {
        when(rawMaterialRepository.existsById(rawMaterialId)).thenReturn(false);

        CreateBatchRequest request = new CreateBatchRequest(siteId, supplierId, quarantineStatusId, "SUP-2026-01",
                null, null, unitId, LocalDate.of(2026, 1, 1), null, null, null);

        assertThatThrownBy(() -> service.create(rawMaterialId, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("create throws ResourceNotFoundException when unit id does not exist")
    void create_throwsResourceNotFoundException_when_unitMissing() {
        when(rawMaterialRepository.existsById(rawMaterialId)).thenReturn(true);
        when(siteRepository.findById(siteId)).thenReturn(Optional.of(site));
        when(companyRepository.findById(supplierId)).thenReturn(Optional.of(supplier));
        when(batchStatusRepository.findById(quarantineStatusId)).thenReturn(Optional.of(quarantineStatus));
        UUID unknownUnitId = UUID.randomUUID();
        when(unitRepository.findById(unknownUnitId)).thenReturn(Optional.empty());

        CreateBatchRequest request = new CreateBatchRequest(siteId, supplierId, quarantineStatusId, "SUP-2026-01",
                null, new BigDecimal("100.000"), unknownUnitId, LocalDate.of(2026, 1, 1), null, null, null);

        assertThatThrownBy(() -> service.create(rawMaterialId, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create throws BusinessRuleException when the referenced unit is inactive")
    void create_throwsBusinessRuleException_when_unitInactive() {
        when(rawMaterialRepository.existsById(rawMaterialId)).thenReturn(true);
        when(siteRepository.findById(siteId)).thenReturn(Optional.of(site));
        when(companyRepository.findById(supplierId)).thenReturn(Optional.of(supplier));
        when(batchStatusRepository.findById(quarantineStatusId)).thenReturn(Optional.of(quarantineStatus));
        UUID inactiveUnitId = UUID.randomUUID();
        Unit inactiveUnit = Unit.builder().id(inactiveUnitId).code("lb").name("Pound").active(false).build();
        when(unitRepository.findById(inactiveUnitId)).thenReturn(Optional.of(inactiveUnit));

        CreateBatchRequest request = new CreateBatchRequest(siteId, supplierId, quarantineStatusId, "SUP-2026-01",
                null, new BigDecimal("100.000"), inactiveUnitId, LocalDate.of(2026, 1, 1), null, null, null);

        assertThatThrownBy(() -> service.create(rawMaterialId, request)).isInstanceOf(BusinessRuleException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create throws BusinessRuleException when a quantity is set without a unit")
    void create_throwsBusinessRuleException_when_quantitySetWithoutUnit() {
        when(rawMaterialRepository.existsById(rawMaterialId)).thenReturn(true);
        when(siteRepository.findById(siteId)).thenReturn(Optional.of(site));
        when(companyRepository.findById(supplierId)).thenReturn(Optional.of(supplier));
        when(batchStatusRepository.findById(quarantineStatusId)).thenReturn(Optional.of(quarantineStatus));

        CreateBatchRequest request = new CreateBatchRequest(siteId, supplierId, quarantineStatusId, "SUP-2026-01",
                null, new BigDecimal("100.000"), null, LocalDate.of(2026, 1, 1), null, null, null);

        assertThatThrownBy(() -> service.create(rawMaterialId, request)).isInstanceOf(BusinessRuleException.class);
        verify(repository, never()).save(any());
    }

    // ── stock update ─────────────────────────────────────────────────────

    @Test
    @DisplayName("updateStock sets qtyInitial when it was null")
    void updateStock_setsQtyInitial_when_qtyInitialWasNull() {
        RawmaterialBatch batch = existingBatch(null, null);
        when(repository.findByIdAndRawmaterialId(batch.getId(), rawMaterialId)).thenReturn(Optional.of(batch));
        when(repository.findById(batch.getId())).thenReturn(Optional.of(batch));

        UpdateBatchStockRequest request = new UpdateBatchStockRequest(new BigDecimal("100.000"), unitId, null, null);

        var response = service.updateStock(rawMaterialId, batch.getId(), request);

        assertThat(response.qtyInitial()).isEqualByComparingTo("100.000");
        assertThat(response.qtyAvailable()).isEqualByComparingTo("100.000");
    }

    @Test
    @DisplayName("updateStock re-baselines when qtyInitial was zero")
    void updateStock_setsQtyInitial_when_qtyInitialWasZero() {
        RawmaterialBatch batch = existingBatch(BigDecimal.ZERO, BigDecimal.ZERO);
        when(repository.findByIdAndRawmaterialId(batch.getId(), rawMaterialId)).thenReturn(Optional.of(batch));
        when(repository.findById(batch.getId())).thenReturn(Optional.of(batch));

        UpdateBatchStockRequest request = new UpdateBatchStockRequest(new BigDecimal("50.000"), unitId, null, null);

        var response = service.updateStock(rawMaterialId, batch.getId(), request);

        assertThat(response.qtyInitial()).isEqualByComparingTo("50.000");
    }

    @Test
    @DisplayName("updateStock preserves qtyInitial once a positive baseline exists")
    void updateStock_preservesQtyInitial_when_qtyInitialAlreadyPositive() {
        RawmaterialBatch batch = existingBatch(new BigDecimal("100.000"), new BigDecimal("100.000"));
        when(repository.findByIdAndRawmaterialId(batch.getId(), rawMaterialId)).thenReturn(Optional.of(batch));
        when(repository.findById(batch.getId())).thenReturn(Optional.of(batch));

        UpdateBatchStockRequest request = new UpdateBatchStockRequest(new BigDecimal("70.000"), unitId, null, null);

        var response = service.updateStock(rawMaterialId, batch.getId(), request);

        assertThat(response.qtyInitial()).isEqualByComparingTo("100.000");
        assertThat(response.qtyAvailable()).isEqualByComparingTo("70.000");
    }

    @Test
    @DisplayName("updateStock writes one audit entry per field that actually changed")
    void updateStock_writesOneAuditEntryPerChangedField_when_allThreeFieldsChange() {
        RawmaterialBatch batch = existingBatch(new BigDecimal("100.000"), new BigDecimal("100.000"));
        batch.setExpirationDate(LocalDate.of(2026, 6, 1));
        batch.setRetestDate(LocalDate.of(2026, 5, 1));
        when(repository.findByIdAndRawmaterialId(batch.getId(), rawMaterialId)).thenReturn(Optional.of(batch));
        when(repository.findById(batch.getId())).thenReturn(Optional.of(batch));

        UpdateBatchStockRequest request = new UpdateBatchStockRequest(new BigDecimal("70.000"), unitId,
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 6, 1));

        service.updateStock(rawMaterialId, batch.getId(), request);

        verify(auditRepository, times(3)).save(any());
    }

    @Test
    @DisplayName("updateStock writes no audit entry when nothing changed")
    void updateStock_writesNoAuditEntry_when_nothingChanged() {
        RawmaterialBatch batch = existingBatch(new BigDecimal("100.000"), new BigDecimal("100.000"));
        when(repository.findByIdAndRawmaterialId(batch.getId(), rawMaterialId)).thenReturn(Optional.of(batch));
        when(repository.findById(batch.getId())).thenReturn(Optional.of(batch));

        UpdateBatchStockRequest request = new UpdateBatchStockRequest(new BigDecimal("100.000"), unitId, null, null);

        service.updateStock(rawMaterialId, batch.getId(), request);

        verify(auditRepository, never()).save(any());
    }

    @Test
    @DisplayName("updateStock throws BusinessRuleException when a quantity is set without a unit")
    void updateStock_throwsBusinessRuleException_when_quantitySetWithoutUnit() {
        RawmaterialBatch batch = existingBatch(new BigDecimal("100.000"), new BigDecimal("100.000"));
        when(repository.findByIdAndRawmaterialId(batch.getId(), rawMaterialId)).thenReturn(Optional.of(batch));

        UpdateBatchStockRequest request = new UpdateBatchStockRequest(new BigDecimal("70.000"), null, null, null);

        assertThatThrownBy(() -> service.updateStock(rawMaterialId, batch.getId(), request))
                .isInstanceOf(BusinessRuleException.class);
        verify(repository, never()).save(any());
    }

    // ── status change ────────────────────────────────────────────────────

    @Test
    @DisplayName("changeStatus rejects the system-managed EXPIRED status")
    void changeStatus_rejectsExpiredStatus_when_targetIsSystemManaged() {
        RawmaterialBatch batch = existingBatch(new BigDecimal("100.000"), new BigDecimal("100.000"));
        when(repository.findByIdAndRawmaterialId(batch.getId(), rawMaterialId)).thenReturn(Optional.of(batch));
        when(batchStatusRepository.findById(expiredStatusId)).thenReturn(Optional.of(expiredStatus));

        assertThatThrownBy(
                () -> service.changeStatus(rawMaterialId, batch.getId(), new ChangeBatchStatusRequest(expiredStatusId)))
                .isInstanceOf(BusinessRuleException.class);
        verify(auditRepository, never()).save(any());
    }

    @Test
    @DisplayName("changeStatus writes an audit entry when the status actually changes")
    void changeStatus_writesAuditEntry_when_statusDiffers() {
        RawmaterialBatch batch = existingBatch(new BigDecimal("100.000"), new BigDecimal("100.000"));
        when(repository.findByIdAndRawmaterialId(batch.getId(), rawMaterialId)).thenReturn(Optional.of(batch));
        when(repository.findById(batch.getId())).thenReturn(Optional.of(batch));
        when(batchStatusRepository.findById(releasedStatusId)).thenReturn(Optional.of(releasedStatus));

        var response =
                service.changeStatus(rawMaterialId, batch.getId(), new ChangeBatchStatusRequest(releasedStatusId));

        assertThat(response.statusId()).isEqualTo(releasedStatusId);
        verify(auditRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("changeStatus writes no audit entry when the status is unchanged")
    void changeStatus_writesNoAuditEntry_when_statusUnchanged() {
        RawmaterialBatch batch = existingBatch(new BigDecimal("100.000"), new BigDecimal("100.000"));
        when(repository.findByIdAndRawmaterialId(batch.getId(), rawMaterialId)).thenReturn(Optional.of(batch));
        when(repository.findById(batch.getId())).thenReturn(Optional.of(batch));
        when(batchStatusRepository.findById(quarantineStatusId)).thenReturn(Optional.of(quarantineStatus));

        service.changeStatus(rawMaterialId, batch.getId(), new ChangeBatchStatusRequest(quarantineStatusId));

        verify(auditRepository, never()).save(any());
    }

    // ── identification update ───────────────────────────────────────────

    @Test
    @DisplayName("updateIdentification writes a resolved-name audit entry when supplier changes")
    void updateIdentification_writesResolvedNameAuditEntry_when_supplierChanges() {
        RawmaterialBatch batch = existingBatch(new BigDecimal("100.000"), new BigDecimal("100.000"));
        UUID newSupplierId = UUID.randomUUID();
        Company newSupplier = Company.builder().id(newSupplierId).name("Beta Supplier").build();

        when(repository.findByIdAndRawmaterialId(batch.getId(), rawMaterialId)).thenReturn(Optional.of(batch));
        when(repository.findById(batch.getId())).thenReturn(Optional.of(batch));
        when(companyRepository.findById(newSupplierId)).thenReturn(Optional.of(newSupplier));

        ArgumentCaptor<com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAuditEntry> captor =
                ArgumentCaptor
                        .forClass(com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAuditEntry.class);

        UpdateBatchIdentificationRequest request =
                new UpdateBatchIdentificationRequest("SUP-001", "SUP-001", newSupplierId, batch.getReceiptDate());

        service.updateIdentification(rawMaterialId, batch.getId(), request);

        verify(auditRepository).save(captor.capture());
        assertThat(captor.getValue().getDescription()).contains("Acme Supplier").contains("Beta Supplier");
    }

    @Test
    @DisplayName("updateIdentification defaults internal lot number when blank")
    void updateIdentification_defaultsInternalLotNo_when_blank() {
        RawmaterialBatch batch = existingBatch(new BigDecimal("100.000"), new BigDecimal("100.000"));
        when(repository.findByIdAndRawmaterialId(batch.getId(), rawMaterialId)).thenReturn(Optional.of(batch));
        when(repository.findById(batch.getId())).thenReturn(Optional.of(batch));
        when(companyRepository.findById(supplierId)).thenReturn(Optional.of(supplier));

        UpdateBatchIdentificationRequest request =
                new UpdateBatchIdentificationRequest("SUP-777", "  ", supplierId, batch.getReceiptDate());

        var response = service.updateIdentification(rawMaterialId, batch.getId(), request);

        assertThat(response.internalLotNo()).isEqualTo("SUP-777");
    }

    // ── notes update ─────────────────────────────────────────────────────

    @Test
    @DisplayName("updateNotes writes an audit entry that does not contain the note content")
    void updateNotes_writesAuditEntryWithoutContent_when_notesChange() {
        RawmaterialBatch batch = existingBatch(new BigDecimal("100.000"), new BigDecimal("100.000"));
        batch.setNotes("old confidential note");
        when(repository.findByIdAndRawmaterialId(batch.getId(), rawMaterialId)).thenReturn(Optional.of(batch));
        when(repository.findById(batch.getId())).thenReturn(Optional.of(batch));

        ArgumentCaptor<com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAuditEntry> captor =
                ArgumentCaptor
                        .forClass(com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAuditEntry.class);

        service.updateNotes(rawMaterialId, batch.getId(), new UpdateBatchNotesRequest("new secret note"));

        verify(auditRepository).save(captor.capture());
        assertThat(captor.getValue().getDescription()).isEqualTo("Notes updated.").doesNotContain("secret")
                .doesNotContain("confidential");
    }

    @Test
    @DisplayName("updateNotes writes no audit entry when notes are unchanged")
    void updateNotes_writesNoAuditEntry_when_notesUnchanged() {
        RawmaterialBatch batch = existingBatch(new BigDecimal("100.000"), new BigDecimal("100.000"));
        batch.setNotes("same note");
        when(repository.findByIdAndRawmaterialId(batch.getId(), rawMaterialId)).thenReturn(Optional.of(batch));
        when(repository.findById(batch.getId())).thenReturn(Optional.of(batch));

        service.updateNotes(rawMaterialId, batch.getId(), new UpdateBatchNotesRequest("same note"));

        verify(auditRepository, never()).save(any());
    }

    // ── delete ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("delete removes the batch when found")
    void delete_removesBatch_when_found() {
        UUID batchId = UUID.randomUUID();
        RawmaterialBatch batch = existingBatch(null, null);
        when(repository.findByIdAndRawmaterialId(batch.getId(), rawMaterialId)).thenReturn(Optional.of(batch));

        service.delete(rawMaterialId, batch.getId());

        verify(repository).deleteById(batch.getId());
    }

    @Test
    @DisplayName("delete refuses with the formula codes when a formula line still links the batch")
    void delete_throwsResourceInUseNamingFormulas_when_batchPickedInFormulas() {
        RawmaterialBatch batch = existingBatch(null, null);
        when(repository.findByIdAndRawmaterialId(batch.getId(), rawMaterialId)).thenReturn(Optional.of(batch));
        when(formulaPhaseLineRepository.findFormulaCodesByBatchId(batch.getId()))
                .thenReturn(List.of("PRJ1-1.01", "PRJ1-1.02"));

        assertThatThrownBy(() -> service.delete(rawMaterialId, batch.getId()))
                .isInstanceOfSatisfying(ResourceInUseException.class, ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.batch.in.use.by.formulas");
                    assertThat(ex.getParameters()).containsExactly(2, "PRJ1-1.01, PRJ1-1.02");
                });
        verify(repository, never()).deleteById(any(UUID.class));
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when batch missing")
    void delete_throwsResourceNotFoundException_when_batchMissing() {
        UUID batchId = UUID.randomUUID();
        when(repository.findByIdAndRawmaterialId(batchId, rawMaterialId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(rawMaterialId, batchId)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).deleteById(any());
    }

    // ── site default supplier ───────────────────────────────────────────

    @Test
    @DisplayName("updateSiteDefaultSupplier updates the RawmaterialSite and writes an audit entry")
    void updateSiteDefaultSupplier_updatesSiteAndWritesAuditEntry_when_confirmed() {
        RawmaterialBatch batch = existingBatch(new BigDecimal("100.000"), new BigDecimal("100.000"));
        RawmaterialSite rawmaterialSite =
                RawmaterialSite.builder().id(UUID.randomUUID()).rawmaterialId(rawMaterialId).siteId(siteId).build();

        when(rawmaterialSiteRepository.findByRawmaterialIdAndSiteId(rawMaterialId, siteId))
                .thenReturn(Optional.of(rawmaterialSite));
        when(companyRepository.findById(supplierId)).thenReturn(Optional.of(supplier));
        when(repository.findByIdAndRawmaterialId(batch.getId(), rawMaterialId)).thenReturn(Optional.of(batch));

        service.updateSiteDefaultSupplier(rawMaterialId, siteId,
                new UpdateSiteDefaultSupplierRequest(supplierId, batch.getId()));

        verify(rawmaterialSiteRepository).save(rawmaterialSite);
        assertThat(rawmaterialSite.getSupplierCompanyId()).isEqualTo(supplierId);
        verify(auditRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("updateSiteDefaultSupplier creates the RawmaterialSite when none exists yet (§5.3 Scenario 2)")
    void updateSiteDefaultSupplier_createsSiteCode_when_noAssociationExistsYet() {
        RawmaterialBatch batch = existingBatch(new BigDecimal("100.000"), new BigDecimal("100.000"));

        when(rawmaterialSiteRepository.findByRawmaterialIdAndSiteId(rawMaterialId, siteId))
                .thenReturn(Optional.empty());
        when(siteRepository.findById(siteId)).thenReturn(Optional.of(site));
        when(companyRepository.findById(supplierId)).thenReturn(Optional.of(supplier));
        when(repository.findByIdAndRawmaterialId(batch.getId(), rawMaterialId)).thenReturn(Optional.of(batch));

        service.updateSiteDefaultSupplier(rawMaterialId, siteId,
                new UpdateSiteDefaultSupplierRequest(supplierId, batch.getId()));

        ArgumentCaptor<RawmaterialSite> captor = ArgumentCaptor.forClass(RawmaterialSite.class);
        verify(rawmaterialSiteRepository).save(captor.capture());
        RawmaterialSite saved = captor.getValue();
        assertThat(saved.getRawmaterialId()).isEqualTo(rawMaterialId);
        assertThat(saved.getSiteId()).isEqualTo(siteId);
        assertThat(saved.getSupplierCompanyId()).isEqualTo(supplierId);
        verify(auditRepository, times(1)).save(any());
    }

    // ── scheduled expiry job ────────────────────────────────────────────

    @Test
    @DisplayName("expireOverdueBatches transitions candidates to EXPIRED with a system audit entry")
    void expireOverdueBatches_transitionsCandidates_when_expirationDatePassed() {
        RawmaterialBatch overdue = existingBatch(new BigDecimal("100.000"), new BigDecimal("100.000"));
        overdue.setExpirationDate(LocalDate.now().minusDays(1));

        when(batchStatusRepository.findByCode("EXPIRED")).thenReturn(Optional.of(expiredStatus));
        when(repository.findExpiryCandidates(eq(LocalDate.now()), eq(expiredStatusId))).thenReturn(List.of(overdue));

        ArgumentCaptor<com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAuditEntry> captor =
                ArgumentCaptor
                        .forClass(com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAuditEntry.class);

        service.expireOverdueBatches();

        assertThat(overdue.getBatchStatusId()).isEqualTo(expiredStatusId);
        verify(repository).save(overdue);
        verify(auditRepository).save(captor.capture());
        assertThat(captor.getValue().getUserId()).isNull();
    }

    @Test
    @DisplayName("expireOverdueBatches does nothing when there are no candidates")
    void expireOverdueBatches_doesNothing_when_noCandidates() {
        when(batchStatusRepository.findByCode("EXPIRED")).thenReturn(Optional.of(expiredStatus));
        when(repository.findExpiryCandidates(eq(LocalDate.now()), eq(expiredStatusId))).thenReturn(List.of());

        service.expireOverdueBatches();

        verify(repository, never()).save(any(RawmaterialBatch.class));
        verify(auditRepository, never()).save(any());
    }

    // ── release under concession (MP-689 AC8) ────────────────────────────

    @Test
    @DisplayName("releaseUnderConcession records the trimmed reason on the batch")
    void releaseUnderConcession_setsFlagAndReason_when_batchExists() {
        // Given
        RawmaterialBatch batch = existingBatch(new BigDecimal("100.000"), new BigDecimal("100.000"));
        when(repository.findById(batch.getId())).thenReturn(Optional.of(batch));
        when(batchStatusRepository.findByCode("RELEASED")).thenReturn(Optional.of(releasedStatus));

        // When
        var response =
                service.releaseUnderConcession(batch.getId(), new ReleaseUnderConcessionRequest("  Minor drift  "));

        // Then
        assertThat(response.releasedUnderConcession()).isTrue();
        assertThat(response.concessionReason()).isEqualTo("Minor drift");
    }

    @Test
    @DisplayName("releaseUnderConcession moves a quarantined batch to Released in the same transaction")
    void releaseUnderConcession_movesBatchToReleased_when_batchIsInQuarantine() {
        // Given - the approved proposal dialog records the concession BEFORE it changes the status, so requiring
        // RELEASED beforehand would refuse the very flow this endpoint exists for
        RawmaterialBatch batch = existingBatch(new BigDecimal("100.000"), new BigDecimal("100.000"));
        when(repository.findById(batch.getId())).thenReturn(Optional.of(batch));
        when(batchStatusRepository.findByCode("RELEASED")).thenReturn(Optional.of(releasedStatus));

        // When
        service.releaseUnderConcession(batch.getId(), new ReleaseUnderConcessionRequest("Minor drift"));

        // Then
        assertThat(batch.getBatchStatusId()).isEqualTo(releasedStatusId);
    }

    @Test
    @DisplayName("releaseUnderConcession writes both the status-change and the concession audit entries")
    void releaseUnderConcession_writesReleasedUnderConcessionAuditEntry_when_released() {
        // Given
        RawmaterialBatch batch = existingBatch(new BigDecimal("100.000"), new BigDecimal("100.000"));
        when(repository.findById(batch.getId())).thenReturn(Optional.of(batch));
        when(batchStatusRepository.findByCode("RELEASED")).thenReturn(Optional.of(releasedStatus));

        ArgumentCaptor<com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAuditEntry> captor =
                ArgumentCaptor
                        .forClass(com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAuditEntry.class);

        // When
        service.releaseUnderConcession(batch.getId(), new ReleaseUnderConcessionRequest("Minor drift"));

        // Then
        verify(auditRepository, times(2)).save(captor.capture());
        assertThat(captor.getAllValues())
                .extracting(
                        com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAuditEntry::getDescription)
                .containsExactly("Status changed from Quarantine to Released.",
                        "Batch released under concession — Minor drift.");
    }

    @Test
    @DisplayName("changeStatus clears both concession columns when the new status revokes the release")
    void changeStatus_clearsConcession_when_newStatusIsNeitherReleasedNorExpired() {
        // Given - a released-under-concession batch being moved back to Quarantine
        RawmaterialBatch batch = existingBatch(new BigDecimal("100.000"), new BigDecimal("100.000"));
        batch.setBatchStatusId(releasedStatusId);
        batch.setBatchStatus(releasedStatus);
        batch.setReleasedUnderConcession(true);
        batch.setConcessionReason("Minor drift");
        when(repository.findByIdAndRawmaterialId(batch.getId(), rawMaterialId)).thenReturn(Optional.of(batch));
        when(repository.findById(batch.getId())).thenReturn(Optional.of(batch));
        when(batchStatusRepository.findById(quarantineStatusId)).thenReturn(Optional.of(quarantineStatus));

        // When
        service.changeStatus(rawMaterialId, batch.getId(), new ChangeBatchStatusRequest(quarantineStatusId));

        // Then - both together: the CHECK forbids clearing only the reason, and a reason without a flag would justify
        // a release that no longer stands
        assertThat(batch.getReleasedUnderConcession()).isFalse();
        assertThat(batch.getConcessionReason()).isNull();
    }

    @Test
    @DisplayName("changeStatus keeps the concession when the batch stays Released")
    void changeStatus_keepsConcession_when_newStatusIsReleased() {
        // Given
        RawmaterialBatch batch = existingBatch(new BigDecimal("100.000"), new BigDecimal("100.000"));
        batch.setReleasedUnderConcession(true);
        batch.setConcessionReason("Minor drift");
        when(repository.findByIdAndRawmaterialId(batch.getId(), rawMaterialId)).thenReturn(Optional.of(batch));
        when(repository.findById(batch.getId())).thenReturn(Optional.of(batch));
        when(batchStatusRepository.findById(releasedStatusId)).thenReturn(Optional.of(releasedStatus));

        // When
        service.changeStatus(rawMaterialId, batch.getId(), new ChangeBatchStatusRequest(releasedStatusId));

        // Then
        assertThat(batch.getReleasedUnderConcession()).isTrue();
        assertThat(batch.getConcessionReason()).isEqualTo("Minor drift");
    }
}
