package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.rawmaterial.BatchAnalysisRowVerdict;
import com.genericsoftware.regplatform.core.domain.rawmaterial.BatchAnalysisVerdict;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpecificationRow;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpecificationVersion;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatch;
import com.genericsoftware.regplatform.core.domain.rawmaterial.SpecRowControlledValue;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchAnalysisType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchAuditEventType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisDefinition;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisResultType;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.BatchAnalysisResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.BatchAnalysisRowRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.BatchAnalysisRowResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.CancelBatchAnalysisRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.CreateBatchAnalysisRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.ReleaseUnderConcessionRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.UpdateBatchAnalysisRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.BatchResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.ChangeBatchStatusRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSpecificationVersionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.BatchAnalysisTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.BatchAuditEventTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.BatchStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.AnalysisDefinitionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for {@link BatchAnalysisService} against a real Spring context and a real database (MP-689).
 *
 * <p>
 * No mocking: real beans, real repositories, real auditing. {@code @Transactional} rolls each test back.
 *
 * <p>
 * These tests deliberately assert <em>service</em> rules, never database {@code CHECK} constraints: the test profiles
 * set {@code spring.flyway.enabled: false} and build the schema from the entity mappings, so V030's CHECKs exist in no
 * test database and an assertion about one would pass while asserting nothing.
 *
 * <p>
 * Concrete implementations:
 * <ul>
 * <li>{@code BatchAnalysisServiceH2IT} — H2 in-memory database</li>
 * <li>{@code BatchAnalysisServicePostgresIT} — PostgreSQL TestContainer</li>
 * </ul>
 *
 * @since 4.5
 */
@DisplayName("BatchAnalysis Service Integration Tests")
@Transactional
public abstract class BatchAnalysisServiceAbstractIT {

    @Autowired
    protected BatchAnalysisService service;

    @Autowired
    protected RawmaterialBatchService batchService;

    @Autowired
    protected RawmaterialBatchRepository batchRepository;

    @Autowired
    protected RawMaterialRepository rawMaterialRepository;

    @Autowired
    protected RawMaterialSpecificationVersionRepository specVersionRepository;

    @Autowired
    protected BatchAnalysisTypeRepository analysisTypeRepository;

    @Autowired
    protected BatchAuditEventTypeRepository eventTypeRepository;

    @Autowired
    protected BatchStatusRepository batchStatusRepository;

    @Autowired
    protected SiteReferenceDataRepository siteRepository;

    @Autowired
    protected CompanyRepository companyRepository;

    @Autowired
    protected AnalysisDefinitionRepository analysisDefinitionRepository;

    private UUID rawMaterialId;
    private UUID batchId;
    private UUID specVersionId;
    private UUID viscosityId;
    private UUID appearanceId;
    private UUID quarantineStatusId;

