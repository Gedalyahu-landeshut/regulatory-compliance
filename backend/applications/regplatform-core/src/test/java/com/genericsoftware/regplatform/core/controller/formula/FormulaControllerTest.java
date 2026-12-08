package com.genericsoftware.regplatform.core.controller.formula;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.dto.formula.ChangeFormulaStatusRequest;
import com.genericsoftware.regplatform.core.dto.formula.FormulaResponse;
import com.genericsoftware.regplatform.core.dto.formula.UnlockFormulaCompositionRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.service.formula.FormulaService;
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
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller tests for the {@link FormulaController} workflow endpoints: {@code POST /v1/formulas/{id}/status} and
 * {@code POST /v1/formulas/{id}/unlock}.
 *
 * <p>
 * The service layer is mocked; what is under test is the HTTP contract - routing, request-body validation, the
 * propagation of {@link FormulaService}'s business exceptions to {@code GlobalExceptionHandler}, and the localized RFC
 * 7807 ProblemDetail the client receives. Authentication is real (Keycloak via TestContainers), so these tests need
 * Docker. The status endpoint is open to any authenticated user; the unlock endpoint is restricted to the
 * {@code SYSTEM_ADMINISTRATOR} realm role, so {@code sysadmin} reaches it and {@code regaffairs} is refused with 403.
 *
 * @see FormulaController
 * @see FormulaService
 * @since 1.0
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("FormulaController Tests")
class FormulaControllerTest {

    private static final String STATUS_URL = "/v1/formulas/{id}/status";
    private static final String UNLOCK_URL = "/v1/formulas/{id}/unlock";
    private static final UUID UNKNOWN_FORMULA_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");
    private static final String ACCEPT_LANGUAGE = "Accept-Language";
    private static final String VALIDATION_ERROR_TYPE = "https://api.example.invalid/problems/validation-error";
    private static final String STATUS_POINTER_DETAIL = "$.errors[?(@.pointer=='#/status')].detail";
    private static final String REASON_POINTER_DETAIL = "$.errors[?(@.pointer=='#/reason')].detail";
    /** Mirrors {@code @Size(max = 50)} on {@link ChangeFormulaStatusRequest#status()}. */
    private static final int MAX_STATUS_CODE_LENGTH = 50;
    /** Mirrors {@code @Size(max = 2000)} on the reason of both workflow requests. */
    private static final int MAX_REASON_LENGTH = 2000;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private FormulaService formulaService;

    @Nested
    @DisplayName("POST /v1/formulas/{id}/status")
    class ChangeStatus {

        @Test
        @DisplayName("returns 200 with the updated formula when the transition is accepted")
        void changeStatus_returns200WithFormula_when_transitionAccepted() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            var request = new ChangeFormulaStatusRequest("SUBMISSION_REJECTED", "Stability test failed");
            var response = formulaResponse(id, "SUBMISSION_REJECTED", "Submission rejected", false);
            when(formulaService.changeStatus(eq(id), any(ChangeFormulaStatusRequest.class))).thenReturn(response);

            // When & Then
            mockMvc.perform(post(STATUS_URL, id).with(csrf()).headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id.toString()))
                    .andExpect(jsonPath("$.code").value("PRJ01.V01.01"))
                    .andExpect(jsonPath("$.statusCode").value("SUBMISSION_REJECTED"))
                    .andExpect(jsonPath("$.statusLabel").value("Submission rejected"))
                    .andExpect(jsonPath("$.locksComposition").value(false))
                    .andExpect(jsonPath("$.createdDate").exists()).andExpect(jsonPath("$.modifiedDate").exists())
                    .andExpect(jsonPath("$.createdBy").value("sysadmin"))
                    .andExpect(jsonPath("$.modifiedBy").value("regaffairs"));

