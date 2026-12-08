package com.genericsoftware.regplatform.core.controller.formula;

import com.genericsoftware.regplatform.core.config.KeycloakPostgresIntegrationTest;
import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPhase;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPhaseLine;
import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSite;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaAuditEventType;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.ProjectStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.RinseStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Currency;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.UnitType;
import com.genericsoftware.regplatform.core.domain.teammember.TeamMember;
import com.genericsoftware.regplatform.core.domain.variant.Variant;
import com.genericsoftware.regplatform.core.dto.formula.AddFormulaLineRequest;
import com.genericsoftware.regplatform.core.dto.formula.UpdateFormulaLineRequest;
import com.genericsoftware.regplatform.core.repository.formula.FormulaAuditEventRepository;
import com.genericsoftware.regplatform.core.repository.formula.FormulaPhaseLineRepository;
import com.genericsoftware.regplatform.core.repository.formula.FormulaPhaseRepository;
import com.genericsoftware.regplatform.core.repository.formula.FormulaPremixUseRepository;
import com.genericsoftware.regplatform.core.repository.formula.FormulaRepository;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSiteRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulaAuditEventTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulaStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.ProjectStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.RinseStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.CurrencyRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitTypeRepository;
import com.genericsoftware.regplatform.core.repository.teammember.TeamMemberRepository;
import com.genericsoftware.regplatform.core.repository.variant.VariantRepository;
import com.genericsoftware.regplatform.core.service.formula.FormulaCompositionService;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for MP-691's two new read endpoints and the pre-mix rules of the composition write endpoints, with
 * real Keycloak authentication and a real PostgreSQL 17 database.
 *
 * <p>
 * No {@code @WithMockUser} and no security relaxation anywhere: faking the principal is exactly what this layer exists
 * not to do. Every error assertion sends {@code Accept-Language} and checks the exact localized {@code title},
 * {@code detail} and {@code status}, so a half-translated message or a raw key fails the test.
 *
 * <p>
 * <strong>The five named {@code CHECK} constraints of the MP-691 migration are deliberately not asserted here.</strong>
 * No test harness in this repository runs Flyway - {@code PostgresApplicationContextInitializer} forces
 * {@code ddl-auto=create} and the profiles disable Flyway - so the schema under test is generated from the entities and
 * those constraints do not exist in it. A test that appeared to verify them would pass for the wrong reason.
 * {@code PremixLineMigrationSqlTest} guards the migration's text; every rule is covered here and in
 * {@code FormulaCompositionServiceTest} at the layer the user-facing message comes from.
 *
 * @since 1.0
 */
@KeycloakPostgresIntegrationTest
@DisplayName("Formula pre-mix composition Integration Tests")
class FormulaPremixCompositionIT {

    private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    private static final String KILOGRAM = "kg";

    private static final String EURO = "EUR";

    /**
     * The history event types MP-690's ingredient trail resolves by code; no migration owns them in a test database.
     */
    private static final Map<String, String> AUDIT_EVENT_TYPES = Map.of("CREATED", "Created", "INGREDIENT_ADDED",
            "Ingredient added", "INGREDIENT_REMOVED", "Ingredient removed");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FormulaRepository formulaRepository;

    @Autowired
    private FormulaPhaseRepository phaseRepository;

    @Autowired
    private FormulaAuditEventRepository auditEventRepository;

    @Autowired
    private FormulaPhaseLineRepository lineRepository;

    @Autowired
    private FormulaPremixUseRepository premixUseRepository;

    @Autowired
    private FormulaStatusRepository formulaStatusRepository;

    @Autowired
    private FormulaAuditEventTypeRepository auditEventTypeRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProjectStatusRepository projectStatusRepository;

    @Autowired
    private RinseStatusRepository rinseStatusRepository;

    @Autowired
    private VariantRepository variantRepository;

    @Autowired
    private SiteReferenceDataRepository siteRepository;

    @Autowired
    private TeamMemberRepository teamMemberRepository;

    @Autowired
    private RawMaterialRepository rawMaterialRepository;

    @Autowired
    private RawmaterialSiteRepository rawmaterialSiteRepository;

    @Autowired
    private UnitRepository unitRepository;

    @Autowired
    private UnitTypeRepository unitTypeRepository;

    @Autowired
    private CurrencyRepository currencyRepository;

    private UUID siteId;
    private UUID otherSiteId;
    private UUID formulaId;
    private UUID premixId;
    /** A second pre-mix, in a COMPOSITION-LOCKING status - AC1's "whatever their status" (F11). */
    private UUID lockedPremixId;
    /** The term both pre-mix codes contain, so one search returns both. */
    private String premixSearchTerm;
    private FormulaStatus developmentStatus;
    private FormulaStatus lockingStatus;
    private final List<UUID> createdRawMaterialIds = new ArrayList<>();
    private final List<UUID> createdFormulaIds = new ArrayList<>();
    private UUID unitId;
    private UUID unitTypeId;
    private UUID variantId;
    private UUID projectId;
    private UUID formulatorId;
    private boolean unitWasSeededHere;
    private boolean currencyWasSeededHere;