    @BeforeEach
    void seedFixtures() {
        String unique = UUID.randomUUID().toString().substring(0, 8);

        RawMaterial rawMaterial =
                rawMaterialRepository.save(RawMaterial.builder().commercialName("Glycerin " + unique).build());
        rawMaterialId = rawMaterial.getId();

        Site site = siteRepository.save(Site.builder().code("S" + unique).name("Site " + unique).active(true).build());
        Company supplier = companyRepository.save(Company.builder().name("Supplier " + unique).active(true).build());
        BatchStatus quarantine = batchStatusRepository.save(BatchStatus.builder().code("QUARANTINE-" + unique)
                .label("Quarantine").color("#FDE68A").standard(false).system(false).active(true).build());
        batchStatusRepository.save(BatchStatus.builder().code("RELEASED").label("Released").color("#BBF7D0")
                .standard(false).system(false).active(true).build());
        quarantineStatusId = quarantine.getId();

        analysisTypeRepository.save(
                BatchAnalysisType.builder().code("INCOMING_CONTROL").label("Incoming control").active(true).build());
        analysisTypeRepository.save(BatchAnalysisType.builder().code("RETEST").label("Retest").active(false).build());
        eventTypeRepository.save(BatchAuditEventType.builder().code("ANALYSIS_RECORDED").label("Analysis recorded")
                .active(true).build());
        eventTypeRepository.save(BatchAuditEventType.builder().code("ANALYSIS_CANCELLED").label("Analysis cancelled")
                .active(true).build());
        eventTypeRepository.save(BatchAuditEventType.builder().code("RELEASED_UNDER_CONCESSION")
                .label("Released under concession").active(true).build());
        eventTypeRepository.save(
                BatchAuditEventType.builder().code("STATUS_CHANGED").label("Status changed").active(true).build());

        AnalysisDefinition viscosity =
                analysisDefinitionRepository.save(AnalysisDefinition.builder().name("Viscosity " + unique)
                        .resultType(AnalysisResultType.NUMERIC).hasUnit(false).active(true).build());
        AnalysisDefinition appearance =
                analysisDefinitionRepository.save(AnalysisDefinition.builder().name("Appearance " + unique)
                        .resultType(AnalysisResultType.TEXT_CONTROLLED).hasUnit(false).active(true).build());
        viscosityId = viscosity.getId();
        appearanceId = appearance.getId();

        RawMaterialSpecificationVersion version = RawMaterialSpecificationVersion.builder().rawMaterial(rawMaterial)
                .versionNumber(1).rows(new ArrayList<>()).build();
        version.getRows().add(numericSpecRow(version, viscosity));
        version.getRows().add(controlledSpecRow(version, appearance));
        specVersionId = specVersionRepository.save(version).getId();

        RawmaterialBatch batch =
                batchRepository.save(RawmaterialBatch.builder().rawmaterialId(rawMaterialId).siteId(site.getId())
                        .supplierId(supplier.getId()).batchStatusId(quarantine.getId()).supplierLotNo("SUP-" + unique)
                        .internalLotNo("INT-" + unique).receiptDate(LocalDate.of(2026, 1, 10)).build());
        batchId = batch.getId();
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("Create seeds one row per specification row and stamps the pinned criterion onto each")
    void create_seedsRowsAndStampsCriterion_when_requestReportsNoResults() {
        // Given - a request that reports nothing at all
        CreateBatchAnalysisRequest request = createRequest(List.of());

        // When
        BatchAnalysisResponse response = service.create(batchId, request);

        // Then - both parameters of the pinned version are present, awaiting their results
        assertThat(response.rows()).hasSize(2);
        assertThat(response.rows()).allSatisfy(row -> assertThat(row.specified()).isTrue());
        assertThat(response.verdict()).isEqualTo(BatchAnalysisVerdict.INCOMPLETE);
        assertThat(response.specVersionNumber()).isEqualTo(1);
        assertThat(response.type()).isEqualTo("INCOMING_CONTROL");
        assertThat(response.typeLabel()).isEqualTo("Incoming control");

        BatchAnalysisRowResponse numeric = rowFor(response, viscosityId);
        assertThat(numeric.specMinValue()).isEqualByComparingTo("2400");
        assertThat(numeric.specMaxValue()).isEqualByComparingTo("3200");
        assertThat(numeric.verdict()).isNull();

        BatchAnalysisRowResponse controlled = rowFor(response, appearanceId);
        assertThat(controlled.specTextValue()).isEqualTo("Clear");
        assertThat(controlled.specControlledValues()).containsExactly("Clear", "Cloudy");
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("Create sets the audit fields from the authenticated user")
    void create_setsAuditFields_when_authenticated() {
        // When
        BatchAnalysisResponse response = service.create(batchId, createRequest(List.of()));

        // Then
        assertThat(response.createdBy()).isEqualTo("sysadmin");
        assertThat(response.modifiedBy()).isEqualTo("sysadmin");
        assertThat(response.createdDate()).isNotNull();
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("An analysis whose every specified parameter passes is Conforming")
    void create_returnsConforming_when_everySpecifiedRowPasses() {
        // Given
        List<BatchAnalysisRowRequest> rows =
                List.of(new BatchAnalysisRowRequest(viscosityId, new BigDecimal("2500"), null, null, null),
                        new BatchAnalysisRowRequest(appearanceId, null, "Clear", null, null));

        // When
        BatchAnalysisResponse response = service.create(batchId, createRequest(rows));

        // Then
        assertThat(response.verdict()).isEqualTo(BatchAnalysisVerdict.CONFORMING);
        assertThat(rowFor(response, viscosityId).verdict()).isEqualTo(BatchAnalysisRowVerdict.PASS);
        assertThat(rowFor(response, appearanceId).verdict()).isEqualTo(BatchAnalysisRowVerdict.PASS);
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("A failing parameter with every other one measured makes the analysis Non-conforming")
    void create_returnsNonConforming_when_oneSpecifiedRowFails() {
        // Given - AC3's own numbers
        List<BatchAnalysisRowRequest> rows =
                List.of(new BatchAnalysisRowRequest(viscosityId, new BigDecimal("2305"), null, null, null),
                        new BatchAnalysisRowRequest(appearanceId, null, "Clear", null, null));

        // When
        BatchAnalysisResponse response = service.create(batchId, createRequest(rows));

        // Then
        assertThat(response.verdict()).isEqualTo(BatchAnalysisVerdict.NON_CONFORMING);
        assertThat(rowFor(response, viscosityId).verdict()).isEqualTo(BatchAnalysisRowVerdict.FAIL);
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("Rows come back specified-first, then alphabetically by parameter name")
    void listForRawMaterial_ordersRows_when_analysisMixesSpecifiedAndAddedParameters() {
        // Given - a hand-added parameter whose name sorts before both specified ones
        AnalysisDefinition added = analysisDefinitionRepository
                .save(AnalysisDefinition.builder().name("AAA extra " + UUID.randomUUID().toString().substring(0, 8))
                        .resultType(AnalysisResultType.TEXT_FREE).hasUnit(false).active(true).build());
        service.create(batchId,
                createRequest(List.of(new BatchAnalysisRowRequest(added.getId(), null, "n/a", null, null))));

        // When
        List<BatchAnalysisResponse> analyses = service.listForRawMaterial(rawMaterialId);

        // Then - the unspecified row is last despite sorting first alphabetically
        List<Boolean> specifiedFlags =
                analyses.getFirst().rows().stream().map(BatchAnalysisRowResponse::specified).toList();
        assertThat(specifiedFlags).containsExactly(true, true, false);
        assertThat(analyses.getFirst().rows().getLast().verdict()).isEqualTo(BatchAnalysisRowVerdict.NOT_APPLICABLE);
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("An Incomplete analysis can be re-recorded and its rows replaced")
    void update_replacesRowsAndRecomputesVerdict_when_analysisIsIncomplete() {
        // Given
        BatchAnalysisResponse created = service.create(batchId, createRequest(List.of()));
        assertThat(created.verdict()).isEqualTo(BatchAnalysisVerdict.INCOMPLETE);

        UpdateBatchAnalysisRequest request =
                new UpdateBatchAnalysisRequest(LocalDate.of(2026, 9, 4), "J. Dupont", "INCOMING_CONTROL", specVersionId,
                        List.of(new BatchAnalysisRowRequest(viscosityId, new BigDecimal("2500"), null, null, null),
                                new BatchAnalysisRowRequest(appearanceId, null, "Clear", null, null)));

        // When
        BatchAnalysisResponse updated = service.update(created.id(), request);

        // Then
        assertThat(updated.verdict()).isEqualTo(BatchAnalysisVerdict.CONFORMING);
        assertThat(updated.rows()).hasSize(2);
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("A frozen analysis refuses to be re-recorded")
    void update_throwsResourceInUse_when_analysisIsFrozen() {
        // Given - a Conforming analysis is settled evidence (AC5)
        BatchAnalysisResponse created =
                service.create(batchId,
                        createRequest(List.of(
                                new BatchAnalysisRowRequest(viscosityId, new BigDecimal("2500"), null, null, null),
                                new BatchAnalysisRowRequest(appearanceId, null, "Clear", null, null))));
        assertThat(created.verdict()).isEqualTo(BatchAnalysisVerdict.CONFORMING);

        UpdateBatchAnalysisRequest request = new UpdateBatchAnalysisRequest(LocalDate.of(2026, 9, 5), "J. Dupont",
                "INCOMING_CONTROL", specVersionId, List.of());

        // When & Then
        assertThatThrownBy(() -> service.update(created.id(), request)).isInstanceOf(ResourceInUseException.class);
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("An inactive analysis type is refused")
    void create_throwsBusinessRule_when_analysisTypeIsInactive() {
        // Given - RETEST is seeded inactive in these fixtures
        CreateBatchAnalysisRequest request = new CreateBatchAnalysisRequest(LocalDate.of(2026, 9, 4), "J. Dupont",
                "RETEST", specVersionId, List.of());

        // When & Then
        assertThatThrownBy(() -> service.create(batchId, request)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("A cancelled analysis stays listed, keeps its rows and carries its reason")
    void cancel_keepsAnalysisListed_when_cancelled() {
        // Given
        BatchAnalysisResponse created = service.create(batchId, createRequest(List.of()));

        // When
        BatchAnalysisResponse cancelled =
                service.cancel(created.id(), new CancelBatchAnalysisRequest("Wrong specification pinned"));

        // Then
        assertThat(cancelled.cancelled()).isTrue();
        assertThat(cancelled.cancellationReason()).isEqualTo("Wrong specification pinned");
        assertThat(service.listForRawMaterial(rawMaterialId)).hasSize(1);
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("Releasing under concession sets both columns and moves the batch to Released")
    void releaseUnderConcession_setsBothColumnsAndReleases_when_batchIsInQuarantine() {
        // When
        BatchResponse response =
                batchService.releaseUnderConcession(batchId, new ReleaseUnderConcessionRequest("Minor drift"));

        // Then - the status is asserted by id, because BatchResponse projects statusCode through the read-only
        // @ManyToOne, which Hibernate does not refresh when batchStatusId changes inside the same persistence
        // context (the same reason the existing changeStatus tests assert statusId)
        assertThat(response.releasedUnderConcession()).isTrue();
        assertThat(response.concessionReason()).isEqualTo("Minor drift");
        assertThat(response.statusId()).isEqualTo(batchStatusRepository.findByCode("RELEASED").orElseThrow().getId());
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("A status change that revokes the release clears both concession columns")
    void changeStatus_clearsConcession_when_newStatusRevokesTheRelease() {
        // Given
        batchService.releaseUnderConcession(batchId, new ReleaseUnderConcessionRequest("Minor drift"));

        // When - back to the custom quarantine status, which is neither RELEASED nor EXPIRED
        BatchResponse response =
                batchService.changeStatus(rawMaterialId, batchId, new ChangeBatchStatusRequest(quarantineStatusId));

        // Then
        assertThat(response.releasedUnderConcession()).isFalse();
        assertThat(response.concessionReason()).isNull();
    }

    // ── fixtures ─────────────────────────────────────────────────────────

    private CreateBatchAnalysisRequest createRequest(List<BatchAnalysisRowRequest> rows) {
        return new CreateBatchAnalysisRequest(LocalDate.of(2026, 9, 4), "J. Dupont", "INCOMING_CONTROL", specVersionId,
                rows);
    }

    private RawMaterialSpecificationRow numericSpecRow(RawMaterialSpecificationVersion version,
            AnalysisDefinition definition) {
        return RawMaterialSpecificationRow.builder().version(version).analysisDefinition(definition)
                .type(AnalysisResultType.NUMERIC.name()).minValue(new BigDecimal("2400.000000"))
                .maxValue(new BigDecimal("3200.000000")).controlledValues(new ArrayList<>()).build();
    }

    private RawMaterialSpecificationRow controlledSpecRow(RawMaterialSpecificationVersion version,
            AnalysisDefinition definition) {
        RawMaterialSpecificationRow row = RawMaterialSpecificationRow.builder().version(version)
                .analysisDefinition(definition).type(AnalysisResultType.TEXT_CONTROLLED.name()).textValue("Clear")
                .controlledValues(new ArrayList<>()).build();
        row.getControlledValues().add(SpecRowControlledValue.builder().specificationRow(row).value("Clear").build());
        row.getControlledValues().add(SpecRowControlledValue.builder().specificationRow(row).value("Cloudy").build());
        return row;
    }

    private BatchAnalysisRowResponse rowFor(BatchAnalysisResponse response, UUID analysisDefinitionId) {
        return response.rows().stream().filter(row -> row.analysisDefinitionId().equals(analysisDefinitionId))
                .findFirst().orElseThrow();
    }

}
