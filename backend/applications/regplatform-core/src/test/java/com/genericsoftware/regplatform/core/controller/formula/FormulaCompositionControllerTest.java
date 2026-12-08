package com.genericsoftware.regplatform.core.controller.formula;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.warning.Pictogram;
import com.genericsoftware.regplatform.core.dto.formula.FormulaCompositionResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaLineResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaProceduresResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaScreeningResponse;
import com.genericsoftware.regplatform.core.dto.formula.RenameFormulaPhaseRequest;
import com.genericsoftware.regplatform.core.dto.formula.ScreeningAlertLabelResponse;
import com.genericsoftware.regplatform.core.dto.formula.ScreeningRawMaterialRowResponse;
import com.genericsoftware.regplatform.core.dto.formula.ScreeningWarningResponse;
import com.genericsoftware.regplatform.core.dto.formula.UpdateProcedureTextRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.service.formula.FormulaCompositionService;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller tests for {@link FormulaCompositionController}'s operating-procedure endpoints (MP-723) - the procedures
 * read, the three free-text writes and the phase rename - and its Screening read (MP-727).
 *
 * <p>
 * The service layer is mocked; what is under test is the HTTP contract - the routes the approved frontend mocks pin,
 * the JSON shape of the Screening answer, the request bodies reaching the service unchanged, request-body validation,
 * and the localized RFC 7807 ProblemDetail a refusal produces. Authentication is real (Keycloak via TestContainers), so
 * these tests need Docker; every route is open to any authenticated user, and each is asserted to answer 401 without a
 * token.
 *
 * <p>
 * Both new message keys are asserted in English AND in French: a key present only in {@code messages.properties}
 * renders as the raw key for a French user, which no English-only assertion would catch.
 *
 * @see FormulaCompositionController
 * @see FormulaCompositionService
 * @since 1.0
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("FormulaCompositionController Operating Procedure Tests")
class FormulaCompositionControllerTest {

    private static final String PROCEDURES_URL = "/v1/formulas/{formulaId}/procedures";
    private static final String GENERAL_URL = "/v1/formulas/{formulaId}/procedures/general";
    private static final String PHASE_PROCEDURE_URL = "/v1/formulas/{formulaId}/phases/{phaseId}/procedure";
    private static final String LINE_INSTRUCTION_URL = "/v1/formulas/{formulaId}/lines/{lineId}/instruction";
    private static final String PHASE_URL = "/v1/formulas/{formulaId}/phases/{phaseId}";
    private static final String SCREENING_URL = "/v1/formulas/{formulaId}/screening/raw-materials";

    private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");
    private static final String ACCEPT_LANGUAGE = "Accept-Language";
    private static final String VALIDATION_ERROR_TYPE = "https://api.example.invalid/problems/validation-error";
    private static final String LABEL_POINTER_DETAIL = "$.errors[?(@.pointer=='#/label')].detail";

    private static final String GENERAL_TEXT = "Heat phase A to 75 °C under gentle stirring.\nCool to 40 °C.";
    private static final String PHASE_TEXT = "Weigh the aqueous ingredients, then hold until hydrated.";
    private static final String LINE_TEXT = "Add below 35 °C.";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private FormulaCompositionService compositionService;

    @Nested
    @DisplayName("GET /v1/formulas/{formulaId}/procedures")
    class GetProcedures {

        @Test
        @DisplayName("returns 200 with the general text and the id-keyed phase and line texts")
        void getProcedures_returns200WithProcedures_when_formulaExists() throws Exception {
            // Given
            UUID formulaId = UUID.randomUUID();
            UUID phaseId = UUID.randomUUID();
            UUID lineId = UUID.randomUUID();
            when(compositionService.getProcedures(formulaId)).thenReturn(procedures(formulaId, phaseId, lineId));

            // When & Then - the maps are keyed by id, never by the phase label
            mockMvc.perform(get(PROCEDURES_URL, formulaId).headers(authHelper.sysadminHeaders()))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.formulaId").value(formulaId.toString()))
                    .andExpect(jsonPath("$.general").value(GENERAL_TEXT))
                    .andExpect(jsonPath("$.byPhaseId['" + phaseId + "']").value(PHASE_TEXT))
                    .andExpect(jsonPath("$.byLineId['" + lineId + "']").value(LINE_TEXT));

            verify(compositionService).getProcedures(formulaId);
        }

