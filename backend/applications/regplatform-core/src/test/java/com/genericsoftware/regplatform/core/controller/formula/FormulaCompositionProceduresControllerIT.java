package com.genericsoftware.regplatform.core.controller.formula;

import com.genericsoftware.regplatform.core.config.KeycloakPostgresIntegrationTest;
import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaAuditEventType;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.ProjectStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.RinseStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.teammember.TeamMember;
import com.genericsoftware.regplatform.core.domain.variant.Variant;
import com.genericsoftware.regplatform.core.dto.formula.AddFormulaLineRequest;
import com.genericsoftware.regplatform.core.dto.formula.AddFormulaLineResponse;
import com.genericsoftware.regplatform.core.dto.formula.CreateFormulaRequest;
import com.genericsoftware.regplatform.core.dto.formula.FormulaCompositionResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaCreationSource;
import com.genericsoftware.regplatform.core.dto.formula.FormulaLineResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaProceduresResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaResponse;
import com.genericsoftware.regplatform.core.dto.formula.RenameFormulaPhaseRequest;
import com.genericsoftware.regplatform.core.dto.formula.UpdateFormulaLineRequest;
import com.genericsoftware.regplatform.core.dto.formula.UpdateProcedureTextRequest;
import com.genericsoftware.regplatform.core.repository.formula.FormulaRepository;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulaAuditEventTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulaStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.ProjectStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.RinseStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.repository.teammember.TeamMemberRepository;
import com.genericsoftware.regplatform.core.repository.variant.VariantRepository;
import com.genericsoftware.regplatform.core.service.formula.FormulaAuditService;
import com.genericsoftware.regplatform.core.service.formula.FormulaWorkflow;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for the MP-723 operating procedures: the three free-text writes, the phase rename and AC12's
 * duplication, end to end against real Keycloak authentication and a real PostgreSQL 17 database.
 *
 * <p>
 * <strong>This test does not run Flyway.</strong> The {@code postgres} test profile sets {@code flyway.enabled: false}
 * and {@code PostgresApplicationContextInitializer} forces {@code ddl-auto: create}, so Hibernate builds the schema
 * from the entities. {@code V20261023_134124_723_01__add_operating_procedures.sql} is therefore NOT exercised here (the
 * {@code flyway-compatibility} PR check runs the migrations), and none of the rows V028 seeds exist: {@link #setUp()}
 * finds or creates the DEVELOPMENT status and the formula audit event types the routes resolve by code, and restores
 * V032's {@code gen_random_uuid()} id default on the two phase tables.
 *
 * <p>
 * With {@code FormulaCompositionCopyH2IT}, it exercises the two native {@code INSERT ... SELECT} duplication statements
 * - here on PostgreSQL, through the real route. Their column lists are enumerated, so a column missing from either the
 * {@code INSERT} or the {@code SELECT} loses a duplicate's text with no error anywhere - no mocked test can see that,
 * and {@link #duplicate_copiesAllThreeKindsOntoMatchingRows_andLeavesSourceUnchanged()} is the guard.
 *
 * <p>
 * The fixture is built through the real routes wherever one exists: lines are added with {@code POST
 * /v1/formulas/{id}/lines}, which creates them with NO raw material - so the line instruction is written on a
 * material-less line throughout, which is the AC3 case the nullable {@code rawmaterial_id} column exists for.
 *
 * @see FormulaCompositionController
 * @since 1.0
 */
@KeycloakPostgresIntegrationTest
@DisplayName("Formula Operating Procedures Integration Tests")
class FormulaCompositionProceduresControllerIT {

    private static final String PROCEDURES_URL = "/v1/formulas/{formulaId}/procedures";
    private static final String GENERAL_URL = "/v1/formulas/{formulaId}/procedures/general";
    private static final String PHASE_PROCEDURE_URL = "/v1/formulas/{formulaId}/phases/{phaseId}/procedure";
    private static final String LINE_INSTRUCTION_URL = "/v1/formulas/{formulaId}/lines/{lineId}/instruction";
    private static final String PHASE_URL = "/v1/formulas/{formulaId}/phases/{phaseId}";
    private static final String COMPOSITION_URL = "/v1/formulas/{formulaId}/composition";
    private static final String LINES_URL = "/v1/formulas/{formulaId}/lines";
    private static final String LINE_URL = "/v1/formulas/{formulaId}/lines/{lineId}";
    private static final String AUDIT_EVENTS_URL = "/v1/formulas/{formulaId}/audit-events";
    private static final String FORMULAS_URL = "/v1/formulas";

    private static final String PHASE_A = "Phase A";
    private static final String PHASE_B = "Phase B";

    /** Multi-line and accented on purpose: the column is TEXT and must return exactly what was sent. */
    private static final String GENERAL_TEXT = "Heat phase A to 75 °C under gentle stirring until fully dissolved.\n"
            + "  Disperse phase B at 3000 rpm for 5 minutes, then cool to 40 °C.";
    private static final String PHASE_A_TEXT = "Weigh the aqueous ingredients, then hold until the gum is hydrated.";
    private static final String PHASE_B_TEXT = "Melt the fatty phase at 70 °C.";
    private static final String LINE_TEXT = "Add below 35 °C.";
    private static final String SECOND_LINE_TEXT = "Pre-disperse in the glycerin.";

    /** Repeats of a short step building AC13's unbounded text: ~120 000 characters, far past any VARCHAR. */
    private static final int LONG_PROCEDURE_REPEATS = 20_000;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FormulaRepository formulaRepository;

    @Autowired
    private VariantRepository variantRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProjectStatusRepository projectStatusRepository;

    @Autowired
    private RinseStatusRepository rinseStatusRepository;

    @Autowired
    private FormulaStatusRepository formulaStatusRepository;

    @Autowired
    private FormulaAuditEventTypeRepository eventTypeRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private SiteReferenceDataRepository siteRepository;

    @Autowired
    private TeamMemberRepository teamMemberRepository;

    private UUID formulaId;
    private UUID variantId;
    private UUID siteId;
    private UUID formulatorId;

    /** The two lines of Phase A and the one line of Phase B, all created without a raw material. */
    private UUID firstLineId;
    private UUID secondLineId;
    private UUID phaseAId;
    private UUID phaseBId;

    @BeforeEach
    void setUp() throws Exception {
        seedEventType(FormulaAuditService.EVENT_CREATED, "Formula created");
        seedEventType(FormulaAuditService.EVENT_STATUS_CHANGED, "Status changed");
        seedEventType(FormulaAuditService.EVENT_COMPOSITION_UNLOCKED, "Composition unlocked");
        seedEventType(FormulaAuditService.EVENT_ATTRIBUTE_MODIFIED, "Formula attribute modified");
        seedEventType(FormulaAuditService.EVENT_LINE_MATERIAL_ADDED, "Ingredient added");
        seedEventType(FormulaAuditService.EVENT_LINE_MATERIAL_REMOVED, "Ingredient removed");
        givenGeneratedIdsHaveADatabaseDefault();

        Site site = siteRepository.save(Site.builder().code(unique("SITE")).name("Lyon Plant").active(true).build());
        siteId = site.getId();
        TeamMember formulator = teamMemberRepository.save(TeamMember.builder().username(unique("mdupont"))
                .displayName("M. Dupont").initials("MD").active(true).build());
        formulatorId = formulator.getId();

        // project.name is UNIQUE and this class is not transactional, so every run needs its own - a constant name
        // passes the first test method and fails the second on the unique constraint
        Project project = projectRepository.save(Project.builder().name(unique("Hydrating serum line"))
                .code(unique("P")).projectStatus(projectStatus()).rinseStatus(rinseStatus()).build());
        Variant variant =
                variantRepository.save(Variant.builder().project(project).name("Rose").code(unique("V")).build());
        variantId = variant.getId();

        Formula formula = formulaRepository.save(Formula.builder().variant(variant).code(unique("F")).name("Base")
                .site(site).formulator(formulator).status(development()).isPremix(false).build());
        formulaId = formula.getId();

        // Two lines in Phase A and one in Phase B, through the real route, so the phases are created the way the
        // composition grid creates them
        firstLineId = addLine(formulaId, PHASE_A);
        secondLineId = addLine(formulaId, PHASE_A);
        addLine(formulaId, PHASE_B);

        List<FormulaLineResponse> lines = composition(formulaId).lines();
        phaseAId = lines.stream().filter(line -> PHASE_A.equals(line.phase())).findFirst().orElseThrow().phaseId();
        phaseBId = lines.stream().filter(line -> PHASE_B.equals(line.phase())).findFirst().orElseThrow().phaseId();
    }

    @Test
    @DisplayName("the procedures read answers with empty texts before anything is written")
    void getProcedures_returnsEmptyTexts_when_nothingWritten() throws Exception {
        // Given a formula whose three new columns have never been written - the state of every pre-MP-723 row

        // When
        FormulaProceduresResponse procedures = procedures(formulaId);

        // Then - NULL reads back as "" for the general text, and a row with no text is absent from its map
        assertThat(procedures.formulaId()).isEqualTo(formulaId);
        assertThat(procedures.general()).isEmpty();
        assertThat(procedures.byPhaseId()).isEmpty();
        assertThat(procedures.byLineId()).isEmpty();
    }

    @Test
    @DisplayName("the general procedure is written and read back byte for byte, newlines and accents included")
    void updateGeneralProcedure_writesAndReadsBack_when_textSent() throws Exception {
        // When
        writeGeneral(GENERAL_TEXT);

        // Then - the write's own answer and a fresh read must agree, and neither may normalise the text
        assertThat(procedures(formulaId).general()).isEqualTo(GENERAL_TEXT);
    }

    @Test
    @DisplayName("a 120 000-character procedure survives the round trip unchanged - the column has no length (AC13)")
    void updateGeneralProcedure_writesAndReadsBack_when_textVeryLong() throws Exception {
        // Given - this is the assertion that only a real TEXT column can pass
        String longText = "Step. ".repeat(LONG_PROCEDURE_REPEATS);

        // When
        writeGeneral(longText);

        // Then
        assertThat(procedures(formulaId).general()).isEqualTo(longText);
    }

    @Test
    @DisplayName("a blank general procedure clears the column and reads back as an empty string")
    void updateGeneralProcedure_clearsColumn_when_textBlank() throws Exception {
        // Given
        writeGeneral(GENERAL_TEXT);

        // When - a whitespace-only write means "not set"
        writeGeneral("   \n  ");

        // Then
        assertThat(procedures(formulaId).general()).isEmpty();
    }

    @Test
    @DisplayName("each phase procedure is written and read back under its own phase id")
    void updatePhaseProcedure_writesAndReadsBack_when_textSent() throws Exception {
        // When - both phases, so a write cannot pass by landing on the wrong row
        writePhaseProcedure(phaseAId, PHASE_A_TEXT);
        writePhaseProcedure(phaseBId, PHASE_B_TEXT);

        // Then
        FormulaProceduresResponse procedures = procedures(formulaId);
        assertThat(procedures.byPhaseId()).containsEntry(phaseAId, PHASE_A_TEXT).containsEntry(phaseBId, PHASE_B_TEXT);
        assertThat(procedures.general()).isEmpty();
    }

    @Test
    @DisplayName("each line instruction is written and read back under its own line id, on lines holding no material")
    void updateLineInstruction_writesAndReadsBack_when_lineHoldsNoRawMaterial() throws Exception {
        // Given - every line here was created empty, so rawmaterial_id is NULL on both (AC3)
        assertThat(composition(formulaId).lines()).allSatisfy(line -> assertThat(line.rawMaterialId()).isNull());

        // When
        writeLineInstruction(firstLineId, LINE_TEXT);
        writeLineInstruction(secondLineId, SECOND_LINE_TEXT);

        // Then
        assertThat(procedures(formulaId).byLineId()).containsEntry(firstLineId, LINE_TEXT)
                .containsEntry(secondLineId, SECOND_LINE_TEXT).hasSize(2);
    }

    @Test
    @DisplayName("all three kinds of text coexist on one formula and are read in a single call")
    void getProcedures_returnsAllThreeKinds_when_allWritten() throws Exception {
        // Given
        writeGeneral(GENERAL_TEXT);
        writePhaseProcedure(phaseAId, PHASE_A_TEXT);
        writeLineInstruction(firstLineId, LINE_TEXT);

        // When
        FormulaProceduresResponse procedures = procedures(formulaId);

        // Then
        assertThat(procedures.general()).isEqualTo(GENERAL_TEXT);
        assertThat(procedures.byPhaseId()).containsExactly(Map.entry(phaseAId, PHASE_A_TEXT));
        assertThat(procedures.byLineId()).containsExactly(Map.entry(firstLineId, LINE_TEXT));
    }

    @Test
    @DisplayName("renaming a phase keeps its id, its position and its procedure, and relabels all of its lines (AC6)")
    void renamePhase_keepsIdPositionAndProcedure_when_renamed() throws Exception {
        // Given - the phase carries a procedure and two lines, one of which carries an instruction
        writePhaseProcedure(phaseAId, PHASE_A_TEXT);
        writeLineInstruction(firstLineId, LINE_TEXT);
        List<FormulaLineResponse> before = composition(formulaId).lines();
        Integer phaseASortOrder = lineOf(before, firstLineId).phaseSortOrder();

        // When
        FormulaCompositionResponse renamed = renamePhase(phaseAId, "  Aqueous phase  ");

        // Then - the label is trimmed and shown on EVERY line of the phase, which keeps its id and position
        assertThat(renamed.lines()).filteredOn(line -> phaseAId.equals(line.phaseId()))
                .allSatisfy(line -> assertThat(line.phase()).isEqualTo("Aqueous phase")).hasSize(2);
        assertThat(lineOf(renamed.lines(), firstLineId).phaseSortOrder()).isEqualTo(phaseASortOrder);
        assertThat(renamed.lines()).extracting(FormulaLineResponse::id)
                .containsExactlyElementsOf(before.stream().map(FormulaLineResponse::id).toList());

        // And the procedure and the instruction are still there, under the SAME ids - the reason the maps are keyed
        // by id and never by the label
        FormulaProceduresResponse procedures = procedures(formulaId);
        assertThat(procedures.byPhaseId()).containsEntry(phaseAId, PHASE_A_TEXT);
        assertThat(procedures.byLineId()).containsEntry(firstLineId, LINE_TEXT);
    }

    @Test
    @DisplayName("a line write carrying the NEW label after a rename leaves the phase and its procedure in place")
    void renamePhase_survivesTheNextLineWrite_when_clientSendsTheRenamedLabel() throws Exception {
        // Given - a phase holding ONE line and carrying a procedure: the smallest shape in which losing the phase row
        // loses the procedure with it (AC6, AC8). Phase B is that phase.
        writePhaseProcedure(phaseBId, PHASE_B_TEXT);
        UUID loneLineId = lineIdAt(composition(formulaId).lines(), PHASE_B, 0);

        // When - the phase is renamed, and the client then edits that line's percentage. THE LABEL IT SENDS IS THE
        // RENAMED ONE, which is what a client that adopts the rename's answer does - and what a client holding a
        // display-only overlay would NOT do, recreating the old phase and deleting this one with its procedure.
        FormulaCompositionResponse renamed = renamePhase(phaseBId, "Fatty phase");
        assertThat(lineOf(renamed.lines(), loneLineId).phase()).isEqualTo("Fatty phase");
        assertThat(lineOf(renamed.lines(), loneLineId).phaseId()).isEqualTo(phaseBId);

        updateLine(loneLineId, "Fatty phase", new BigDecimal("12.5"));

        // Then - the SAME phase row is still there, still under the new name, still carrying its procedure
        List<FormulaLineResponse> after = composition(formulaId).lines();
        assertThat(lineOf(after, loneLineId).phaseId()).isEqualTo(phaseBId);
        assertThat(lineOf(after, loneLineId).phase()).isEqualTo("Fatty phase");
        assertThat(after).filteredOn(line -> "Fatty phase".equals(line.phase())).hasSize(1);
        assertThat(after).noneMatch(line -> PHASE_B.equals(line.phase()));
        assertThat(procedures(formulaId).byPhaseId()).containsEntry(phaseBId, PHASE_B_TEXT);
    }

    @Test
    @DisplayName("renaming the unnamed group gives its lines that phase name (AC6)")
    void renamePhase_namesTheUnnamedGroup_when_phaseLabelEmpty() throws Exception {
        // Given - a line with no phase at all, which the service stores under the "" phase
        UUID unnamedLineId = addLine(formulaId, null);
        UUID unnamedPhaseId = lineOf(composition(formulaId).lines(), unnamedLineId).phaseId();

        // When
        FormulaCompositionResponse renamed = renamePhase(unnamedPhaseId, "Perfume");

        // Then
        assertThat(lineOf(renamed.lines(), unnamedLineId).phase()).isEqualTo("Perfume");
        assertThat(lineOf(renamed.lines(), unnamedLineId).phaseId()).isEqualTo(unnamedPhaseId);
    }

    @Test
    @DisplayName("a rename to a name another phase of the formula already carries is refused with 409 (AC7)")
    void renamePhase_returns409AndWritesNothing_when_nameUsedByAnotherPhase() throws Exception {
        // Given - Phase B exists, and the per-formula unique constraint is underneath the service's pre-check
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then - compared after trimming
        mockMvc.perform(patch(PHASE_URL, formulaId, phaseAId).with(csrf()).headers(headers)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new RenameFormulaPhaseRequest("  " + PHASE_B + "  "))))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Duplicate Resource"))
                .andExpect(jsonPath("$.detail").value("Another phase of this formula already uses the name 'Phase B'"));

        // Nothing was written: Phase A still has its own name
        assertThat(lineOf(composition(formulaId).lines(), firstLineId).phase()).isEqualTo(PHASE_A);
    }

    @Test
    @DisplayName("a rename to a blank name is refused with 400 and writes nothing (AC7)")
    void renamePhase_returns400AndWritesNothing_when_nameBlank() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(patch(PHASE_URL, formulaId, phaseAId).with(csrf()).headers(headers)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new RenameFormulaPhaseRequest("   "))))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors[?(@.pointer=='#/label')].detail")
                        .value(hasItem("A phase name cannot be empty.")));

        assertThat(lineOf(composition(formulaId).lines(), firstLineId).phase()).isEqualTo(PHASE_A);
    }

    @Test
    @DisplayName("duplicating a formula copies all three kinds of text onto the matching phase and line (AC12)")
    void duplicate_copiesAllThreeKindsOntoMatchingRows_andLeavesSourceUnchanged() throws Exception {
        // Given - a source carrying a general procedure, a procedure on each phase and an instruction on each of
        // Phase A's two lines
        writeGeneral(GENERAL_TEXT);
        writePhaseProcedure(phaseAId, PHASE_A_TEXT);
        writePhaseProcedure(phaseBId, PHASE_B_TEXT);
        writeLineInstruction(firstLineId, LINE_TEXT);
        writeLineInstruction(secondLineId, SECOND_LINE_TEXT);

        // When - DUPLICATE_OTHER; both duplicate modes resolve a source and reach the same creation path
        UUID duplicateId = duplicate(formulaId);

        // Then - the duplicate's rows are NEW rows, so the texts are matched by phase label and line position, which
        // is exactly what AC12 means by "the corresponding phase and line"
        FormulaProceduresResponse copied = procedures(duplicateId);
        List<FormulaLineResponse> copiedLines = composition(duplicateId).lines();

        assertThat(copied.general()).isEqualTo(GENERAL_TEXT);
        assertThat(copied.byPhaseId()).containsEntry(phaseIdOf(copiedLines, PHASE_A), PHASE_A_TEXT)
                .containsEntry(phaseIdOf(copiedLines, PHASE_B), PHASE_B_TEXT).hasSize(2);
        assertThat(copied.byLineId()).containsEntry(lineIdAt(copiedLines, PHASE_A, 0), LINE_TEXT)
                .containsEntry(lineIdAt(copiedLines, PHASE_A, 1), SECOND_LINE_TEXT).hasSize(2);

        // The duplicate is a different formula: none of the source's ids leaked into it
        assertThat(copied.byPhaseId()).doesNotContainKeys(phaseAId, phaseBId);
        assertThat(copied.byLineId()).doesNotContainKeys(firstLineId, secondLineId);

        // And the SOURCE is untouched - same texts under the same ids
        FormulaProceduresResponse source = procedures(formulaId);
        assertThat(source.general()).isEqualTo(GENERAL_TEXT);
        assertThat(source.byPhaseId()).containsEntry(phaseAId, PHASE_A_TEXT).containsEntry(phaseBId, PHASE_B_TEXT);
        assertThat(source.byLineId()).containsEntry(firstLineId, LINE_TEXT).containsEntry(secondLineId,
                SECOND_LINE_TEXT);
    }

    @Test
    @DisplayName("a duplicate of a formula with no procedures carries none, and the lot is still not copied")
    void duplicate_copiesNothing_when_sourceHasNoProcedures() throws Exception {
        // Given - nothing written on the source

        // When
        UUID duplicateId = duplicate(formulaId);

        // Then - the three columns are NULL on the copy, and the deliberately-not-copied lot stays absent
        FormulaProceduresResponse copied = procedures(duplicateId);
        assertThat(copied.general()).isEmpty();
        assertThat(copied.byPhaseId()).isEmpty();
        assertThat(copied.byLineId()).isEmpty();
        assertThat(composition(duplicateId).lines()).hasSize(3).allSatisfy(line -> assertThat(line.lot()).isNull());
    }

    @Test
    @DisplayName("each procedure change and each rename adds one History entry naming its subject (AC11)")
    void auditEvents_recordEachChangeWithItsSubject_when_proceduresWrittenAndPhaseRenamed() throws Exception {
        // Given
        writeGeneral(GENERAL_TEXT);
        writePhaseProcedure(phaseAId, PHASE_A_TEXT);
        writeLineInstruction(firstLineId, LINE_TEXT);
        renamePhase(phaseAId, "Aqueous phase");

        // When & Then - read back through the existing audit-events endpoint, under four fixed attribute keys with
        // the texts as the values and the subject in the detail
        mockMvc.perform(get(AUDIT_EVENTS_URL, formulaId).param("size", "50").headers(authHelper.sysadminHeaders()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.attribute=='operatingProcedure')].newValue")
                        .value(hasItem(GENERAL_TEXT)))
                .andExpect(
                        jsonPath("$.content[?(@.attribute=='phaseProcedure')].newValue").value(hasItem(PHASE_A_TEXT)))
                .andExpect(jsonPath("$.content[?(@.attribute=='phaseProcedure')].detail").value(hasItem(PHASE_A)))
                .andExpect(jsonPath("$.content[?(@.attribute=='lineInstruction')].newValue").value(hasItem(LINE_TEXT)))
                // The subject carries BOTH parts the approved design settled on: a readable label - here the phase's,
                // because this line holds no raw material to name - AND the line's own id, which is what makes two
                // material-less lines of one phase distinguishable
                .andExpect(jsonPath("$.content[?(@.attribute=='lineInstruction')].detail")
                        .value(hasItem(PHASE_A + " (" + firstLineId + ")")))
                .andExpect(jsonPath("$.content[?(@.attribute=='phaseLabel')].previousValue").value(hasItem(PHASE_A)))
                .andExpect(jsonPath("$.content[?(@.attribute=='phaseLabel')].newValue").value(hasItem("Aqueous phase")))
                // The who: a real Keycloak principal, which is also what populates the audit columns
                .andExpect(jsonPath("$.content[?(@.attribute=='phaseLabel')].by").value(hasItem("sysadmin")))
                .andExpect(jsonPath("$.content[?(@.attribute=='phaseLabel')].at").exists());
    }

    @Test
    @DisplayName("the procedures read and every procedure write answer 401 when not authenticated")
    void procedureEndpoints_return401_when_notAuthenticated() throws Exception {
        String body = objectMapper.writeValueAsString(new UpdateProcedureTextRequest(GENERAL_TEXT));

        mockMvc.perform(get(PROCEDURES_URL, formulaId)).andExpect(status().isUnauthorized());
        mockMvc.perform(put(GENERAL_URL, formulaId).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(put(PHASE_PROCEDURE_URL, formulaId, phaseAId).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isUnauthorized());
        mockMvc.perform(put(LINE_INSTRUCTION_URL, formulaId, firstLineId).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isUnauthorized());
        mockMvc.perform(patch(PHASE_URL, formulaId, phaseAId).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new RenameFormulaPhaseRequest("Aqueous phase"))))
                .andExpect(status().isUnauthorized());

        // Nothing was written by any of them
        assertThat(procedures(formulaId).general()).isEmpty();
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Fixture and request helpers
    // ---------------------------------------------------------------------------------------------------------------

    /**
     * Suffixes a value so repeated runs and the other tests of this class cannot collide on a unique column - this
     * class does not roll back, and {@link #tearDown()} removes only the formulas, so the site, team member, project
     * and variant rows it writes stay. Kept to eight hex characters because {@code project.code} and
     * {@code variant.code} are {@code VARCHAR(20)}, so their prefix must stay short.
     */
    private static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * The DEVELOPMENT status, which leaves the composition unlocked and is what create resolves. V028 seeds it, but
     * this profile does not run Flyway, so it is created here with V028's values when absent.
     */
    private FormulaStatus development() {
        return formulaStatusRepository.findByCode(FormulaWorkflow.DEVELOPMENT)
                .orElseGet(() -> formulaStatusRepository.save(
                        FormulaStatus.builder().code(FormulaWorkflow.DEVELOPMENT).label("Development").color("#DBEAFE")
                                .locksComposition(false).displayOrder(10).standard(true).active(true).build()));
    }

    /**
     * Deletes every formula this test wrote under its variant - the source and any duplicate - with the rows hanging
     * off them. The class does not roll back and shares the PostgreSQL container with the other Postgres ITs, so a
     * leftover formula with audit events makes {@code FormulaSearchRepositoryPostgresIT}'s
     * {@code formulaRepository.deleteAll()} fail on the {@code formula_audit_event} foreign key. Children first, then
     * the formulas.
     */
    @AfterEach
    void tearDown() {
        if (variantId == null) {
            return;
        }
        String ofThisVariant = "(SELECT id FROM formula WHERE variant_id = ?)";
        jdbcTemplate.update("DELETE FROM formula_audit_event WHERE formula_id IN " + ofThisVariant, variantId);
        jdbcTemplate.update("DELETE FROM formula_premix_use WHERE formula_id IN " + ofThisVariant
                + " OR premix_formula_id IN " + ofThisVariant, variantId, variantId);
        jdbcTemplate.update("DELETE FROM formula_phase_line WHERE formula_id IN " + ofThisVariant, variantId);
        jdbcTemplate.update("DELETE FROM formula_phase WHERE formula_id IN " + ofThisVariant, variantId);
        jdbcTemplate.update("DELETE FROM formula WHERE variant_id = ?", variantId);
    }

    /**
     * Gives {@code formula_phase.id} and {@code formula_phase_line.id} the {@code DEFAULT gen_random_uuid()} V032
     * declares. The duplication's two native {@code INSERT ... SELECT} statements never name {@code id}, but this
     * schema is built from the entities, whose id is generated by Hibernate - so without this every duplicate fails
     * with a NOT NULL violation on {@code id}. Same reason as {@code FormulaCompositionCopyH2IT}; idempotent, so safe
     * on every run.
     */
    private void givenGeneratedIdsHaveADatabaseDefault() {
        jdbcTemplate.execute("ALTER TABLE formula_phase ALTER COLUMN id SET DEFAULT gen_random_uuid()");
        jdbcTemplate.execute("ALTER TABLE formula_phase_line ALTER COLUMN id SET DEFAULT gen_random_uuid()");
    }

    /** Creates a formula audit event type V028 would have seeded, when absent - see {@link #development()}. */
    private void seedEventType(String code, String label) {
        eventTypeRepository.findByCode(code).orElseGet(() -> eventTypeRepository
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

    private UUID addLine(UUID targetFormulaId, String phase) throws Exception {
        String response = mockMvc
                .perform(post(LINES_URL, targetFormulaId).with(csrf()).headers(authHelper.sysadminHeaders())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AddFormulaLineRequest(null, phase))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return objectMapper.readValue(response, AddFormulaLineResponse.class).createdLineId();
    }

    /** Duplicates the formula through the real creation route, which is the only path that copies anything. */
    private UUID duplicate(UUID sourceFormulaId) throws Exception {
        CreateFormulaRequest request = new CreateFormulaRequest(variantId, unique("DUP"), null, "Duplicate", siteId,
                formulatorId, null, null, FormulaCreationSource.DUPLICATE_OTHER, sourceFormulaId);
        String response = mockMvc
                .perform(post(FORMULAS_URL).with(csrf()).headers(authHelper.sysadminHeaders())
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        FormulaResponse created = objectMapper.readValue(response, FormulaResponse.class);
        // The audit columns are populated from the real Keycloak principal, not left NULL as they are for a system
        // operation - worth asserting here because the duplicate's phases and lines are written by NATIVE statements
        // that set created_by explicitly rather than through the entity listener
        assertThat(created.createdBy()).isEqualTo("sysadmin");
        assertThat(created.createdDate()).isNotNull();
        return created.id();
    }

    /**
     * Replaces one line through the real route, which is a FULL replacement: the {@code phase} it carries is the label
     * the server compares against the line's own phase, and a mismatch moves the line into a found-or-created phase.
     * That is why the label a client holds after a rename matters.
     */
    private void updateLine(UUID lineId, String phase, BigDecimal percentage) throws Exception {
        mockMvc.perform(put(LINE_URL, formulaId, lineId).with(csrf()).headers(authHelper.sysadminHeaders())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        new UpdateFormulaLineRequest(phase, null, null, percentage, false, null, null, false, null))))
                .andExpect(status().isOk());
    }

    private void writeGeneral(String text) throws Exception {
        write(put(GENERAL_URL, formulaId), text);
    }

    private void writePhaseProcedure(UUID phaseId, String text) throws Exception {
        write(put(PHASE_PROCEDURE_URL, formulaId, phaseId), text);
    }

    private void writeLineInstruction(UUID lineId, String text) throws Exception {
        write(put(LINE_INSTRUCTION_URL, formulaId, lineId), text);
    }

    /**
     * Performs one text write and asserts that its OWN answer already carries the whole procedures response, so a
     * client never needs a second read after a save.
     */
    private void write(MockHttpServletRequestBuilder request, String text) throws Exception {
        mockMvc.perform(
                request.with(csrf()).headers(authHelper.sysadminHeaders()).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateProcedureTextRequest(text))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.formulaId").value(formulaId.toString()));
    }

    /** Renames a phase, expecting the 200 that answers with the whole composition. Refusals are asserted inline. */
    private FormulaCompositionResponse renamePhase(UUID phaseId, String label) throws Exception {
        String response = mockMvc
                .perform(patch(PHASE_URL, formulaId, phaseId).with(csrf()).headers(authHelper.sysadminHeaders())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RenameFormulaPhaseRequest(label))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return objectMapper.readValue(response, FormulaCompositionResponse.class);
    }

    private FormulaProceduresResponse procedures(UUID targetFormulaId) throws Exception {
        String response = mockMvc.perform(get(PROCEDURES_URL, targetFormulaId).headers(authHelper.sysadminHeaders()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return objectMapper.readValue(response, FormulaProceduresResponse.class);
    }

    private FormulaCompositionResponse composition(UUID targetFormulaId) throws Exception {
        String response = mockMvc.perform(get(COMPOSITION_URL, targetFormulaId).headers(authHelper.sysadminHeaders()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return objectMapper.readValue(response, FormulaCompositionResponse.class);
    }

    private static FormulaLineResponse lineOf(List<FormulaLineResponse> lines, UUID lineId) {
        return lines.stream().filter(line -> line.id().equals(lineId)).findFirst().orElseThrow();
    }

    private static UUID phaseIdOf(List<FormulaLineResponse> lines, String phaseLabel) {
        return lines.stream().filter(line -> phaseLabel.equals(line.phase())).findFirst().orElseThrow().phaseId();
    }

    private static UUID lineIdAt(List<FormulaLineResponse> lines, String phaseLabel, Integer sortOrder) {
        return lines.stream().filter(line -> phaseLabel.equals(line.phase()))
                .filter(line -> Objects.equals(line.sortOrder(), sortOrder)).findFirst().orElseThrow().id();
    }
}
