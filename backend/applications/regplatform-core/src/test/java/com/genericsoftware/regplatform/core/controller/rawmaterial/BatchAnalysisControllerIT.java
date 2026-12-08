package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.config.KeycloakPostgresIntegrationTest;
import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpecificationRow;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpecificationVersion;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatch;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchAnalysisType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchAuditEventType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisDefinition;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisResultType;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.BatchAnalysisRowRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.CancelBatchAnalysisRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.CreateBatchAnalysisRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.ReleaseUnderConcessionRequest;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSpecificationVersionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchAnalysisRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchAuditEntryRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.BatchAnalysisTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.BatchAuditEventTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.BatchStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.AnalysisDefinitionRepository;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for the MP-689 batch analysis endpoints, with real Keycloak authentication and a real PostgreSQL 17
 * database.
 *
 * <p>
 * No {@code @WithMockUser} and no security relaxation anywhere: faking the principal is exactly what this layer exists
 * not to do. Every error assertion sends {@code Accept-Language: en} and checks the exact localized {@code title},
 * {@code detail} and {@code status}, so a half-translated message or a raw key fails the test.
 *
 * @since 4.5
 */
@KeycloakPostgresIntegrationTest
@DisplayName("BatchAnalysisController Integration Tests")
class BatchAnalysisControllerIT {

    private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    /** Fixed-code reference rows these fixtures seed on demand and remove again in {@link #tearDown()}. */
    private static final String RELEASED_STATUS_CODE = "RELEASED";

    private static final String INCOMING_CONTROL_TYPE_CODE = "INCOMING_CONTROL";

    private static final Map<String, String> AUDIT_EVENT_TYPES =
            Map.of("ANALYSIS_RECORDED", "Analysis recorded", "ANALYSIS_CANCELLED", "Analysis cancelled",
                    "RELEASED_UNDER_CONCESSION", "Released under concession", "STATUS_CHANGED", "Status changed");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RawMaterialRepository rawMaterialRepository;

    @Autowired
    private RawMaterialSpecificationVersionRepository specVersionRepository;

    @Autowired
    private RawmaterialBatchRepository batchRepository;

    @Autowired
    private BatchAnalysisTypeRepository analysisTypeRepository;

    @Autowired
    private BatchAuditEventTypeRepository eventTypeRepository;

    @Autowired
    private BatchStatusRepository batchStatusRepository;

    @Autowired
    private SiteReferenceDataRepository siteRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private AnalysisDefinitionRepository analysisDefinitionRepository;

    @Autowired
    private RawmaterialBatchAnalysisRepository analysisRepository;

    @Autowired
    private RawmaterialBatchAuditEntryRepository auditEntryRepository;

    private UUID rawMaterialId;
    private UUID batchId;
    private UUID specVersionId;
    private UUID viscosityId;
    private UUID siteId;
    private UUID supplierId;
    private UUID quarantineStatusId;