        @Test
        @DisplayName("returns 200 with an empty general text and empty maps when nothing is set")
        void getProcedures_returns200WithEmptyTexts_when_nothingSet() throws Exception {
            // Given - "not set" is served as an empty string, and a row with no text is absent from its map
            UUID formulaId = UUID.randomUUID();
            when(compositionService.getProcedures(formulaId))
                    .thenReturn(new FormulaProceduresResponse(formulaId, "", Map.of(), Map.of()));

            // When & Then
            mockMvc.perform(get(PROCEDURES_URL, formulaId).headers(authHelper.sysadminHeaders()))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.general").value(""))
                    .andExpect(jsonPath("$.byPhaseId").isEmpty()).andExpect(jsonPath("$.byLineId").isEmpty());
        }

        @Test
        @DisplayName("returns 404 when the formula does not exist")
        void getProcedures_returns404_when_formulaNotFound() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            when(compositionService.getProcedures(MISSING_ID))
                    .thenThrow(new ResourceNotFoundException("exception.formula.not.found.by.id", MISSING_ID));

            // When & Then
            mockMvc.perform(get(PROCEDURES_URL, MISSING_ID).headers(headers)).andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.detail")
                            .value("Formula with ID '00000000-0000-0000-0000-000000000000' not found"));
        }

        @Test
        @DisplayName("returns 401 when not authenticated")
        void getProcedures_returns401_when_notAuthenticated() throws Exception {
            mockMvc.perform(get(PROCEDURES_URL, UUID.randomUUID())).andExpect(status().isUnauthorized());

            verifyNoInteractions(compositionService);
        }
    }

    @Nested
    @DisplayName("GET /v1/formulas/{formulaId}/screening/raw-materials")
    class GetScreeningRawMaterials {

        @Test
        @DisplayName("MP-727: returns 200 with isPremix, the alert labels and each row's warnings in the agreed shape")
        void getScreeningRawMaterials_returns200WithTheContractShape_when_formulaExists() throws Exception {
            // Given
            UUID formulaId = UUID.randomUUID();
            UUID labelId = UUID.randomUUID();
            UUID rawMaterialId = UUID.randomUUID();
            ScreeningWarningResponse warning = new ScreeningWarningResponse(labelId, Pictogram.RED, "",
                    ZonedDateTime.parse("2026-10-15T14:30:00Z"));
            ScreeningRawMaterialRowResponse row = new ScreeningRawMaterialRowResponse(rawMaterialId, "Olive oil",
                    new BigDecimal("12.34"), List.of("A", "C"), List.of("PX-EMULSE"), List.of(warning));
            when(compositionService.getScreeningRawMaterials(formulaId)).thenReturn(new FormulaScreeningResponse(
                    formulaId, true, List.of(new ScreeningAlertLabelResponse(labelId, "Palm oil")), List.of(row)));

            // When & Then - the flag is served as "isPremix", never as Jackson's is-getter name "premix"
            mockMvc.perform(get(SCREENING_URL, formulaId).headers(authHelper.sysadminHeaders()))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.formulaId").value(formulaId.toString()))
                    .andExpect(jsonPath("$.isPremix").value(true)).andExpect(jsonPath("$.premix").doesNotExist())
                    .andExpect(jsonPath("$.alertLabels[0].id").value(labelId.toString()))
                    .andExpect(jsonPath("$.alertLabels[0].name").value("Palm oil"))
                    .andExpect(jsonPath("$.rows[0].rawMaterialId").value(rawMaterialId.toString()))
                    .andExpect(jsonPath("$.rows[0].commercialName").value("Olive oil"))
                    .andExpect(jsonPath("$.rows[0].totalPercentage").value(12.34))
                    .andExpect(jsonPath("$.rows[0].phases[0]").value("A"))
                    .andExpect(jsonPath("$.rows[0].phases[1]").value("C"))
                    .andExpect(jsonPath("$.rows[0].viaPremixCodes[0]").value("PX-EMULSE"))
                    .andExpect(jsonPath("$.rows[0].warnings[0].alertLabelId").value(labelId.toString()))
                    .andExpect(jsonPath("$.rows[0].warnings[0].pictogram").value("RED"))
                    .andExpect(jsonPath("$.rows[0].warnings[0].notes").value(""))
                    .andExpect(jsonPath("$.rows[0].warnings[0].lastUpdatedAt").value("2026-10-15T14:30:00Z"));
        }

        @Test
        @DisplayName("returns 404 when the formula does not exist")
        void getScreeningRawMaterials_returns404_when_formulaNotFound() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            when(compositionService.getScreeningRawMaterials(MISSING_ID))
                    .thenThrow(new ResourceNotFoundException("exception.formula.not.found.by.id", MISSING_ID));

            // When & Then
            mockMvc.perform(get(SCREENING_URL, MISSING_ID).headers(headers)).andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.detail")
                            .value("Formula with ID '00000000-0000-0000-0000-000000000000' not found"));
        }

        @Test
        @DisplayName("returns 401 when not authenticated")
        void getScreeningRawMaterials_returns401_when_notAuthenticated() throws Exception {
            mockMvc.perform(get(SCREENING_URL, UUID.randomUUID())).andExpect(status().isUnauthorized());

            verifyNoInteractions(compositionService);
        }
    }

    @Nested
    @DisplayName("PUT /v1/formulas/{formulaId}/procedures/general")
    class UpdateGeneralProcedure {

        @Test
        @DisplayName("returns 200 and passes the whole multi-line text to the service unchanged")
        void updateGeneralProcedure_returns200AndPassesText_when_textSent() throws Exception {
            // Given
            UUID formulaId = UUID.randomUUID();
            UUID phaseId = UUID.randomUUID();
            UUID lineId = UUID.randomUUID();
            when(compositionService.updateGeneralProcedure(eq(formulaId), any(UpdateProcedureTextRequest.class)))
                    .thenReturn(procedures(formulaId, phaseId, lineId));

            // When & Then
            mockMvc.perform(put(GENERAL_URL, formulaId).with(csrf()).headers(authHelper.sysadminHeaders())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(new UpdateProcedureTextRequest(GENERAL_TEXT))))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.general").value(GENERAL_TEXT));

            // Newlines and spacing are the author's content, so they must survive the round trip untouched
            assertThat(capturedText(formulaId)).isEqualTo(GENERAL_TEXT);
        }

        @Test
        @DisplayName("returns 200 and passes a null text through, which is how a procedure is cleared")
        void updateGeneralProcedure_passesNull_when_textNull() throws Exception {
            // Given - the component is a plain nullable String, not Optional, precisely so this reaches the service
            UUID formulaId = UUID.randomUUID();
            when(compositionService.updateGeneralProcedure(eq(formulaId), any(UpdateProcedureTextRequest.class)))
                    .thenReturn(new FormulaProceduresResponse(formulaId, "", Map.of(), Map.of()));

            // When & Then
            mockMvc.perform(put(GENERAL_URL, formulaId).with(csrf()).headers(authHelper.sysadminHeaders())
                    .contentType(MediaType.APPLICATION_JSON).content("{\"text\":null}")).andExpect(status().isOk())
                    .andExpect(jsonPath("$.general").value(""));

            assertThat(capturedText(formulaId)).isNull();
        }

        @Test
        @DisplayName("returns 400 with the English composition-locked message when the composition is locked")
        void updateGeneralProcedure_returns400_when_compositionLocked() throws Exception {
            // Given - AC9 reuses the key composition writes already use; no new message, no new status
            UUID formulaId = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            when(compositionService.updateGeneralProcedure(eq(formulaId), any(UpdateProcedureTextRequest.class)))
                    .thenThrow(new BusinessRuleException("exception.formula.composition.locked", "PRJ1-1.01",
                            "Validated"));

            // When & Then
            mockMvc.perform(
                    put(GENERAL_URL, formulaId).with(csrf()).headers(headers).contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(new UpdateProcedureTextRequest(GENERAL_TEXT))))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.detail").value(
                            "The composition of formula 'PRJ1-1.01' is locked in status 'Validated' and cannot be modified"));
        }

        @Test
        @DisplayName("returns 401 when not authenticated")
        void updateGeneralProcedure_returns401_when_notAuthenticated() throws Exception {
            mockMvc.perform(put(GENERAL_URL, UUID.randomUUID()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(new UpdateProcedureTextRequest(GENERAL_TEXT))))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(compositionService);
        }

        private String capturedText(UUID formulaId) {
            ArgumentCaptor<UpdateProcedureTextRequest> captor =
                    ArgumentCaptor.forClass(UpdateProcedureTextRequest.class);
            verify(compositionService).updateGeneralProcedure(eq(formulaId), captor.capture());
            return captor.getValue().text();
        }
    }

    @Nested
    @DisplayName("PUT /v1/formulas/{formulaId}/phases/{phaseId}/procedure")
    class UpdatePhaseProcedure {

        @Test
        @DisplayName("returns 200 and passes both path ids and the text to the service")
        void updatePhaseProcedure_returns200AndPassesIds_when_textSent() throws Exception {
            // Given
            UUID formulaId = UUID.randomUUID();
            UUID phaseId = UUID.randomUUID();
            UUID lineId = UUID.randomUUID();
            when(compositionService.updatePhaseProcedure(eq(formulaId), eq(phaseId),
                    any(UpdateProcedureTextRequest.class))).thenReturn(procedures(formulaId, phaseId, lineId));

            // When & Then
            mockMvc.perform(put(PHASE_PROCEDURE_URL, formulaId, phaseId).with(csrf())
                    .headers(authHelper.sysadminHeaders()).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(new UpdateProcedureTextRequest(PHASE_TEXT))))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.byPhaseId['" + phaseId + "']").value(PHASE_TEXT));

            ArgumentCaptor<UpdateProcedureTextRequest> captor =
                    ArgumentCaptor.forClass(UpdateProcedureTextRequest.class);
            verify(compositionService).updatePhaseProcedure(eq(formulaId), eq(phaseId), captor.capture());
            assertThat(captor.getValue().text()).isEqualTo(PHASE_TEXT);
        }

        @Test
        @DisplayName("returns 404 when the phase is not a phase of that formula")
        void updatePhaseProcedure_returns404_when_phaseNotOfFormula() throws Exception {
            // Given
            UUID formulaId = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            when(compositionService.updatePhaseProcedure(eq(formulaId), eq(MISSING_ID),
                    any(UpdateProcedureTextRequest.class)))
                    .thenThrow(new ResourceNotFoundException("exception.formula.phase.not.found.by.id", MISSING_ID));

            // When & Then
            mockMvc.perform(put(PHASE_PROCEDURE_URL, formulaId, MISSING_ID).with(csrf()).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(new UpdateProcedureTextRequest(PHASE_TEXT))))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.detail")
                            .value("Formula phase with ID '00000000-0000-0000-0000-000000000000' not found"));
        }

        @Test
        @DisplayName("returns 401 when not authenticated")
        void updatePhaseProcedure_returns401_when_notAuthenticated() throws Exception {
            mockMvc.perform(put(PHASE_PROCEDURE_URL, UUID.randomUUID(), UUID.randomUUID()).with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(new UpdateProcedureTextRequest(PHASE_TEXT))))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(compositionService);
        }
    }

    @Nested
    @DisplayName("PUT /v1/formulas/{formulaId}/lines/{lineId}/instruction")
    class UpdateLineInstruction {

        @Test
        @DisplayName("returns 200 and passes both path ids and the text to the service")
        void updateLineInstruction_returns200AndPassesIds_when_textSent() throws Exception {
            // Given
            UUID formulaId = UUID.randomUUID();
            UUID phaseId = UUID.randomUUID();
            UUID lineId = UUID.randomUUID();
            when(compositionService.updateLineInstruction(eq(formulaId), eq(lineId),
                    any(UpdateProcedureTextRequest.class))).thenReturn(procedures(formulaId, phaseId, lineId));

            // When & Then
            mockMvc.perform(put(LINE_INSTRUCTION_URL, formulaId, lineId).with(csrf())
                    .headers(authHelper.sysadminHeaders()).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(new UpdateProcedureTextRequest(LINE_TEXT))))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.byLineId['" + lineId + "']").value(LINE_TEXT));

            ArgumentCaptor<UpdateProcedureTextRequest> captor =
                    ArgumentCaptor.forClass(UpdateProcedureTextRequest.class);
            verify(compositionService).updateLineInstruction(eq(formulaId), eq(lineId), captor.capture());
            assertThat(captor.getValue().text()).isEqualTo(LINE_TEXT);
        }

        @Test
        @DisplayName("returns 404 when the line is not a line of that formula")
        void updateLineInstruction_returns404_when_lineNotOfFormula() throws Exception {
            // Given
            UUID formulaId = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            when(compositionService.updateLineInstruction(eq(formulaId), eq(MISSING_ID),
                    any(UpdateProcedureTextRequest.class)))
                    .thenThrow(new ResourceNotFoundException("exception.formula.line.not.found.by.id", MISSING_ID));

            // When & Then
            mockMvc.perform(put(LINE_INSTRUCTION_URL, formulaId, MISSING_ID).with(csrf()).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(new UpdateProcedureTextRequest(LINE_TEXT))))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.detail")
                            .value("Formula line with ID '00000000-0000-0000-0000-000000000000' not found"));
        }

        @Test
        @DisplayName("returns 401 when not authenticated")
        void updateLineInstruction_returns401_when_notAuthenticated() throws Exception {
            mockMvc.perform(put(LINE_INSTRUCTION_URL, UUID.randomUUID(), UUID.randomUUID()).with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(new UpdateProcedureTextRequest(LINE_TEXT))))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(compositionService);
        }
    }

    @Nested
    @DisplayName("PATCH /v1/formulas/{formulaId}/phases/{phaseId}")
    class RenamePhase {

        @Test
        @DisplayName("returns 200 with the composition, whose lines carry the phase's new name")
        void renamePhase_returns200WithComposition_when_nameAccepted() throws Exception {
            // Given
            UUID formulaId = UUID.randomUUID();
            UUID phaseId = UUID.randomUUID();
            when(compositionService.renamePhase(eq(formulaId), eq(phaseId), any(RenameFormulaPhaseRequest.class)))
                    .thenReturn(composition(formulaId, phaseId, "Aqueous phase"));

            // When & Then
            mockMvc.perform(patch(PHASE_URL, formulaId, phaseId).with(csrf()).headers(authHelper.sysadminHeaders())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(new RenameFormulaPhaseRequest("Aqueous phase"))))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.lines[0].phaseId").value(phaseId.toString()))
                    .andExpect(jsonPath("$.lines[0].phase").value("Aqueous phase"))
                    .andExpect(jsonPath("$.lines[0].phaseSortOrder").value(0));

            ArgumentCaptor<RenameFormulaPhaseRequest> captor = ArgumentCaptor.forClass(RenameFormulaPhaseRequest.class);
            verify(compositionService).renamePhase(eq(formulaId), eq(phaseId), captor.capture());
            assertThat(captor.getValue().label()).isEqualTo("Aqueous phase");
        }

        @Test
        @DisplayName("returns 400 with the English blank-name field error and never reaches the service")
        void renamePhase_returns400WithFieldError_when_nameBlank() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");

            // When & Then
            mockMvc.perform(patch(PHASE_URL, UUID.randomUUID(), UUID.randomUUID()).with(csrf()).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(new RenameFormulaPhaseRequest("   "))))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.type").value(VALIDATION_ERROR_TYPE))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Validation Failed"))
                    .andExpect(jsonPath("$.detail").value("Validation failed for one or more fields"))
                    .andExpect(jsonPath(LABEL_POINTER_DETAIL).value("A phase name cannot be empty."));

            verifyNoInteractions(compositionService);
        }

        @Test
        @DisplayName("returns 400 with the French blank-name field error when Accept-Language is fr")
        void renamePhase_returnsFrenchFieldError_when_nameBlankAndAcceptLanguageIsFr() throws Exception {
            // Given - the key is new in MP-723, so both locale files are pinned here
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "fr");

            // When & Then
            mockMvc.perform(patch(PHASE_URL, UUID.randomUUID(), UUID.randomUUID()).with(csrf()).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(new RenameFormulaPhaseRequest("   "))))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Échec de la validation"))
                    .andExpect(jsonPath("$.detail").value("La validation a échoué pour un ou plusieurs champs"))
                    .andExpect(jsonPath(LABEL_POINTER_DETAIL).value("Le nom de la phase ne peut pas être vide."));

            verifyNoInteractions(compositionService);
        }

        @Test
        @DisplayName("returns 400 with the blank-name field error when the name is missing altogether")
        void renamePhase_returns400WithFieldError_when_nameMissing() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");

            // When & Then
            mockMvc.perform(patch(PHASE_URL, UUID.randomUUID(), UUID.randomUUID()).with(csrf()).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("Validation Failed"))
                    .andExpect(jsonPath(LABEL_POINTER_DETAIL).value("A phase name cannot be empty."));

            verifyNoInteractions(compositionService);
        }

        @Test
        @DisplayName("returns 409 with the English already-used message when another phase carries that name")
        void renamePhase_returns409_when_nameUsedByAnotherPhase() throws Exception {
            // Given
            UUID formulaId = UUID.randomUUID();
            UUID phaseId = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            when(compositionService.renamePhase(eq(formulaId), eq(phaseId), any(RenameFormulaPhaseRequest.class)))
                    .thenThrow(
                            new DuplicateResourceException("exception.formula.phase.label.already.exists", "Phase B"));

            // When & Then
            mockMvc.perform(patch(PHASE_URL, formulaId, phaseId).with(csrf()).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(new RenameFormulaPhaseRequest("Phase B"))))
                    .andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").value("Duplicate Resource")).andExpect(jsonPath("$.detail")
                            .value("Another phase of this formula already uses the name 'Phase B'"));
        }

        @Test
        @DisplayName("returns 409 with the French already-used message when Accept-Language is fr")
        void renamePhase_returnsFrench409_when_nameUsedByAnotherPhaseAndAcceptLanguageIsFr() throws Exception {
            // Given - the key is new in MP-723, so both locale files are pinned here
            UUID formulaId = UUID.randomUUID();
            UUID phaseId = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "fr");
            when(compositionService.renamePhase(eq(formulaId), eq(phaseId), any(RenameFormulaPhaseRequest.class)))
                    .thenThrow(
                            new DuplicateResourceException("exception.formula.phase.label.already.exists", "Phase B"));

            // When & Then
            mockMvc.perform(patch(PHASE_URL, formulaId, phaseId).with(csrf()).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(new RenameFormulaPhaseRequest("Phase B"))))
                    .andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").value("Ressource en doublon")).andExpect(jsonPath("$.detail")
                            .value("Une autre phase de cette formule utilise déjà le nom 'Phase B'"));
        }

        @Test
        @DisplayName("returns 400 with the composition-locked message when the composition is locked")
        void renamePhase_returns400_when_compositionLocked() throws Exception {
            // Given
            UUID formulaId = UUID.randomUUID();
            UUID phaseId = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            when(compositionService.renamePhase(eq(formulaId), eq(phaseId), any(RenameFormulaPhaseRequest.class)))
                    .thenThrow(new BusinessRuleException("exception.formula.composition.locked", "PRJ1-1.01",
                            "Validated"));

            // When & Then
            mockMvc.perform(patch(PHASE_URL, formulaId, phaseId).with(csrf()).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(new RenameFormulaPhaseRequest("Aqueous phase"))))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.detail").value(
                            "The composition of formula 'PRJ1-1.01' is locked in status 'Validated' and cannot be modified"));
        }

        @Test
        @DisplayName("returns 404 when the phase is not a phase of that formula")
        void renamePhase_returns404_when_phaseNotOfFormula() throws Exception {
            // Given
            UUID formulaId = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            when(compositionService.renamePhase(eq(formulaId), eq(MISSING_ID), any(RenameFormulaPhaseRequest.class)))
                    .thenThrow(new ResourceNotFoundException("exception.formula.phase.not.found.by.id", MISSING_ID));

            // When & Then
            mockMvc.perform(patch(PHASE_URL, formulaId, MISSING_ID).with(csrf()).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(new RenameFormulaPhaseRequest("Aqueous phase"))))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.detail")
                            .value("Formula phase with ID '00000000-0000-0000-0000-000000000000' not found"));
        }

        @Test
        @DisplayName("returns 404 with the French phase-not-found message when Accept-Language is fr")
        void renamePhase_returnsFrench404_when_phaseNotOfFormulaAndAcceptLanguageIsFr() throws Exception {
            // Given - the third key new in MP-723, and the one whose French rendering actually depends on
            // MessageFormat quote-doubling: `l''ID ''{0}''`. Written with single apostrophes it comes out mangled
            // with nothing else failing.
            UUID formulaId = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "fr");
            when(compositionService.renamePhase(eq(formulaId), eq(MISSING_ID), any(RenameFormulaPhaseRequest.class)))
                    .thenThrow(new ResourceNotFoundException("exception.formula.phase.not.found.by.id", MISSING_ID));

            // When & Then
            mockMvc.perform(patch(PHASE_URL, formulaId, MISSING_ID).with(csrf()).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(new RenameFormulaPhaseRequest("Aqueous phase"))))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Ressource non trouvée")).andExpect(jsonPath("$.detail")
                            .value("Phase de formule avec l'ID '00000000-0000-0000-0000-000000000000' non trouvée"));
        }

        @Test
        @DisplayName("returns 401 when not authenticated")
        void renamePhase_returns401_when_notAuthenticated() throws Exception {
            mockMvc.perform(patch(PHASE_URL, UUID.randomUUID(), UUID.randomUUID()).with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(new RenameFormulaPhaseRequest("Aqueous phase"))))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(compositionService);
        }
    }

    /** All three kinds of procedure set, so an assertion cannot pass by reading the wrong map. */
    private static FormulaProceduresResponse procedures(UUID formulaId, UUID phaseId, UUID lineId) {
        Map<UUID, String> byPhaseId = new LinkedHashMap<>();
        byPhaseId.put(phaseId, PHASE_TEXT);
        Map<UUID, String> byLineId = new LinkedHashMap<>();
        byLineId.put(lineId, LINE_TEXT);
        return new FormulaProceduresResponse(formulaId, GENERAL_TEXT, byPhaseId, byLineId);
    }

    /** A one-line composition whose line carries the given phase label - what a rename changes for the client. */
    private static FormulaCompositionResponse composition(UUID formulaId, UUID phaseId, String phaseLabel) {
        FormulaLineResponse line =
                new FormulaLineResponse(UUID.randomUUID(), phaseId, phaseLabel, 0, 0, UUID.randomUUID(), "Aqua pura",
                        null, null, null, new BigDecimal("70.00000"), false, null, null, false, null);
        return new FormulaCompositionResponse(formulaId, new BigDecimal("100.000"), List.of(line));
    }
}