    @BeforeEach
    void seedFixtures() {
        Site site = siteRepository.save(Site.builder().code(unique("S")).name("Lyon Plant").active(true).build());
        siteId = site.getId();
        otherSiteId = siteRepository.save(Site.builder().code(unique("O")).name("Orleans Plant").active(true).build())
                .getId();
        formulatorId = teamMemberRepository.save(TeamMember.builder().username(unique("mdupont"))
                .displayName("M. Dupont").initials("MD").active(true).build()).getId();
        developmentStatus = formulaStatus();
        lockingStatus = lockingFormulaStatus();
        AUDIT_EVENT_TYPES.forEach(this::seedEventType);

        Project project = projectRepository.save(Project.builder().code(unique("P")).name("Hydrating serum line")
                .projectStatus(projectStatus()).rinseStatus(rinseStatus()).build());
        projectId = project.getId();
        Variant variant =
                variantRepository.save(Variant.builder().project(project).name("Rose").code(unique("V")).build());
        variantId = variant.getId();

        unitTypeId = unitTypeRepository.save(UnitType.builder().code(unique("WT")).name("Weight").active(true).build())
                .getId();
        // The code is the literal "kg" because that is the value the client's cost calculation tests for, and it is
        // found rather than created so a sibling class that already owns the row is not duplicated on a unique column.
        Unit kilogram = unitRepository.findByCode(KILOGRAM)
                .orElseGet(() -> unitRepository.save(Unit.builder().code(KILOGRAM).name("Kilogram")
                        .unitType(unitTypeRepository.findById(unitTypeId).orElseThrow()).isDefault(false).active(true)
                        .build()));
        unitId = kilogram.getId();
        unitWasSeededHere = kilogram.getUnitType().getId().equals(unitTypeId);
        // The schema under test is generated from the entities, so V010's currency rows do not exist here: the price
        // rows' currency is found or created like the unit above, or every insert fails fk_rawmaterial_site_currency.
        currencyWasSeededHere = !currencyRepository.existsById(EURO);
        if (currencyWasSeededHere) {
            currencyRepository.save(Currency.builder().code(EURO).name("Euro").active(true).build());
        }

        formulaId = saveFormula(variant, developmentStatus, unique("F"), "Day cream", false);
        premixSearchTerm = unique("PMX");
        premixId = saveFormula(variant, developmentStatus, premixSearchTerm, "Preservative base", true);
        // AC1 has no status filter, and the only test that runs the query used to seed its single pre-mix through a
        // deliberately NON-locking status - so `AND st.locksComposition = false` could have been added to the query
        // with the suite staying green. This second candidate is in a composition-locking status for that reason.
        lockedPremixId = saveFormula(variant, lockingStatus, premixSearchTerm + "-V", "Validated base", true);
        seedPremixComposition();
    }

    /**
     * Two ingredients at 50 % each, priced 2.00 and 4.00 EUR/kg at {@link #siteId} - AC2's arithmetic - and 6.00 and
     * 10.00 at {@link #otherSiteId}, which is AC3's.
     *
     * <p>
     * The lines are written straight through the repository rather than through the composition endpoint: the endpoint
     * applies MP-690's raw-material eligibility rules, which would need an internal status fixture this test does not
     * otherwise care about.
     */
    private void seedPremixComposition() {
        FormulaPhase phase =
                phaseRepository.save(FormulaPhase.builder().formulaId(premixId).label("A").sortOrder(0).build());
        savePremixIngredient(phase, 0, "Cheap oil", "2.00", "6.00", new BigDecimal("50"));
        savePremixIngredient(phase, 1, "Dear extract", "4.00", "10.00", new BigDecimal("50"));
    }

    private void savePremixIngredient(FormulaPhase phase, int sortOrder, String name, String priceHere,
            String priceElsewhere, BigDecimal percentage) {
        RawMaterial material = rawMaterialRepository.save(RawMaterial.builder().commercialName(unique(name)).build());
        createdRawMaterialIds.add(material.getId());
        savePrice(material.getId(), siteId, priceHere);
        savePrice(material.getId(), otherSiteId, priceElsewhere);
        lineRepository.save(FormulaPhaseLine.builder().formulaId(premixId).phase(phase).rawMaterial(material)
                .percentage(percentage).isQsp(false).sortOrder(sortOrder).notIncluded(false).build());
    }

    private void savePrice(UUID rawMaterialId, UUID priceSiteId, String price) {
        rawmaterialSiteRepository.save(
                RawmaterialSite.builder().rawmaterialId(rawMaterialId).siteId(priceSiteId).rawmaterialCode(unique("RM"))
                        .pricePerUnit(new BigDecimal(price)).currencyCode(EURO).unitId(unitId).build());
    }

    /**
     * Removes every row this class created, in foreign-key order.
     *
     * <p>
     * This class is deliberately not {@code @Transactional} - MockMvc issues real requests, which commit in their own
     * transactions - so nothing rolls back on its own, and the PostgreSQL container is shared with every other
     * integration test class.
     */
    @AfterEach
    void tearDown() {
        createdFormulaIds.forEach(id -> premixUseRepository.deleteAll(premixUseRepository.findByFormula_Id(id)));
        createdFormulaIds.forEach(id -> lineRepository.deleteAll(lineRepository.findCompositionByFormulaId(id)));
        createdFormulaIds
                .forEach(id -> phaseRepository.deleteAll(phaseRepository.findByFormulaIdOrderBySortOrderAsc(id)));
        createdFormulaIds.forEach(this::deleteAuditTrailAndFormula);
        createdRawMaterialIds.forEach(this::deletePricesOf);
        createdRawMaterialIds.forEach(rawMaterialRepository::deleteById);
        if (unitWasSeededHere) {
            unitRepository.deleteById(unitId);
        }
        if (currencyWasSeededHere) {
            currencyRepository.deleteById(EURO);
        }
        unitTypeRepository.deleteById(unitTypeId);
        variantRepository.deleteById(variantId);
        projectRepository.deleteById(projectId);
        teamMemberRepository.deleteById(formulatorId);
        siteRepository.deleteById(siteId);
        siteRepository.deleteById(otherSiteId);
        AUDIT_EVENT_TYPES.keySet()
                .forEach(code -> auditEventTypeRepository.findByCode(code).ifPresent(auditEventTypeRepository::delete));
    }