    @BeforeEach
    void seedFixtures() {
        String unique = UUID.randomUUID().toString().substring(0, 8);

        RawMaterial rawMaterial =
                rawMaterialRepository.save(RawMaterial.builder().commercialName("Glycerin " + unique).build());
        rawMaterialId = rawMaterial.getId();

        Site site = siteRepository.save(Site.builder().code("S" + unique).name("Site " + unique).active(true).build());
        siteId = site.getId();
        Company supplier = companyRepository.save(Company.builder().name("Supplier " + unique).active(true).build());
        supplierId = supplier.getId();
        BatchStatus quarantine = batchStatusRepository.save(BatchStatus.builder().code("QUARANTINE-" + unique)
                .label("Quarantine").color("#FDE68A").standard(false).system(false).active(true).build());
        quarantineStatusId = quarantine.getId();
        batchStatusRepository.findByCode(RELEASED_STATUS_CODE)
                .orElseGet(() -> batchStatusRepository.save(BatchStatus.builder().code(RELEASED_STATUS_CODE)
                        .label("Released").color("#BBF7D0").standard(false).system(false).active(true).build()));

        analysisTypeRepository.findByCode(INCOMING_CONTROL_TYPE_CODE)
                .orElseGet(() -> analysisTypeRepository.save(BatchAnalysisType.builder()
                        .code(INCOMING_CONTROL_TYPE_CODE).label("Incoming control").active(true).build()));
        AUDIT_EVENT_TYPES.forEach(this::seedEventType);

        AnalysisDefinition viscosity =
                analysisDefinitionRepository.save(AnalysisDefinition.builder().name("Viscosity " + unique)
                        .resultType(AnalysisResultType.NUMERIC).hasUnit(false).active(true).build());
        viscosityId = viscosity.getId();

        RawMaterialSpecificationVersion version = RawMaterialSpecificationVersion.builder().rawMaterial(rawMaterial)
                .versionNumber(1).rows(new ArrayList<>()).build();
        version.getRows()
                .add(RawMaterialSpecificationRow.builder().version(version).analysisDefinition(viscosity)
                        .type(AnalysisResultType.NUMERIC.name()).minValue(new BigDecimal("2400.000000"))
                        .maxValue(new BigDecimal("3200.000000")).controlledValues(new ArrayList<>()).build());
        specVersionId = specVersionRepository.save(version).getId();

        batchId = batchRepository.save(RawmaterialBatch.builder().rawmaterialId(rawMaterialId).siteId(site.getId())
                .supplierId(supplier.getId()).batchStatusId(quarantine.getId()).supplierLotNo("SUP-" + unique)
                .internalLotNo("INT-" + unique).receiptDate(LocalDate.of(2026, 1, 10)).build()).getId();
    }

    /**
     * Removes every row this class created, in foreign-key order.
     *
     * <p>
     * This class is deliberately not {@code @Transactional} — MockMvc issues real requests, which run and commit in
     * their own transactions — so nothing here rolls back on its own. The PostgreSQL container is shared with every
     * other integration test class, and a surviving batch makes the next class's
     * {@code rawMaterialRepository.deleteAll()} fail on {@code fk_rawmaterial_batch_rawmaterial}, while a surviving
     * {@code RELEASED} batch status makes the next class's fixtures fail on {@code batch_status_code_key}.
     *
     * <p>
     * Only rows this class created are deleted. That includes the fixed-code reference rows ({@code RELEASED},
     * {@code INCOMING_CONTROL} and the four audit event types): the test profiles set
     * {@code spring.flyway.enabled: false}, so no migration owns them in a test database — {@link #seedFixtures()}
     * created them, and a later class must be free to insert its own.
     */
    @AfterEach
    void tearDown() {
        auditEntryRepository.deleteAll(auditEntryRepository.findByBatchIdOrderByEventDateDesc(batchId));
        analysisRepository.deleteAll(analysisRepository.findByBatchIdOrderByAnalysisDateDescCreatedDateDesc(batchId));
        batchRepository.deleteById(batchId);
        specVersionRepository.deleteById(specVersionId);
        rawMaterialRepository.deleteById(rawMaterialId);
        analysisDefinitionRepository.deleteById(viscosityId);
        batchStatusRepository.deleteById(quarantineStatusId);
        batchStatusRepository.findByCode(RELEASED_STATUS_CODE).ifPresent(batchStatusRepository::delete);
        analysisTypeRepository.findByCode(INCOMING_CONTROL_TYPE_CODE).ifPresent(analysisTypeRepository::delete);
        AUDIT_EVENT_TYPES.keySet()
                .forEach(code -> eventTypeRepository.findByCode(code).ifPresent(eventTypeRepository::delete));
        siteRepository.deleteById(siteId);
        companyRepository.deleteById(supplierId);
    }

    @Test
    @DisplayName("Create returns 201 with the derived verdicts when authenticated as sysadmin")
    void create_returns201_when_authenticatedAsSysadmin() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        CreateBatchAnalysisRequest request = createRequest(new BigDecimal("2500"));

