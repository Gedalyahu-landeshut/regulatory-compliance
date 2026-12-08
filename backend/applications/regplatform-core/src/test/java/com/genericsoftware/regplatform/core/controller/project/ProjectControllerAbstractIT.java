package com.genericsoftware.regplatform.core.controller.project;

import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.ProjectStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.RinseStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Currency;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.UnitType;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Country;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUse;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUseCategory;
import com.genericsoftware.regplatform.core.domain.teammember.TeamMember;
import com.genericsoftware.regplatform.core.domain.variant.Variant;
import com.genericsoftware.regplatform.core.dto.project.UpdateProjectRequest;
import com.genericsoftware.regplatform.core.repository.document.DocumentCoreRepository;
import com.genericsoftware.regplatform.core.repository.formula.FormulaRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceApplicationAndUseRepository;
import com.genericsoftware.regplatform.core.repository.project.ProjectDocumentRepository;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulaStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.ProjectStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.RinseStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.CurrencyRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.CountryRepository;
import com.genericsoftware.regplatform.core.repository.teammember.TeamMemberRepository;
import com.genericsoftware.regplatform.core.repository.variant.VariantRepository;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Abstract base class for {@code ProjectController} integration tests (MP-729): the Brief, Pricing, Samples and
 * Regulatory fields written by {@code PUT /v1/projects/{id}} and read back by {@code GET}, and the project delete with
 * its attachments - over HTTP, with a real Keycloak token and a real PostgreSQL database.
 *
 * <p>
 * <b>Update contract.</b> A group ({@code brief}, {@code pricing}, {@code samples}) left out leaves its columns
 * unchanged; a group sent is written whole, so its {@code null} components clear their columns; a list sent replaces
 * the set, {@code []} clearing it. Every 400, 404 and 409 refusal arrives as an RFC 7807 ProblemDetail whose title,
 * detail and status are asserted exactly, in English and in French; the 401 cases assert the status only.
 *
 * <p>
 * <b>Stored files are real files here.</b> The attachments are stored with the {@code local_fs} strategy in a temporary
 * directory (see {@link #localFileStorage(DynamicPropertyRegistry)}), not in the default {@code blob} column. Under
 * {@code blob} the bytes live in the {@code document_core} row and come back with any rollback, so a delete that
 * removed a file before the database refused the project's DELETE would go unnoticed; on a file system the file stays
 * gone, and the download that follows a refused delete fails.
 *
 * <p>
 * <b>Schema.</b> The test profile builds the schema with Hibernate ({@code ddl-auto=create}), not Flyway, so it has no
 * {@code ON DELETE CASCADE}: the {@code variant -> project} foreign key refuses a project DELETE while the project has
 * a variant, where production cascades to the variant. The tests below rely on that difference only where they say so.
 *
 * <p>
 * NOT {@code @Transactional}: MockMvc requests commit in their own transactions, so fixtures are removed in
 * {@link #tearDown()}, children before parents.
 *
 * @since 1.0
 */
@DisplayName("ProjectController Integration Tests")
abstract class ProjectControllerAbstractIT {

    private static final String PROJECT_PATH = "/v1/projects/{id}";
    private static final String DOCUMENTS_PATH = PROJECT_PATH + "/documents";
    private static final String DOWNLOAD_PATH = DOCUMENTS_PATH + "/{documentId}/download";
    private static final UUID UNKNOWN_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");
    private static final String SYSADMIN = "sysadmin";
    private static final String COUNT_TYPE_CODE = "COUNT";
    private static final String WEIGHT_TYPE_CODE = "WEIGHT";
    private static final String VALIDATION_FAILED_EN = "Validation Failed";
    private static final String VOLUME_TYPE_CODE = "VOLUME";
    private static final String UNKNOWN_COUNTRY_CODE = "QZ-UNKNOWN";
    private static final String PROJECT_NOT_FOUND_EN = "en|Resource Not Found|Project with ID '%s' not found";
    private static final String PROJECT_NOT_FOUND_FR = "fr|Ressource non trouvée|Projet avec l'ID '%s' non trouvé";
    private static final int CURRENCY_CODE_LENGTH = 3;

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected KeycloakAuthHelper authHelper;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected ProjectRepository projectRepository;

    @Autowired
    protected ProjectDocumentRepository projectDocumentRepository;

    @Autowired
    protected DocumentCoreRepository documentCoreRepository;

    @Autowired
    protected ProjectStatusRepository projectStatusRepository;

    @Autowired
    protected RinseStatusRepository rinseStatusRepository;

    @Autowired
    protected UnitTypeRepository unitTypeRepository;

    @Autowired
    protected UnitRepository unitRepository;

    @Autowired
    protected CurrencyRepository currencyRepository;

    @Autowired
    protected CountryRepository countryRepository;

    @Autowired
    protected SubstanceApplicationAndUseRepository applicationUseRepository;

    @Autowired
    protected VariantRepository variantRepository;

    @Autowired
    protected FormulaRepository formulaRepository;

    @Autowired
    protected FormulaStatusRepository formulaStatusRepository;

    @Autowired
    protected SiteReferenceDataRepository siteRepository;

    @Autowired
    protected TeamMemberRepository teamMemberRepository;

    protected HttpHeaders authHeaders;

    /**
     * The bearer token without {@code KeycloakAuthHelper}'s JSON content type, which would break a multipart upload.
     */
    protected HttpHeaders multipartHeaders;

    private final Random random = new Random();
    private final List<UUID> createdProjectIds = new ArrayList<>();
    private final List<UUID> createdUnitTypeIds = new ArrayList<>();
    private final List<UUID> createdUnitIds = new ArrayList<>();
    private final List<String> createdCurrencyCodes = new ArrayList<>();
    private final List<UUID> createdVariantIds = new ArrayList<>();
    private final List<UUID> createdFormulaIds = new ArrayList<>();
    private final List<UUID> createdSiteIds = new ArrayList<>();
    private final List<UUID> createdTeamMemberIds = new ArrayList<>();
    private final List<UUID> createdFormulaStatusIds = new ArrayList<>();
    private ProjectStatus projectStatus;
    private RinseStatus rinseStatus;

    protected UUID projectId;
    protected Currency euro;
    protected Currency inactiveCurrency;
    protected Unit pieces;
    protected Unit kilograms;
    protected Unit litres;
    protected Country france;
    protected SubstanceApplicationAndUse faceCream;

    /**
     * Stores attachments as files in a fresh temporary directory, so that deleting a stored file is not undone by a
     * rollback (see the class javadoc).
     *
     * @param registry the property registry
     * @throws IOException if the temporary directory cannot be created
     */
    @DynamicPropertySource
    static void localFileStorage(DynamicPropertyRegistry registry) throws IOException {
        Path root = Files.createTempDirectory("regplatform-project-it");
        registry.add("app.storage.strategy", () -> "local_fs");
        registry.add("app.storage.local-fs-path", root::toString);
    }

    @BeforeEach
    void setUp() {
        authHeaders = authHelper.sysadminHeaders();
        multipartHeaders = new HttpHeaders();
        multipartHeaders.set(HttpHeaders.AUTHORIZATION, authHeaders.getFirst(HttpHeaders.AUTHORIZATION));
        projectStatus = projectStatusRepository
                .save(ProjectStatus.builder().name(unique("In progress")).color("#DBEAFE").active(true).build());
        rinseStatus = rinseStatusRepository.save(RinseStatus.builder().name(unique("Leave-on")).active(true).build());
        projectId = saveProject();

        euro = saveCurrency("Euro " + unique(""), true);
        inactiveCurrency = saveCurrency("Old franc " + unique(""), false);
        pieces = saveUnit("Pieces", unitType(COUNT_TYPE_CODE, "Count"));
        kilograms = saveUnit("Kilogram", unitType(WEIGHT_TYPE_CODE, "Weight"));
        litres = saveUnit("Litre", unitType(VOLUME_TYPE_CODE, "Volume"));
        france = countryRepository
                .save(Country.builder().code(unique("FR")).name(unique("France")).active(true).build());
        faceCream = applicationUseRepository.save(SubstanceApplicationAndUse.builder().name(unique("Face cream"))
                .category(SubstanceApplicationAndUseCategory.PRODUCT_FORM).active(true).build());
    }

    @AfterEach
    void tearDown() {
        formulaRepository.deleteAllById(createdFormulaIds);
        variantRepository.deleteAllById(createdVariantIds);
        formulaStatusRepository.deleteAllById(createdFormulaStatusIds);
        siteRepository.deleteAllById(createdSiteIds);
        teamMemberRepository.deleteAllById(createdTeamMemberIds);
        for (UUID id : createdProjectIds) {
            List<UUID> fileIds = projectDocumentRepository.findDocumentCoreIdsByProjectId(id);
            projectDocumentRepository.findAll().stream()
                    .filter(attachment -> fileIds.contains(attachment.getDocumentCore().getId()))
                    .forEach(projectDocumentRepository::delete);
            documentCoreRepository.deleteAllById(fileIds);
        }
        projectRepository.deleteAllById(createdProjectIds);
        unitRepository.deleteAllById(createdUnitIds);
        unitTypeRepository.deleteAllById(createdUnitTypeIds);
        currencyRepository.deleteAllById(createdCurrencyCodes);
        countryRepository.deleteById(france.getCode());
        applicationUseRepository.deleteById(faceCream.getId());
        projectStatusRepository.deleteById(projectStatus.getId());
        rinseStatusRepository.deleteById(rinseStatus.getId());
    }

    // ── 401: authenticated routes ────────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("PUT returns 401 when not authenticated, and changes nothing")
    void update_returns401_when_notAuthenticated() throws Exception {
        mockMvc.perform(put(PROJECT_PATH, projectId).contentType("application/json")
                .content("{\"brief\": {\"claims\": \"Hydrates\"}}").with(csrf())).andExpect(status().isUnauthorized());

        assertThat(projectRepository.findById(projectId)).get().extracting(Project::getClaims).isNull();
    }

    @Test
    @DisplayName("GET returns 401 when not authenticated")
    void findById_returns401_when_notAuthenticated() throws Exception {
        mockMvc.perform(get(PROJECT_PATH, projectId)).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("DELETE returns 401 when not authenticated, and deletes nothing")
    void delete_returns401_when_notAuthenticated() throws Exception {
        mockMvc.perform(delete(PROJECT_PATH, projectId).with(csrf())).andExpect(status().isUnauthorized());

        assertThat(projectRepository.existsById(projectId)).isTrue();
    }

    // ── update: every group written, then read back ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("PUT writes every group and both lists; GET reads them all back, with the audit fields")
    void update_writesEveryGroup_when_allGroupsSent() throws Exception {
        putJson(fullUpdate()).andExpect(status().isOk()).andExpect(jsonPath("$.modifiedBy").value(SYSADMIN))
                .andExpect(jsonPath("$.modifiedDate").exists());

        expectFullUpdate(mockMvc.perform(get(PROJECT_PATH, projectId).headers(authHeaders)).andExpect(status().isOk()));
    }

    @Test
    @DisplayName("PUT leaves every group and list unchanged when they are omitted")
    void update_leavesGroupsUnchanged_when_groupsOmitted() throws Exception {
        putJson(fullUpdate()).andExpect(status().isOk());

        putJson("{\"comment\": \"Second pass\"}").andExpect(status().isOk());

        ResultActions read =
                mockMvc.perform(get(PROJECT_PATH, projectId).headers(authHeaders)).andExpect(status().isOk());
        expectFullUpdate(read);
        read.andExpect(jsonPath("$.comment").value("Second pass"));
    }

    @Test
    @DisplayName("PUT clears every column of a group sent with null components")
    void update_clearsGroups_when_groupsSentWithNulls() throws Exception {
        putJson(fullUpdate()).andExpect(status().isOk());

        putJson("""
                {"brief": {"targetConsumer": null, "claims": null, "formulationConstraints": null,
                           "packagingConstraints": null},
                 "pricing": {"currencyCode": null, "costPriceTarget": null, "distributorPriceTarget": null,
                             "retailPriceTarget": null},
                 "samples": {"sampleQuantity": null, "sampleQuantityUnitId": null, "bulkWeight": null,
                             "bulkWeightUnitId": null}}
                """).andExpect(status().isOk());

        mockMvc.perform(get(PROJECT_PATH, projectId).headers(authHeaders)).andExpect(status().isOk())
                .andExpect(jsonPath("$.targetConsumer").isEmpty()).andExpect(jsonPath("$.claims").isEmpty())
                .andExpect(jsonPath("$.formulationConstraints").isEmpty())
                .andExpect(jsonPath("$.packagingConstraints").isEmpty()).andExpect(jsonPath("$.currencyCode").isEmpty())
                .andExpect(jsonPath("$.costPriceTarget").isEmpty())
                .andExpect(jsonPath("$.distributorPriceTarget").isEmpty())
                .andExpect(jsonPath("$.retailPriceTarget").isEmpty()).andExpect(jsonPath("$.sampleQuantity").isEmpty())
                .andExpect(jsonPath("$.sampleQuantityUnitId").isEmpty()).andExpect(jsonPath("$.bulkWeight").isEmpty())
                .andExpect(jsonPath("$.bulkWeightUnitId").isEmpty())
                // the lists were not sent, so they are untouched
                .andExpect(jsonPath("$.applicationUses[0].id").value(faceCream.getId().toString()))
                .andExpect(jsonPath("$.targetMarkets[0].code").value(france.getCode()));
    }

    @Test
    @DisplayName("PUT clears both sets when empty lists are sent")
    void update_clearsSets_when_emptyListsSent() throws Exception {
        putJson(fullUpdate()).andExpect(status().isOk());

        putJson("{\"applicationUseIds\": [], \"targetMarketCodes\": []}").andExpect(status().isOk());

        mockMvc.perform(get(PROJECT_PATH, projectId).headers(authHeaders)).andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationUses").isEmpty()).andExpect(jsonPath("$.targetMarkets").isEmpty())
                .andExpect(jsonPath("$.claims").value("Hydrates for 24 hours"));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', value = {PROJECT_NOT_FOUND_EN, PROJECT_NOT_FOUND_FR})
    @DisplayName("PUT returns 404 with the localized detail for an unknown project")
    void update_returns404_when_projectUnknown(String language, String title, String detail) throws Exception {
        mockMvc.perform(put(PROJECT_PATH, UNKNOWN_ID).headers(authHeaders).header(HttpHeaders.ACCEPT_LANGUAGE, language)
                .content("{\"comment\": \"x\"}").with(csrf())).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.detail").value(detail.formatted(UNKNOWN_ID)))
                .andExpect(jsonPath("$.status").value(404));
    }

    // ── update: refusals, in English and French ──────────────────────────────────────────────────────────────────

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '"',
            value = {"en|Validation Failed|Choose a currency to enter a price target.",
                    "fr|Échec de la validation|Choisissez une devise pour saisir un prix cible."})
    @DisplayName("PUT returns 400 when a price target is sent without a currency")
    void update_returns400_when_priceTargetWithoutCurrency(String language, String title, String detail)
            throws Exception {
        expectRefusal(language, "{\"pricing\": {\"costPriceTarget\": 4.25}}", title, detail);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', value = {
            "en|Validation Failed|Enter the sample quantity and its unit together, or leave both empty.",
            "fr|Échec de la validation|Saisissez la quantité d'échantillons et son unité ensemble, ou laissez les deux vides."})
    @DisplayName("PUT returns 400 when an amount is sent without its unit")
    void update_returns400_when_amountWithoutUnit(String language, String title, String detail) throws Exception {
        expectRefusal(language, "{\"samples\": {\"sampleQuantity\": 12}}", title, detail);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', value = {
            "en|Validation Failed|Unit '%s' cannot be used for a sample quantity: choose a count unit.",
            "fr|Échec de la validation|L'unité '%s' ne peut pas être utilisée pour une quantité d'échantillons : choisissez une unité de comptage."})
    @DisplayName("PUT returns 400 when the sample quantity's unit is a weight unit, not a count unit")
    void update_returns400_when_unitOfWrongType(String language, String title, String detail) throws Exception {
        String body = "{\"samples\": {\"sampleQuantity\": 12, \"sampleQuantityUnitId\": \"%s\"}}"
                .formatted(kilograms.getId());

        expectRefusal(language, body, title, detail.formatted(kilograms.getName()));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', value = {
            "en|Validation Failed|Enter the bulk weight and its unit together, or leave both empty.",
            "fr|Échec de la validation|Saisissez le poids de vrac et son unité ensemble, ou laissez les deux vides."})
    @DisplayName("PUT returns 400 when a bulk weight unit is sent without its amount")
    void update_returns400_when_bulkWeightUnitWithoutAmount(String language, String title, String detail)
            throws Exception {
        String body = "{\"samples\": {\"bulkWeightUnitId\": \"%s\"}}".formatted(kilograms.getId());

        expectRefusal(language, body, title, detail);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', value = {
            "en|Validation Failed|Unit '%s' cannot be used for a bulk weight: choose a weight unit.",
            "fr|Échec de la validation|L'unité '%s' ne peut pas être utilisée pour un poids de vrac : choisissez une unité de poids."})
    @DisplayName("PUT returns 400 when the bulk weight's unit is a volume unit, not a weight unit")
    void update_returns400_when_bulkWeightUnitIsVolume(String language, String title, String detail) throws Exception {
        String body = "{\"samples\": {\"bulkWeight\": 2.5, \"bulkWeightUnitId\": \"%s\"}}".formatted(litres.getId());

        expectRefusal(language, body, title, detail.formatted(litres.getName()));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '"',
            value = {"en|Resource Not Found|Countries not found with codes: %s",
                    "fr|Ressource non trouvée|Pays non trouvés avec les codes : %s"})
    @DisplayName("PUT returns 404 naming the code when a target market's country code is unknown")
    void update_returns404_when_targetMarketCodeUnknown(String language, String title, String detail) throws Exception {
        String body = "{\"targetMarketCodes\": [\"%s\"]}".formatted(UNKNOWN_COUNTRY_CODE);

        mockMvc.perform(put(PROJECT_PATH, projectId).headers(authHeaders).header(HttpHeaders.ACCEPT_LANGUAGE, language)
                .content(body).with(csrf())).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.detail").value(detail.formatted(UNKNOWN_COUNTRY_CODE)))
                .andExpect(jsonPath("$.status").value(404));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '"',
            value = {"en|Validation Failed|Reference data '%s' is inactive and cannot be used.",
                    "fr|Échec de la validation|La donnée de référence '%s' est inactive et ne peut pas être utilisée."})
    @DisplayName("PUT returns 400 when a newly chosen currency is inactive")
    void update_returns400_when_referenceInactive(String language, String title, String detail) throws Exception {
        String body = "{\"pricing\": {\"currencyCode\": \"%s\"}}".formatted(inactiveCurrency.getCode());

        expectRefusal(language, body, title, detail.formatted(inactiveCurrency.getName()));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', value = {
            "en|Validation Failed|Validation failed for one or more fields|A brief text must not exceed 10000 characters",
            "fr|Échec de la validation|La validation a échoué pour un ou plusieurs champs|Un texte du brief ne doit pas dépasser 10000 caractères"})
    @DisplayName("PUT returns 400 with the field error when a brief text is too long")
    void update_returns400_when_briefTextTooLong(String language, String title, String detail, String fieldDetail)
            throws Exception {
        String body = "{\"brief\": {\"claims\": \"%s\"}}"
                .formatted("a".repeat(UpdateProjectRequest.BRIEF_TEXT_MAX_LENGTH + 1));

        expectRefusal(language, body, title, detail).andExpect(jsonPath("$.errors.length()").value(1))
                .andExpect(jsonPath("$.errors[0].detail").value(fieldDetail));
    }

    // ── delete ───────────────────────────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("DELETE returns 204 and removes the project's attachments and files, never another project's")
    void delete_returns204AndRemovesOnlyItsAttachments_when_authenticated() throws Exception {
        UUID otherProjectId = saveProject();
        upload(projectId, "brief.pdf", "Project A brief");
        String othersDocumentId = upload(otherProjectId, "label.pdf", "Project B label");
        UUID fileId = projectDocumentRepository.findDocumentCoreIdsByProjectId(projectId).get(0);

        mockMvc.perform(delete(PROJECT_PATH, projectId).headers(authHeaders).with(csrf()))
                .andExpect(status().isNoContent());

        assertThat(projectRepository.existsById(projectId)).isFalse();
        assertThat(projectDocumentRepository.findDocumentCoreIdsByProjectId(projectId)).isEmpty();
        assertThat(documentCoreRepository.findById(fileId)).isEmpty();
        mockMvc.perform(get(DOCUMENTS_PATH, otherProjectId).headers(authHeaders)).andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].fileName").value("label.pdf"));
        assertThat(download(otherProjectId, othersDocumentId)).isEqualTo("Project B label");
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', value = {
            "en|Duplicate Resource|This project's variants have 1 formula(s), so the project cannot be deleted. Delete those formulas first.",
            "fr|Ressource en doublon|Les variantes de ce projet possèdent 1 formule(s) : le projet ne peut pas être supprimé. Supprimez d'abord ces formules."})
    @DisplayName("DELETE returns 409 and keeps the project and its attachment when a variant still has a formula")
    void delete_returns409AndKeepsAttachment_when_variantHasFormula(String language, String title, String detail)
            throws Exception {
        String documentId = upload(projectId, "brief.pdf", "Kept brief");
        saveFormula(saveVariant(projectId));

        mockMvc.perform(delete(PROJECT_PATH, projectId).headers(authHeaders)
                .header(HttpHeaders.ACCEPT_LANGUAGE, language).with(csrf())).andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value(title)).andExpect(jsonPath("$.detail").value(detail))
                .andExpect(jsonPath("$.status").value(409));

        assertThat(projectRepository.existsById(projectId)).isTrue();
        assertThat(download(projectId, documentId)).isEqualTo("Kept brief");
    }

    /**
     * The regression guard for deleting stored files before the project's DELETE is accepted.
     *
     * <p>
     * The formula pre-check refuses the case above before anything is deleted, so it cannot catch a file deleted too
     * early. This test reaches the database refusal itself: the variant here has NO formula, so the pre-check passes,
     * and the Hibernate-built test schema - which has no {@code ON DELETE CASCADE} - then refuses the project DELETE
     * because of the variant row. In production that variant would cascade; the refusal stands in for the one
     * production does give on this path, {@code fk_formula_variant}'s RESTRICT when a formula is created between the
     * pre-check and the delete. Were the file deleted before the flush, the transaction would roll back the rows but
     * not the file, and the download below would fail.
     */
    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', value = {
            "en|Duplicate Resource|This project's variants still have formulas, so the project cannot be deleted. Delete those formulas first.",
            "fr|Ressource en doublon|Les variantes de ce projet possèdent encore des formules : le projet ne peut pas être supprimé. Supprimez d'abord ces formules."})
    @DisplayName("DELETE returns 409 and the attachment still downloads when the database refuses the project delete")
    void delete_returns409AndKeepsFile_when_databaseRefusesProjectDelete(String language, String title, String detail)
            throws Exception {
        String documentId = upload(projectId, "brief.pdf", "Bytes that must survive");
        saveVariant(projectId);

        mockMvc.perform(delete(PROJECT_PATH, projectId).headers(authHeaders)
                .header(HttpHeaders.ACCEPT_LANGUAGE, language).with(csrf())).andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value(title)).andExpect(jsonPath("$.detail").value(detail))
                .andExpect(jsonPath("$.status").value(409));

        assertThat(projectRepository.existsById(projectId)).isTrue();
        assertThat(projectDocumentRepository.findDocumentCoreIdsByProjectId(projectId)).hasSize(1);
        assertThat(download(projectId, documentId)).isEqualTo("Bytes that must survive");
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', value = {PROJECT_NOT_FOUND_EN, PROJECT_NOT_FOUND_FR})
    @DisplayName("DELETE returns 404 with the localized detail for an unknown project")
    void delete_returns404_when_projectUnknown(String language, String title, String detail) throws Exception {
        mockMvc.perform(delete(PROJECT_PATH, UNKNOWN_ID).headers(authHeaders)
                .header(HttpHeaders.ACCEPT_LANGUAGE, language).with(csrf())).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.detail").value(detail.formatted(UNKNOWN_ID)))
                .andExpect(jsonPath("$.status").value(404));
    }

    // ── helpers ──────────────────────────────────────────────────────────────────────────────────────────────────

    private String fullUpdate() {
        return """
                {"brief": {"targetConsumer": "Women 25-40", "claims": "Hydrates for 24 hours",
                           "formulationConstraints": "No silicones", "packagingConstraints": "Airless pump"},
                 "pricing": {"currencyCode": "%s", "costPriceTarget": 4.25, "distributorPriceTarget": 9.5,
                             "retailPriceTarget": 19.9},
                 "samples": {"sampleQuantity": 12, "sampleQuantityUnitId": "%s", "bulkWeight": 2.5,
                             "bulkWeightUnitId": "%s"},
                 "applicationUseIds": ["%s"],
                 "targetMarketCodes": ["%s"]}
                """.formatted(euro.getCode(), pieces.getId(), kilograms.getId(), faceCream.getId(), france.getCode());
    }

    private void expectFullUpdate(ResultActions read) throws Exception {
        read.andExpect(jsonPath("$.targetConsumer").value("Women 25-40"))
                .andExpect(jsonPath("$.claims").value("Hydrates for 24 hours"))
                .andExpect(jsonPath("$.formulationConstraints").value("No silicones"))
                .andExpect(jsonPath("$.packagingConstraints").value("Airless pump"))
                .andExpect(jsonPath("$.currencyCode").value(euro.getCode()))
                .andExpect(jsonPath("$.currencyName").value(euro.getName()))
                .andExpect(jsonPath("$.costPriceTarget").value(4.25))
                .andExpect(jsonPath("$.distributorPriceTarget").value(9.5))
                .andExpect(jsonPath("$.retailPriceTarget").value(19.9))
                .andExpect(jsonPath("$.sampleQuantity").value(12.0))
                .andExpect(jsonPath("$.sampleQuantityUnitId").value(pieces.getId().toString()))
                .andExpect(jsonPath("$.sampleQuantityUnitName").value(pieces.getName()))
                .andExpect(jsonPath("$.bulkWeight").value(2.5))
                .andExpect(jsonPath("$.bulkWeightUnitId").value(kilograms.getId().toString()))
                .andExpect(jsonPath("$.bulkWeightUnitName").value(kilograms.getName()))
                .andExpect(jsonPath("$.applicationUses.length()").value(1))
                .andExpect(jsonPath("$.applicationUses[0].id").value(faceCream.getId().toString()))
                .andExpect(jsonPath("$.applicationUses[0].name").value(faceCream.getName()))
                .andExpect(jsonPath("$.targetMarkets.length()").value(1))
                .andExpect(jsonPath("$.targetMarkets[0].code").value(france.getCode()))
                .andExpect(jsonPath("$.targetMarkets[0].name").value(france.getName()));
    }

    private ResultActions putJson(String body) throws Exception {
        return mockMvc.perform(put(PROJECT_PATH, projectId).headers(authHeaders).content(body).with(csrf()));
    }

    private ResultActions expectRefusal(String language, String body, String title, String detail) throws Exception {
        return mockMvc
                .perform(put(PROJECT_PATH, projectId).headers(authHeaders).header(HttpHeaders.ACCEPT_LANGUAGE, language)
                        .content(body).with(csrf()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.detail").value(detail)).andExpect(jsonPath("$.status").value(400));
    }

    /** Uploads a file to the given project and returns the new attachment's id. */
    private String upload(UUID targetProjectId, String fileName, String content) throws Exception {
        MockMultipartFile file =
                new MockMultipartFile("file", fileName, "application/pdf", content.getBytes(StandardCharsets.UTF_8));
        MvcResult result = mockMvc
                .perform(multipart(DOCUMENTS_PATH, targetProjectId).file(file).headers(multipartHeaders).with(csrf()))
                .andExpect(status().isCreated()).andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }

    /** Downloads an attachment, failing unless the stored file is still there, and returns its content. */
    private String download(UUID targetProjectId, String documentId) throws Exception {
        MvcResult result = mockMvc.perform(get(DOWNLOAD_PATH, targetProjectId, documentId).headers(authHeaders))
                .andExpect(status().isOk()).andReturn();
        return new String(result.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
    }

    private UUID saveProject() {
        Project project = projectRepository.save(Project.builder().name(unique("Hydrating serum"))
                .code(unique("P").substring(0, 10)).projectStatus(projectStatus).rinseStatus(rinseStatus).build());
        createdProjectIds.add(project.getId());
        return project.getId();
    }

    private Variant saveVariant(UUID ownerProjectId) {
        Variant variant = variantRepository
                .save(Variant.builder().project(projectRepository.findById(ownerProjectId).orElseThrow()).name("Rose")
                        .code(unique("V")).build());
        createdVariantIds.add(variant.getId());
        return variant;
    }

    private void saveFormula(Variant variant) {
        Site site = siteRepository.save(Site.builder().code(unique("SITE")).name("Lyon Plant").active(true).build());
        createdSiteIds.add(site.getId());
        TeamMember formulator = teamMemberRepository.save(TeamMember.builder().username(unique("mdupont"))
                .displayName("M. Dupont").initials("MD").active(true).build());
        createdTeamMemberIds.add(formulator.getId());
        FormulaStatus development =
                formulaStatusRepository.save(FormulaStatus.builder().code(unique("DEVELOPMENT")).label("Development")
                        .color("#DBEAFE").locksComposition(false).displayOrder(10).standard(true).active(true).build());
        createdFormulaStatusIds.add(development.getId());
        Formula formula = formulaRepository.save(Formula.builder().variant(variant).code(unique("F")).name("Day cream")
                .site(site).formulator(formulator).status(development).isPremix(false).build());
        createdFormulaIds.add(formula.getId());
    }

    /** The unit type with this code - reused when another class already created it, created (and removed) otherwise. */
    private UnitType unitType(String code, String name) {
        return unitTypeRepository.findByCode(code).orElseGet(() -> {
            UnitType created = unitTypeRepository.save(UnitType.builder().code(code).name(name).active(true).build());
            createdUnitTypeIds.add(created.getId());
            return created;
        });
    }

    private Unit saveUnit(String name, UnitType type) {
        Unit unit = unitRepository
                .save(Unit.builder().code(unique(name.substring(0, 2))).name(unique(name)).unitType(type).build());
        createdUnitIds.add(unit.getId());
        return unit;
    }

    /** Saves a currency under a free three-letter code (the column is {@code VARCHAR(3)}, so no long suffix). */
    private Currency saveCurrency(String name, boolean active) {
        String code;
        do {
            code = randomLetters(CURRENCY_CODE_LENGTH);
        } while (currencyRepository.existsById(code));
        Currency currency = currencyRepository.save(Currency.builder().code(code).name(name).active(active).build());
        createdCurrencyCodes.add(code);
        return currency;
    }

    private String randomLetters(int length) {
        StringBuilder letters = new StringBuilder(length);
        for (int index = 0; index < length; index++) {
            letters.append((char) ('A' + random.nextInt('Z' - 'A' + 1)));
        }
        return letters.toString();
    }

    private static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