            // The path id and the full body reach the service unchanged.
            ArgumentCaptor<ChangeFormulaStatusRequest> captor =
                    ArgumentCaptor.forClass(ChangeFormulaStatusRequest.class);
            verify(formulaService).changeStatus(eq(id), captor.capture());
            assertThat(captor.getValue().status()).isEqualTo("SUBMISSION_REJECTED");
            assertThat(captor.getValue().reason()).isEqualTo("Stability test failed");
        }

        @Test
        @DisplayName("returns 400 with the English unlock-required message when the composition is locked")
        void changeStatus_returns400_when_lockedCompositionRequiresUnlock() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            var request = new ChangeFormulaStatusRequest("DEVELOPMENT", null);
            when(formulaService.changeStatus(eq(id), any(ChangeFormulaStatusRequest.class)))
                    .thenThrow(new BusinessRuleException("exception.formula.status.unlock.required", "Development"));

            // When & Then
            mockMvc.perform(post(STATUS_URL, id).with(csrf()).headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Validation Failed"))
                    .andExpect(jsonPath("$.detail")
                            .value("The composition is locked. Unlock it first to move this formula to 'Development'."))
                    .andExpect(jsonPath("$.instance").value("/v1/formulas/" + id + "/status"));

            verify(formulaService).changeStatus(eq(id), any(ChangeFormulaStatusRequest.class));
        }

        @Test
        @DisplayName("returns 400 with the French unlock-required message when Accept-Language is fr")
        void changeStatus_returnsFrenchMessage_when_lockedCompositionRequiresUnlockAndAcceptLanguageIsFr()
                throws Exception {
            // Given - the key is new in MP-709, so both locale files are pinned here; an English-only key would
            // render as the raw key for a French user.
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "fr");
            var request = new ChangeFormulaStatusRequest("DEVELOPMENT", null);
            when(formulaService.changeStatus(eq(id), any(ChangeFormulaStatusRequest.class)))
                    .thenThrow(new BusinessRuleException("exception.formula.status.unlock.required", "Development"));

            // When & Then
            mockMvc.perform(post(STATUS_URL, id).with(csrf()).headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Échec de la validation"))
                    .andExpect(jsonPath("$.detail").value(
                            "La composition est verrouillée. Déverrouillez-la d'abord pour faire passer cette formule à 'Development'."));

            verify(formulaService).changeStatus(eq(id), any(ChangeFormulaStatusRequest.class));
        }

        @Test
        @DisplayName("returns 400 with the reason-required message when the target status needs a reason")
        void changeStatus_returns400_when_reasonMissingForTransitionThatRequiresOne() throws Exception {
            // Given - reason is optional in the payload; the per-transition rule is the service's.
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            var request = new ChangeFormulaStatusRequest("SUBMISSION_REJECTED", null);
            when(formulaService.changeStatus(eq(id), any(ChangeFormulaStatusRequest.class))).thenThrow(
                    new BusinessRuleException("exception.formula.status.reason.required", "Submission rejected"));

            // When & Then
            mockMvc.perform(post(STATUS_URL, id).with(csrf()).headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.detail")
                            .value("A reason is required when changing the formula status to 'Submission rejected'"));

            verify(formulaService).changeStatus(eq(id), any(ChangeFormulaStatusRequest.class));
        }

        @Test
        @DisplayName("returns 400 with a status field error when the target status is missing")
        void changeStatus_returns400WithFieldError_when_statusMissing() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            var request = new ChangeFormulaStatusRequest(null, "Some reason");

            // When & Then
            mockMvc.perform(post(STATUS_URL, id).with(csrf()).headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.type").value(VALIDATION_ERROR_TYPE))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Validation Failed"))
                    .andExpect(jsonPath("$.detail").value("Validation failed for one or more fields"))
                    .andExpect(jsonPath(STATUS_POINTER_DETAIL).value("Formula status code is required"));

            verifyNoInteractions(formulaService);
        }

        @Test
        @DisplayName("returns 400 with the French status field error when Accept-Language is fr")
        void changeStatus_returnsFrenchFieldError_when_statusMissingAndAcceptLanguageIsFr() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "fr");
            var request = new ChangeFormulaStatusRequest(null, null);

            // When & Then
            mockMvc.perform(post(STATUS_URL, id).with(csrf()).headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Échec de la validation"))
                    .andExpect(jsonPath("$.detail").value("La validation a échoué pour un ou plusieurs champs"))
                    .andExpect(jsonPath(STATUS_POINTER_DETAIL).value("Le code du statut de formule est obligatoire"));

            verifyNoInteractions(formulaService);
        }

        @Test
        @DisplayName("returns 400 with a status field error when the target status is blank")
        void changeStatus_returns400WithFieldError_when_statusBlank() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            var request = new ChangeFormulaStatusRequest("   ", null);

            // When & Then
            mockMvc.perform(post(STATUS_URL, id).with(csrf()).headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("Validation Failed"))
                    .andExpect(jsonPath(STATUS_POINTER_DETAIL).value("Formula status code is required"));

            verifyNoInteractions(formulaService);
        }

        @Test
        @DisplayName("returns 400 with a status field error when the target status code is too long")
        void changeStatus_returns400WithFieldError_when_statusTooLong() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            var request = new ChangeFormulaStatusRequest("S".repeat(MAX_STATUS_CODE_LENGTH + 1), null);

            // When & Then
            mockMvc.perform(post(STATUS_URL, id).with(csrf()).headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(
                            jsonPath(STATUS_POINTER_DETAIL).value("Formula status code must not exceed 50 characters"));

            verifyNoInteractions(formulaService);
        }

        @Test
        @DisplayName("returns 400 with a reason field error when the reason is too long")
        void changeStatus_returns400WithFieldError_when_reasonTooLong() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            var request = new ChangeFormulaStatusRequest("SUBMISSION_REJECTED", "r".repeat(MAX_REASON_LENGTH + 1));

            // When & Then
            mockMvc.perform(post(STATUS_URL, id).with(csrf()).headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("Validation Failed"))
                    .andExpect(jsonPath(REASON_POINTER_DETAIL).value("Reason must not exceed 2000 characters"));

            verifyNoInteractions(formulaService);
        }

        @Test
        @DisplayName("returns 404 when the formula does not exist")
        void changeStatus_returns404_when_formulaNotFound() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            var request = new ChangeFormulaStatusRequest("ARCHIVED", null);
            when(formulaService.changeStatus(eq(UNKNOWN_FORMULA_ID), any(ChangeFormulaStatusRequest.class)))
                    .thenThrow(new ResourceNotFoundException("exception.formula.not.found.by.id", UNKNOWN_FORMULA_ID));

            // When & Then
            mockMvc.perform(post(STATUS_URL, UNKNOWN_FORMULA_ID).with(csrf()).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.detail")
                            .value("Formula with ID '00000000-0000-0000-0000-000000000000' not found"));

            verify(formulaService).changeStatus(eq(UNKNOWN_FORMULA_ID), any(ChangeFormulaStatusRequest.class));
        }

        @Test
        @DisplayName("returns 404 when the target status code does not exist")
        void changeStatus_returns404_when_targetStatusCodeUnknown() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            var request = new ChangeFormulaStatusRequest("NO_SUCH_STATUS", null);
            when(formulaService.changeStatus(eq(id), any(ChangeFormulaStatusRequest.class))).thenThrow(
                    new ResourceNotFoundException("exception.formula.status.not.found.by.code", "NO_SUCH_STATUS"));

            // When & Then
            mockMvc.perform(post(STATUS_URL, id).with(csrf()).headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Resource Not Found"))
                    .andExpect(jsonPath("$.detail").value("Formula status with code 'NO_SUCH_STATUS' not found"));

            verify(formulaService).changeStatus(eq(id), any(ChangeFormulaStatusRequest.class));
        }

        @Test
        @DisplayName("returns 401 when not authenticated")
        void changeStatus_returns401_when_notAuthenticated() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            var request = new ChangeFormulaStatusRequest("ARCHIVED", null);

            // When & Then
            mockMvc.perform(post(STATUS_URL, id).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isUnauthorized());

            verifyNoInteractions(formulaService);
        }
    }

    @Nested
    @DisplayName("POST /v1/formulas/{id}/unlock")
    class UnlockComposition {

        @Test
        @DisplayName("returns 200 with the formula back in Development when the composition is locked")
        void unlockComposition_returns200WithFormula_when_compositionLocked() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            var request = new UnlockFormulaCompositionRequest("Supplier changed a raw material grade");
            var response = formulaResponse(id, "DEVELOPMENT", "Development", false);
            when(formulaService.unlockComposition(eq(id), any(UnlockFormulaCompositionRequest.class)))
                    .thenReturn(response);

            // When & Then
            mockMvc.perform(post(UNLOCK_URL, id).with(csrf()).headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id.toString()))
                    .andExpect(jsonPath("$.statusCode").value("DEVELOPMENT"))
                    .andExpect(jsonPath("$.locksComposition").value(false))
                    .andExpect(jsonPath("$.createdDate").exists()).andExpect(jsonPath("$.modifiedDate").exists())
                    .andExpect(jsonPath("$.createdBy").value("sysadmin"))
                    .andExpect(jsonPath("$.modifiedBy").value("regaffairs"));

            ArgumentCaptor<UnlockFormulaCompositionRequest> captor =
                    ArgumentCaptor.forClass(UnlockFormulaCompositionRequest.class);
            verify(formulaService).unlockComposition(eq(id), captor.capture());
            assertThat(captor.getValue().reason()).isEqualTo("Supplier changed a raw material grade");
        }

        @Test
        @DisplayName("returns 400 with a reason field error when the reason is blank")
        void unlockComposition_returns400WithFieldError_when_reasonBlank() throws Exception {
            // Given - unlike the status change, the unlock reason is mandatory at the payload level.
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            var request = new UnlockFormulaCompositionRequest("   ");

            // When & Then
            mockMvc.perform(post(UNLOCK_URL, id).with(csrf()).headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.type").value(VALIDATION_ERROR_TYPE))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Validation Failed"))
                    .andExpect(jsonPath("$.detail").value("Validation failed for one or more fields"))
                    .andExpect(jsonPath(REASON_POINTER_DETAIL).value("A reason is required to unlock the composition"));

            verifyNoInteractions(formulaService);
        }

        @Test
        @DisplayName("returns 400 with a reason field error when the reason is missing")
        void unlockComposition_returns400WithFieldError_when_reasonMissing() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            var request = new UnlockFormulaCompositionRequest(null);

            // When & Then
            mockMvc.perform(post(UNLOCK_URL, id).with(csrf()).headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("Validation Failed"))
                    .andExpect(jsonPath(REASON_POINTER_DETAIL).value("A reason is required to unlock the composition"));

            verifyNoInteractions(formulaService);
        }

        @Test
        @DisplayName("returns 400 with the not-locked message when the composition is not locked")
        void unlockComposition_returns400_when_compositionNotLocked() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            var request = new UnlockFormulaCompositionRequest("Reopen for rework");
            when(formulaService.unlockComposition(eq(id), any(UnlockFormulaCompositionRequest.class)))
                    .thenThrow(new BusinessRuleException("exception.formula.composition.not.locked", "Development"));

            // When & Then
            mockMvc.perform(post(UNLOCK_URL, id).with(csrf()).headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.detail")
                            .value("The composition is not locked in status 'Development' and cannot be unlocked"));

            verify(formulaService).unlockComposition(eq(id), any(UnlockFormulaCompositionRequest.class));
        }

        @Test
        @DisplayName("returns 404 when the formula does not exist")
        void unlockComposition_returns404_when_formulaNotFound() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            var request = new UnlockFormulaCompositionRequest("Reopen for rework");
            when(formulaService.unlockComposition(eq(UNKNOWN_FORMULA_ID), any(UnlockFormulaCompositionRequest.class)))
                    .thenThrow(new ResourceNotFoundException("exception.formula.not.found.by.id", UNKNOWN_FORMULA_ID));

            // When & Then
            mockMvc.perform(post(UNLOCK_URL, UNKNOWN_FORMULA_ID).with(csrf()).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.detail")
                            .value("Formula with ID '00000000-0000-0000-0000-000000000000' not found"));

            verify(formulaService).unlockComposition(eq(UNKNOWN_FORMULA_ID),
                    any(UnlockFormulaCompositionRequest.class));
        }

        @Test
        @DisplayName("returns 401 when not authenticated")
        void unlockComposition_returns401_when_notAuthenticated() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            var request = new UnlockFormulaCompositionRequest("Reopen for rework");

            // When & Then
            mockMvc.perform(post(UNLOCK_URL, id).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isUnauthorized());

            verifyNoInteractions(formulaService);
        }

        @Test
        @DisplayName("returns 403 and never reaches the service when the caller is not a system administrator")
        void unlockComposition_returns403_when_callerNotSystemAdministrator() throws Exception {
            // Given - regaffairs holds REGULATORY_AFFAIRS_SPECIALIST only.
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.regaffairsHeaders();
            headers.set(ACCEPT_LANGUAGE, "en");
            var request = new UnlockFormulaCompositionRequest("Reopen for rework");

            // When & Then
            mockMvc.perform(post(UNLOCK_URL, id).with(csrf()).headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.status").value(403))
                    .andExpect(jsonPath("$.title").value("Authorization Failed")).andExpect(jsonPath("$.detail")
                            .value("Access denied. You do not have permission to perform this action."));

            verifyNoInteractions(formulaService);
        }
    }

    /**
     * Builds a formula response with distinct creator and modifier, so an assertion cannot pass by reading the wrong
     * audit field.
     */
    private static FormulaResponse formulaResponse(UUID id, String statusCode, String statusLabel,
            boolean locksComposition) {
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of("UTC"));
        return new FormulaResponse(id, UUID.randomUUID(), "PRJ01.V01", "PRJ01.V01.01", null, "Hydrating cream",
                UUID.randomUUID(), "Lyon plant", UUID.randomUUID(), "Jane Doe", UUID.randomUUID(), statusCode,
                statusLabel, locksComposition, new BigDecimal("1000.00"), null, null, false, null, now, now, "sysadmin",
                "regaffairs");
    }
}