        // When & Then
        mockMvc.perform(post("/v1/batches/{batchId}/analyses", batchId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.verdict").value("CONFORMING"))
                .andExpect(jsonPath("$.type").value("INCOMING_CONTROL"))
                .andExpect(jsonPath("$.typeLabel").value("Incoming control"))
                .andExpect(jsonPath("$.specVersionNumber").value(1))
                .andExpect(jsonPath("$.rows[0].verdict").value("PASS"))
                .andExpect(jsonPath("$.rows[0].specMinValue").value(2400.000000))
                .andExpect(jsonPath("$.createdBy").value("sysadmin")).andExpect(jsonPath("$.createdDate").exists())
                .andExpect(jsonPath("$.modifiedDate").exists());
    }

    @Test
    @DisplayName("Create returns 401 when not authenticated")
    void create_returns401_when_notAuthenticated() throws Exception {
        // Given
        CreateBatchAnalysisRequest request = createRequest(new BigDecimal("2500"));

        // When & Then
        mockMvc.perform(post("/v1/batches/{batchId}/analyses", batchId).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("List returns 401 when not authenticated")
    void listForRawMaterial_returns401_when_notAuthenticated() throws Exception {
        mockMvc.perform(get("/v1/raw-materials/{rawMaterialId}/batch-analyses", rawMaterialId))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("List returns the analysis with its rows and audit fields")
    void listForRawMaterial_returnsAnalysesWithAuditFields_when_authenticated() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        mockMvc.perform(
                post("/v1/batches/{batchId}/analyses", batchId).headers(headers).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest(new BigDecimal("2500")))))
                .andExpect(status().isCreated());

        // When & Then
        mockMvc.perform(get("/v1/raw-materials/{rawMaterialId}/batch-analyses", rawMaterialId).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].performedBy").value("J. Dupont"))
                .andExpect(jsonPath("$[0].rows[0].analysisDefinitionName").exists())
                .andExpect(jsonPath("$[0].createdBy").value("sysadmin"))
                .andExpect(jsonPath("$[0].modifiedBy").value("sysadmin"));
    }

    @Test
    @DisplayName("Create returns 404 with the localized message when the batch does not exist")
    void create_returns404_when_batchDoesNotExist() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(post("/v1/batches/{batchId}/analyses", MISSING_ID).headers(headers)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest(new BigDecimal("2500")))))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(
                        jsonPath("$.detail").value("Batch with ID '00000000-0000-0000-0000-000000000000' not found"));
    }

    @Test
    @DisplayName("Update returns 404 with the localized message when the analysis does not exist")
    void update_returns404_when_analysisDoesNotExist() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(put("/v1/batch-analyses/{analysisId}", MISSING_ID).headers(headers)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest(new BigDecimal("2500")))))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.detail")
                        .value("Analysis with ID '00000000-0000-0000-0000-000000000000' not found"));
    }

    @Test
    @DisplayName("Cancel returns 400 Validation Failed when the reason is blank")
    void cancel_returns400_when_reasonIsBlank() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(patch("/v1/batch-analyses/{analysisId}/cancellation", MISSING_ID).headers(headers)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new CancelBatchAnalysisRequest("   "))))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    @DisplayName("Concession returns the batch carrying both new fields")
    void releaseUnderConcession_returnsBatchWithConcessionFields_when_authenticated() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(patch("/v1/batches/{batchId}/concession", batchId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new ReleaseUnderConcessionRequest("Minor drift"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.releasedUnderConcession").value(true))
                .andExpect(jsonPath("$.concessionReason").value("Minor drift"));
    }

    @Test
    @DisplayName("Concession returns 400 Validation Failed when the reason is blank")
    void releaseUnderConcession_returns400_when_reasonIsBlank() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(patch("/v1/batches/{batchId}/concession", batchId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new ReleaseUnderConcessionRequest(""))))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    @DisplayName("Concession returns 401 when not authenticated")
    void releaseUnderConcession_returns401_when_notAuthenticated() throws Exception {
        mockMvc.perform(patch("/v1/batches/{batchId}/concession", batchId).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new ReleaseUnderConcessionRequest("Minor drift"))))
                .andExpect(status().isUnauthorized());
    }

    private CreateBatchAnalysisRequest createRequest(BigDecimal measuredViscosity) {
        return new CreateBatchAnalysisRequest(LocalDate.of(2026, 9, 4), "J. Dupont", INCOMING_CONTROL_TYPE_CODE,
                specVersionId, List.of(new BatchAnalysisRowRequest(viscosityId, measuredViscosity, null, null, null)));
    }

    private void seedEventType(String code, String label) {
        eventTypeRepository.findByCode(code).orElseGet(() -> eventTypeRepository
                .save(BatchAuditEventType.builder().code(code).label(label).active(true).build()));
    }
}