    // -----------------------------------------------------------------
    // GET /v1/formulas/premix-candidates
    // -----------------------------------------------------------------

    @Test
    @DisplayName("premix-candidates returns 401 when not authenticated")
    void premixCandidates_returns401_when_notAuthenticated() throws Exception {
        mockMvc.perform(get("/v1/formulas/premix-candidates").param("q", "PMX").param("siteId", siteId.toString()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("AC1: premix-candidates offers a DEVELOPMENT pre-mix with its status and its own total as entered")
    void premixCandidates_returnsTheDevelopmentPremix_when_authenticated() throws Exception {
        String code = formulaRepository.findById(premixId).orElseThrow().getCode();

        mockMvc.perform(get("/v1/formulas/premix-candidates").headers(englishHeaders()).param("q", code).param("siteId",
                siteId.toString())).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].premixFormulaId").value(premixId.toString()))
                .andExpect(jsonPath("$[0].code").value(code))
                .andExpect(jsonPath("$[0].name").value("Preservative base"))
                .andExpect(jsonPath("$[0].statusLabel").value("Development"))
                .andExpect(jsonPath("$[0].statusColor").exists())
                .andExpect(jsonPath("$[0].premixTotalPercent").value(100.00000))
                .andExpect(jsonPath("$[0].kind").doesNotExist());
    }

    @Test
    @DisplayName("AC1: premix-candidates offers a pre-mix WHATEVER its status - a composition-locking one is listed beside a Development one")
    void premixCandidates_offersBothStatuses_when_onePremixIsCompositionLocking() throws Exception {
        assertThat(lockingStatus.getLocksComposition()).isTrue();

        mockMvc.perform(get("/v1/formulas/premix-candidates").headers(englishHeaders()).param("q", premixSearchTerm)
                .param("siteId", siteId.toString())).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].premixFormulaId").value(premixId.toString()))
                .andExpect(jsonPath("$[0].statusLabel").value(developmentStatus.getLabel()))
                .andExpect(jsonPath("$[1].premixFormulaId").value(lockedPremixId.toString()))
                .andExpect(jsonPath("$[1].statusLabel").value(lockingStatus.getLabel()));
    }

    @Test
    @DisplayName("premix-candidates returns an empty list for a blank term, and never offers a formula that is not a pre-mix")
    void premixCandidates_returnsEmptyList_when_termIsBlankOrMatchesNoPremix() throws Exception {
        String ordinaryCode = formulaRepository.findById(formulaId).orElseThrow().getCode();

        mockMvc.perform(get("/v1/formulas/premix-candidates").headers(englishHeaders()).param("q", "   ")
                .param("siteId", siteId.toString())).andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get("/v1/formulas/premix-candidates").headers(englishHeaders()).param("q", ordinaryCode)
                .param("siteId", siteId.toString())).andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("F11: a term carrying CR/LF is answered normally, and the term itself never reaches the log")
    void premixCandidates_answersNormally_when_theTermCarriesAnEmbeddedNewline() throws Exception {
        // q carries no constraint - it is free text - so the guard cannot be a @Pattern as it is on the exclusion
        // level (see updateLine_returns400_when_theLevelCarriesAnEmbeddedNewline). It is structural instead: the
        // service logs the term's LENGTH, so there is no value to forge a second log record with.
        mockMvc.perform(get("/v1/formulas/premix-candidates").headers(englishHeaders())
                .param("q", premixSearchTerm + "\n2026-10-22 ERROR forged log line").param("siteId", siteId.toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("F10: a term of '%' matches a literal per cent rather than every pre-mix in the tenant")
    void premixCandidates_matchesTheWildcardLiterally_when_theTermIsAPerCentSign() throws Exception {
        // Neither fixture's code or name carries a per cent sign, so the wildcard-escaped term matches neither. The
        // assertion names them rather than demanding a globally empty list: this class shares the database.
        mockMvc.perform(get("/v1/formulas/premix-candidates").headers(englishHeaders()).param("q", "%").param("siteId",
                siteId.toString())).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.premixFormulaId == '" + premixId + "')]").isEmpty())
                .andExpect(jsonPath("$[?(@.premixFormulaId == '" + lockedPremixId + "')]").isEmpty());
    }

    @Test
    @DisplayName("premix-candidates returns 400 when siteId is missing or is not a UUID")
    void premixCandidates_returns400_when_siteIdIsMissingOrMalformed() throws Exception {
        mockMvc.perform(get("/v1/formulas/premix-candidates").headers(englishHeaders()).param("q", "PMX"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        mockMvc.perform(get("/v1/formulas/premix-candidates").headers(englishHeaders()).param("q", "PMX")
                .param("siteId", "not-a-uuid")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    // -----------------------------------------------------------------
    // GET /v1/formulas/{formulaId}/premix-tree
    // -----------------------------------------------------------------

    @Test
    @DisplayName("premix-tree returns 401 when not authenticated")
    void premixTree_returns401_when_notAuthenticated() throws Exception {
        mockMvc.perform(get("/v1/formulas/{formulaId}/premix-tree", premixId).param("siteId", siteId.toString()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("AC2: premix-tree serves each ingredient's share and its price per kg at the requested site")
    void premixTree_servesTheSharesAndPrices_when_readForTheEditingFormulasSite() throws Exception {
        mockMvc.perform(get("/v1/formulas/{formulaId}/premix-tree", premixId).headers(englishHeaders()).param("siteId",
                siteId.toString())).andExpect(status().isOk())
                .andExpect(jsonPath("$.premixFormulaId").value(premixId.toString()))
                .andExpect(jsonPath("$.industrialSiteId").value(siteId.toString()))
                .andExpect(jsonPath("$.totalPercent").value(100.00000)).andExpect(jsonPath("$.depth").value(1))
                .andExpect(jsonPath("$.nodes.length()").value(2))
                .andExpect(jsonPath("$.nodes[0].percentInPremix").value(50.00000))
                .andExpect(jsonPath("$.nodes[0].percentageTyped").value(true))
                .andExpect(jsonPath("$.nodes[0].qspLine").value(false))
                .andExpect(jsonPath("$.nodes[0].pricePerKg").value(2.0000))
                .andExpect(jsonPath("$.nodes[0].currencyCode").value(EURO))
                .andExpect(jsonPath("$.nodes[0].unitCode").value(KILOGRAM))
                .andExpect(jsonPath("$.nodes[0].premixFormulaId", nullValue()))
                .andExpect(jsonPath("$.nodes[0].notIncluded").value(false))
                .andExpect(jsonPath("$.nodes[0].notIncludedLevel", nullValue()))
                .andExpect(jsonPath("$.nodes[0].children").isEmpty())
                .andExpect(jsonPath("$.nodes[1].pricePerKg").value(4.0000));
    }

    @Test
    @DisplayName("AC3: the same pre-mix read for ANOTHER site is priced with that other site's figures")
    void premixTree_usesTheOtherSitesPrices_when_readForAnotherSite() throws Exception {
        mockMvc.perform(get("/v1/formulas/{formulaId}/premix-tree", premixId).headers(englishHeaders()).param("siteId",
                otherSiteId.toString())).andExpect(status().isOk())
                .andExpect(jsonPath("$.industrialSiteId").value(otherSiteId.toString()))
                .andExpect(jsonPath("$.nodes[0].pricePerKg").value(6.0000))
                .andExpect(jsonPath("$.nodes[1].pricePerKg").value(10.0000));
    }

    @Test
    @DisplayName("premix-tree returns 404 with the localized message when the formula does not exist")
    void premixTree_returns404_when_formulaDoesNotExist() throws Exception {
        mockMvc.perform(get("/v1/formulas/{formulaId}/premix-tree", MISSING_ID).headers(englishHeaders())
                .param("siteId", siteId.toString())).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404)).andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(
                        jsonPath("$.detail").value("Formula with ID '00000000-0000-0000-0000-000000000000' not found"));
    }

    @Test
    @DisplayName("premix-tree returns 400 when siteId is missing")
    void premixTree_returns400_when_siteIdIsMissing() throws Exception {
        mockMvc.perform(get("/v1/formulas/{formulaId}/premix-tree", premixId).headers(englishHeaders()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
    }

    // -----------------------------------------------------------------
    // The write rules, through PUT /v1/formulas/{id}/lines/{lineId}
    // -----------------------------------------------------------------

    @Test
    @DisplayName("AC7: a line naming both a raw material and a pre-mix is refused with the exact localized message")
    void updateLine_returns400_when_bothReferencesNamed() throws Exception {
        UUID lineId = addEmptyLine();

        mockMvc.perform(putLine(lineId,
                new UpdateFormulaLineRequest("A", createdRawMaterialIds.get(0), premixId, new BigDecimal("5"), false,
                        null, null, false, null)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.detail")
                        .value("A composition line references either one raw material or one pre-mix, never both."));
    }

    @Test
    @DisplayName("AC6: a formula that would contain itself is refused with the exact localized message")
    void updateLine_returns400_when_theFormulaWouldContainItself() throws Exception {
        UUID lineId = addEmptyLine();
        markAsPremix(formulaId);

        mockMvc.perform(putLine(lineId, premixLineBody(formulaId, null))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.detail").value(
                        "Adding this pre-mix would make the formula contain itself, directly or through another pre-mix."));
    }

    @Test
    @DisplayName("a formula that is not a pre-mix cannot be used as an ingredient - exact localized message")
    void updateLine_returns400_when_referencedFormulaIsNotAPremix() throws Exception {
        UUID lineId = addEmptyLine();
        UUID ordinary = saveFormula(variantRepository.findById(variantId).orElseThrow(), formulaStatus(), unique("ORD"),
                "Another day cream", false);

        mockMvc.perform(putLine(lineId, premixLineBody(ordinary, null))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.detail")
                        .value("This formula is not a pre-mix and cannot be used as an ingredient."));
    }

    @Test
    @DisplayName("AC11: on a pre-mix formula a ticked line with no level is refused, in English and in French")
    void updateLine_returns400_when_notIncludedHasNoLevelOnAPremixFormula() throws Exception {
        UUID lineId = addEmptyLine();
        markAsPremix(formulaId);
        UpdateFormulaLineRequest ticked = premixLineBody(premixId, null, true, null);

        mockMvc.perform(putLine(lineId, ticked)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.detail")
                        .value("Choose where this ingredient is excluded: this pre-mix or the final formula."));

        HttpHeaders french = authHelper.sysadminHeaders();
        french.set("Accept-Language", "fr");
        french.setContentType(MediaType.APPLICATION_JSON);
        mockMvc.perform(put("/v1/formulas/{formulaId}/lines/{lineId}", formulaId, lineId).headers(french)
                .content(objectMapper.writeValueAsString(ticked))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Échec de la validation")).andExpect(jsonPath("$.detail")
                        .value("Choisissez où cet ingrédient est exclu : ce pré-mélange ou la formule finale."));
    }

    @Test
    @DisplayName("AC11: on a formula that is NOT a pre-mix a level is refused with the exact localized message")
    void updateLine_returns400_when_aLevelIsSetOnANonPremixFormula() throws Exception {
        UUID lineId = addEmptyLine();

        mockMvc.perform(putLine(lineId, premixLineBody(premixId, "THIS_PREMIX", true, null)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.detail").value("A level cannot be set on a formula that is not a pre-mix."));
    }

    @Test
    @DisplayName("a malformed exclusion level is refused by the request's own whitelist, before the value is logged or echoed")
    void updateLine_returns400_when_theLevelCodeIsMalformed() throws Exception {
        UUID lineId = addEmptyLine();
        // Even where a level WOULD be meaningful, the shape is checked before any business rule: the service's own
        // re-check renders the submitted text as {0}, and nothing untrusted may reach a formatter or a log line.
        markAsPremix(formulaId);

        mockMvc.perform(putLine(lineId, premixLineBody(premixId, "this_premix", true, null)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.detail").value("Validation failed for one or more fields"))
                .andExpect(jsonPath("$.errors[0].detail")
                        .value("The exclusion level must be THIS_PREMIX or FINAL_FORMULA"))
                .andExpect(jsonPath("$.errors[0].pointer").value("#/notIncludedLevel"));
    }

    @Test
    @DisplayName("an exclusion level carrying an embedded newline is refused, so no forged line can reach the log")
    void updateLine_returns400_when_theLevelCarriesAnEmbeddedNewline() throws Exception {
        UUID lineId = addEmptyLine();
        markAsPremix(formulaId);

        mockMvc.perform(putLine(lineId, premixLineBody(premixId, "THIS_PREMIX\nWARN forged log line", true, null)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.errors[0].detail")
                        .value("The exclusion level must be THIS_PREMIX or FINAL_FORMULA"));
    }

    @Test
    @DisplayName("AC6: a chain past the five-level ceiling is refused with the numeral substituted, in English and in French")
    void updateLine_returns400WithTheDepthNumeral_when_theWholeChainExceedsTheCeiling() throws Exception {
        UUID lineId = addEmptyLine();
        UUID deepest = seedPremixChain(FormulaCompositionService.MAX_PREMIX_DEPTH + 1);

        mockMvc.perform(putLine(lineId, premixLineBody(deepest, null))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.detail")
                        .value("This pre-mix nests pre-mixes more than 5 levels deep, which is the maximum allowed."));

        mockMvc.perform(put("/v1/formulas/{formulaId}/lines/{lineId}", formulaId, lineId).headers(frenchHeaders())
                .content(objectMapper.writeValueAsString(premixLineBody(deepest, null))))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Échec de la validation"))
                .andExpect(jsonPath("$.detail").value(
                        "Ce pré-mélange imbrique des pré-mélanges sur plus de 5 niveaux, ce qui est le maximum autorisé."));
    }

    @Test
    @DisplayName("AC6: the ceiling measures the chain ABOVE the edited formula, through the usage rows the endpoint writes")
    void updateLine_returns400_when_theChainOfConsumersAboveReachesTheCeiling() throws Exception {
        markAsPremix(formulaId);
        // Built through addPremixLine, so every level creates a real formula_premix_use row - the executable twin of
        // the stubbed unit cases, and the ONLY test in which heightAbove measures a non-empty result. Four consumers
        // whose outermost is itself an unconsumed pre-mix means the edited formula already sits five levels inside
        // others, so the leaf below it would make the stored chain six deep.
        List<UUID> consumers = seedConsumingChain(FormulaCompositionService.MAX_PREMIX_DEPTH - 1);
        assertThat(premixUseRepository.countByPremixFormula_Id(formulaId)).isEqualTo(1L);
        UUID leafPremixId = saveFormula(variantRepository.findById(variantId).orElseThrow(), developmentStatus,
                unique("LEAF"), "Leaf base", true);
        UUID lineId = addEmptyLine();

        mockMvc.perform(putLine(lineId, premixLineBody(leafPremixId, null))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.detail")
                        .value("This pre-mix nests pre-mixes more than 5 levels deep, which is the maximum allowed."));

        // One level removed ABOVE - nothing changed below - and the very same leaf is accepted: the refusal came from
        // the upward walk and from nowhere else.
        UUID topConsumer = consumers.getLast();
        UUID topLineId = lineRepository.findCompositionByFormulaId(topConsumer).getFirst().getId();
        mockMvc.perform(
                delete("/v1/formulas/{formulaId}/lines/{lineId}", topConsumer, topLineId).headers(englishHeaders()))
                .andExpect(status().isNoContent());

        mockMvc.perform(putLine(lineId, premixLineBody(leafPremixId, null))).andExpect(status().isOk())
                .andExpect(jsonPath("$.lines[?(@.premixFormulaId == '" + leafPremixId + "')]").exists());
    }

    @Test
    @DisplayName("isQsp is mandatory on the line body - 400 Validation Failed")
    void updateLine_returns400_when_isQspIsMissing() throws Exception {
        UUID lineId = addEmptyLine();

        mockMvc.perform(putLine(lineId, Map.of("phase", "A", "premixFormulaId", premixId.toString())))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    @DisplayName("updateLine returns 401 when not authenticated")
    void updateLine_returns401_when_notAuthenticated() throws Exception {
        mockMvc.perform(put("/v1/formulas/{formulaId}/lines/{lineId}", formulaId, MISSING_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(premixLineBody(premixId, null))))
                .andExpect(status().isUnauthorized());
    }

    // -----------------------------------------------------------------
    // The served line, the history trail and the usage record
    // -----------------------------------------------------------------

    @Test
    @DisplayName("the composition serves the pre-mix trio and the Not included pair, and no line kind at all")
    void getComposition_servesThePremixFieldsAndNoKind_when_aLineReferencesAPremix() throws Exception {
        UUID lineId = addEmptyLine();
        String premixCode = formulaRepository.findById(premixId).orElseThrow().getCode();
        mockMvc.perform(putLine(lineId, premixLineBody(premixId, null))).andExpect(status().isOk());

        mockMvc.perform(get("/v1/formulas/{formulaId}/composition", formulaId).headers(englishHeaders()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.lines[0].premixFormulaId").value(premixId.toString()))
                .andExpect(jsonPath("$.lines[0].premixCode").value(premixCode))
                .andExpect(jsonPath("$.lines[0].premixName").value("Preservative base"))
                .andExpect(jsonPath("$.lines[0].rawMaterialId", nullValue()))
                .andExpect(jsonPath("$.lines[0].commercialName").value(""))
                .andExpect(jsonPath("$.lines[0].notIncluded").value(false))
                .andExpect(jsonPath("$.lines[0].notIncludedLevel", nullValue()))
                .andExpect(jsonPath("$.lines[0].kind").doesNotExist());
    }

    @Test
    @DisplayName("a pre-mix arriving on a line is recorded in the History trail by its CODE, attributed to the caller")
    void updateLine_recordsTheIngredientEvent_when_aPremixIsAssigned() throws Exception {
        UUID lineId = addEmptyLine();
        String premixCode = formulaRepository.findById(premixId).orElseThrow().getCode();
        mockMvc.perform(putLine(lineId, premixLineBody(premixId, null))).andExpect(status().isOk());

        mockMvc.perform(get("/v1/formulas/{id}/audit-events", formulaId).headers(englishHeaders()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.type == 'INGREDIENT_ADDED')].detail").value(premixCode))
                .andExpect(jsonPath("$.content[?(@.type == 'INGREDIENT_ADDED')].by")
                        .value(KeycloakAuthHelper.SYSADMIN_USER));
    }

    @Test
    @DisplayName("AC10: the daughters alert reads 2 after two formulas use the pre-mix, and 1 after one removes it")
    void daughters_countsTwoThenOne_when_aPremixLineIsAddedAndRemoved() throws Exception {
        Variant variant = variantRepository.findById(variantId).orElseThrow();
        UUID secondFormulaId = saveFormula(variant, developmentStatus, unique("F2"), "Night cream", false);
        // Each of these is POST-an-empty-line followed by the PUT that names the pre-mix: the POST records nothing,
        // so a count of 2 here is proof the PUT is what reconciled the usage record.
        UUID firstLineId = addPremixLine(formulaId);
        UUID secondLineId = addPremixLine(secondFormulaId);

        mockMvc.perform(get("/v1/formulas/{id}/daughters", premixId).headers(englishHeaders()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        assertThat(premixUseRepository.countByPremixFormula_Id(premixId)).isEqualTo(2L);

        mockMvc.perform(delete("/v1/formulas/{formulaId}/lines/{lineId}", secondFormulaId, secondLineId)
                .headers(englishHeaders())).andExpect(status().isNoContent());

        mockMvc.perform(get("/v1/formulas/{id}/daughters", premixId).headers(englishHeaders()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(formulaId.toString()));
        assertThat(premixUseRepository.countByPremixFormula_Id(premixId)).isEqualTo(1L);
        assertThat(firstLineId).isNotNull();
    }

    @Test
    @DisplayName("AC10: un-ticking the pre-mix flag is refused while a composition line consumes the formula - exact localized 409")
    void updateFormula_returns409_when_thePremixFlagIsClearedWhileConsumed() throws Exception {
        addPremixLine(formulaId);
        String daughterCode = formulaRepository.findById(formulaId).orElseThrow().getCode();

        // The exact detail, not only the code: the message substitutes a COUNT and a LIST of codes, and nothing else
        // in the suite would notice the two being swapped or the wording drifting.
        mockMvc.perform(put("/v1/formulas/{id}", premixId).headers(englishHeaders())
                .content(objectMapper.writeValueAsString(Map.of("isPremix", false)))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409)).andExpect(jsonPath("$.title").value("Duplicate Resource"))
                .andExpect(jsonPath("$.detail").value(
                        "This formula can no longer be marked as a pre-mix: it is used by 1 daughter formula(s) ("
                                + daughterCode + ")"));

        mockMvc.perform(put("/v1/formulas/{id}", premixId).headers(frenchHeaders())
                .content(objectMapper.writeValueAsString(Map.of("isPremix", false)))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Ressource en doublon"))
                .andExpect(jsonPath("$.detail").value(
                        "Cette formule ne peut plus être marquée comme pré-mélange : elle est utilisée par 1 formule(s) fille(s) ("
                                + daughterCode + ")"));
        assertThat(formulaRepository.findById(premixId).orElseThrow().getIsPremix()).isTrue();
    }

    @Test
    @DisplayName("S7: the OTHER direction - marking a formula a pre-mix is refused while a ticked line has no level, in English and in French")
    void updateFormula_returns400_when_thePremixFlagIsSetWhileATickedLineHasNoLevel() throws Exception {
        UUID lineId = addEmptyLine();
        // Legal BEFORE the flip and incomplete after it: on a formula that is not a pre-mix no level is asked for,
        // which is exactly the pair rule S7 refuses to carry across the flip.
        mockMvc.perform(putLine(lineId, premixLineBody(premixId, null, true, null))).andExpect(status().isOk());

        mockMvc.perform(put("/v1/formulas/{id}", formulaId).headers(englishHeaders())
                .content(objectMapper.writeValueAsString(Map.of("isPremix", true)))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.detail").value(
                        "Some ingredients are marked Not included with no level. Set a level on each, or untick them, before making this formula a pre-mix."));

        mockMvc.perform(put("/v1/formulas/{id}", formulaId).headers(frenchHeaders())
                .content(objectMapper.writeValueAsString(Map.of("isPremix", true)))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Échec de la validation")).andExpect(jsonPath("$.detail").value(
                        "Certains ingrédients sont marqués Non inclus sans niveau. Définissez un niveau sur chacun, ou décochez-les, avant de faire de cette formule un pré-mélange."));
        assertThat(formulaRepository.findById(formulaId).orElseThrow().getIsPremix()).isFalse();
    }

    // -----------------------------------------------------------------
    // Fixtures and request helpers
    // -----------------------------------------------------------------

    private HttpHeaders englishHeaders() {
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    private HttpHeaders frenchHeaders() {
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "fr");
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder putLine(UUID lineId, Object body)
            throws Exception {
        return putLineOf(formulaId, lineId, body);
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder putLineOf(UUID owningFormulaId,
            UUID lineId, Object body) throws Exception {
        return put("/v1/formulas/{formulaId}/lines/{lineId}", owningFormulaId, lineId).headers(englishHeaders())
                .content(objectMapper.writeValueAsString(body));
    }

    private UpdateFormulaLineRequest premixLineBody(UUID premixFormulaId, String level) {
        return premixLineBody(premixFormulaId, level, false, null);
    }

    private UpdateFormulaLineRequest premixLineBody(UUID premixFormulaId, String level, boolean notIncluded,
            String lot) {
        return new UpdateFormulaLineRequest("A", null, premixFormulaId, new BigDecimal("8"), false, lot, null,
                notIncluded, level);
    }

    /** Adds an empty line to the edited formula and answers its id. */
    private UUID addEmptyLine() throws Exception {
        return addEmptyLineTo(formulaId);
    }

    /** Adds an empty line to the given formula and answers its id - the POST takes no reference at all. */
    private UUID addEmptyLineTo(UUID owningFormulaId) throws Exception {
        String body = mockMvc
                .perform(post("/v1/formulas/{formulaId}/lines", owningFormulaId).headers(englishHeaders())
                        .content(objectMapper.writeValueAsString(new AddFormulaLineRequest(null, "A"))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return UUID.fromString(objectMapper.readTree(body).get("createdLineId").asText());
    }

    /**
     * Points a line of the given formula at {@link #premixId} THE WAY THE PRODUCT DOES: a POST that creates an empty
     * line, then the full-replacement PUT that owns every pre-mix rule. There is no other way - the add endpoint
     * accepts no reference, which is why this helper is two calls and not one.
     *
     * @param consumingFormulaId the formula gaining the pre-mix line
     * @return the new line's id
     */
    private UUID addPremixLine(UUID consumingFormulaId) throws Exception {
        return addPremixLineReferencing(consumingFormulaId, premixId);
    }

    /**
     * Points a line of {@code consumingFormulaId} at ANY pre-mix, the same two-call way the product does.
     *
     * @param consumingFormulaId the formula gaining the pre-mix line
     * @param referencedPremixId the pre-mix it is to consume
     * @return the new line's id
     */
    private UUID addPremixLineReferencing(UUID consumingFormulaId, UUID referencedPremixId) throws Exception {
        UUID lineId = addEmptyLineTo(consumingFormulaId);
        mockMvc.perform(putLineOf(consumingFormulaId, lineId, premixLineBody(referencedPremixId, null)))
                .andExpect(status().isOk());
        return lineId;
    }

    /**
     * Stacks {@code levels} pre-mix formulas ABOVE the edited formula, each consuming the one below THROUGH THE
     * ENDPOINT, so every level leaves a {@code formula_premix_use} row for the upward walk to read.
     *
     * <p>
     * This is the opposite direction of {@link #seedPremixChain(int)}, which writes lines straight through the
     * repository and therefore creates no usage row at all - the reason the upward half of the ceiling had no
     * executable coverage. Each save here is accepted on its own: the chain below grows by one level per step while the
     * formula being edited is, each time, a pre-mix nobody consumes yet.
     *
     * @param levels how many consuming formulas to stack
     * @return the consumers, outermost last
     */
    private List<UUID> seedConsumingChain(int levels) throws Exception {
        Variant variant = variantRepository.findById(variantId).orElseThrow();
        List<UUID> consumers = new ArrayList<>();
        UUID consumed = formulaId;
        for (int level = 0; level < levels; level++) {
            UUID consumer =
                    saveFormula(variant, developmentStatus, unique("UP" + level), "Level " + level + " above", true);
            addPremixLineReferencing(consumer, consumed);
            consumers.add(consumer);
            consumed = consumer;
        }
        return consumers;
    }

    /**
     * Chains {@code levels} pre-mix formulas, each consuming the next through a real composition line, and answers the
     * TOP of the chain - the one a line would reference. The lines are written straight through the repository, so no
     * {@code formula_premix_use} row is created and the chain is measured DOWNWARD from the top.
     *
     * @param levels how many pre-mixes the chain holds
     * @return the id of the outermost pre-mix
     */
    private UUID seedPremixChain(int levels) {
        Variant variant = variantRepository.findById(variantId).orElseThrow();
        List<UUID> chain = new ArrayList<>();
        for (int level = 0; level < levels; level++) {
            chain.add(saveFormula(variant, developmentStatus, unique("CH" + level), "Chain level " + level, true));
        }
        for (int level = 0; level + 1 < levels; level++) {
            UUID owner = chain.get(level);
            FormulaPhase phase =
                    phaseRepository.save(FormulaPhase.builder().formulaId(owner).label("A").sortOrder(0).build());
            lineRepository.save(FormulaPhaseLine.builder().formulaId(owner).phase(phase)
                    .premixFormula(formulaRepository.findById(chain.get(level + 1)).orElseThrow())
                    .percentage(new BigDecimal("100")).isQsp(false).sortOrder(0).notIncluded(false).build());
        }
        return chain.getFirst();
    }

    private void markAsPremix(UUID id) {
        Formula entity = formulaRepository.findById(id).orElseThrow();
        entity.setIsPremix(true);
        formulaRepository.save(entity);
    }

    private UUID saveFormula(Variant variant, FormulaStatus status, String code, String name, boolean isPremix) {
        UUID id = formulaRepository.save(Formula.builder().variant(variant).code(code).name(name)
                .site(siteRepository.findById(siteId).orElseThrow())
                .formulator(teamMemberRepository.findById(formulatorId).orElseThrow()).status(status).isPremix(isPremix)
                .build()).getId();
        createdFormulaIds.add(id);
        return id;
    }

    /** Deleting the formula cascades its History trail - {@code fk_formula_audit_event_formula ON DELETE CASCADE}. */
    private void deleteAuditTrailAndFormula(UUID id) {
        // the composition endpoints write History rows (formula_audit_event.formula_id); without removing them first
        // the
        // formula cannot be deleted, its project stays behind, and every later test collides on the project's unique
        // name
        auditEventRepository.deleteAll(auditEventRepository.findByFormula_Id(id, Pageable.unpaged()).getContent());
        formulaRepository.findById(id).ifPresent(formulaRepository::delete);
    }

    private void deletePricesOf(UUID rawMaterialId) {
        List.of(siteId, otherSiteId).forEach(priceSiteId -> rawmaterialSiteRepository
                .findByRawmaterialIdAndSiteId(rawMaterialId, priceSiteId).ifPresent(rawmaterialSiteRepository::delete));
    }

    private void seedEventType(String code, String label) {
        auditEventTypeRepository.findByCode(code).orElseGet(() -> auditEventTypeRepository
                .save(FormulaAuditEventType.builder().code(code).label(label).active(true).build()));
    }

    private ProjectStatus projectStatus() {
        return projectStatusRepository.findAll().stream().findFirst().orElseGet(() -> projectStatusRepository
                .save(ProjectStatus.builder().name(unique("In progress")).color("#DBEAFE").active(true).build()));
    }

    private RinseStatus rinseStatus() {
        return rinseStatusRepository.findAll().stream().findFirst().orElseGet(
                () -> rinseStatusRepository.save(RinseStatus.builder().name(unique("Rinse off")).active(true).build()));
    }

    private FormulaStatus formulaStatus() {
        return formulaStatusRepository.findAll().stream()
                .filter(status -> !Boolean.TRUE.equals(status.getLocksComposition())).findFirst()
                .orElseGet(() -> formulaStatusRepository
                        .save(FormulaStatus.builder().code(unique("DEVELOPMENT")).label("Development").color("#DBEAFE")
                                .locksComposition(false).displayOrder(10).standard(true).active(true).build()));
    }

    /** A Validated-like status: one whose {@code locksComposition} flag is ON, which AC1 must still offer. */
    private FormulaStatus lockingFormulaStatus() {
        return formulaStatusRepository.findAll().stream()
                .filter(status -> Boolean.TRUE.equals(status.getLocksComposition())).findFirst()
                .orElseGet(() -> formulaStatusRepository
                        .save(FormulaStatus.builder().code(unique("VALIDATED")).label("Validated").color("#DCFCE7")
                                .locksComposition(true).displayOrder(40).standard(true).active(true).build()));
    }

    /**
     * Suffixes a value so repeated runs and the rows other classes leave behind cannot collide on a unique column. The
     * suffix is eight hex characters because {@code project.code} and {@code variant.code} are {@code VARCHAR(20)}.
     */
    private static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
