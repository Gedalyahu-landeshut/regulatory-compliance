package com.genericsoftware.regplatform.core.controller.formula;

import com.genericsoftware.regplatform.core.config.MessageSourceConfig;
import com.genericsoftware.regplatform.core.config.SecurityConfig;
import com.genericsoftware.regplatform.core.dto.formula.FormulaResponse;
import com.genericsoftware.regplatform.core.dto.formula.UnlockFormulaCompositionRequest;
import com.genericsoftware.regplatform.core.service.formula.FormulaAuditService;
import com.genericsoftware.regplatform.core.service.formula.FormulaCodeService;
import com.genericsoftware.regplatform.core.service.formula.FormulaService;
import com.genericsoftware.regplatform.core.service.i18n.MessageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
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
 * Web-layer test of the role restriction on {@code POST /v1/formulas/{id}/unlock}.
 *
 * <p>
 * Runs without a database or Docker: a {@code @WebMvcTest} slice that loads the production {@link SecurityConfig} (and
 * with it {@code @EnableMethodSecurity}, which is what makes the {@code @PreAuthorize} on
 * {@link FormulaController#unlockComposition} effective) and the production {@code GlobalExceptionHandler}, so the 403
 * asserted here is the real RFC 7807 response a client receives. The principal is supplied by {@link WithMockUser}; the
 * end-to-end check with real Keycloak tokens lives in {@link FormulaControllerTest}.
 *
 * <p>
 * {@link SecurityConfig} is conditional on the JWT issuer property, which the test {@code application.yaml} does not
 * set, so the slice sets it. Both URIs are only dereferenced when a bearer token is decoded, which never happens here.
 *
 * @see FormulaController
 * @see FormulaControllerTest
 * @since 1.0
 */
@WebMvcTest(controllers = FormulaController.class,
        properties = {"spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost/realms/test",
                "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost/realms/test/certs"})
@Import({SecurityConfig.class, MessageSourceConfig.class, MessageService.class})
@DisplayName("FormulaController unlock authorization")
class FormulaControllerUnlockAuthorizationTest {

    private static final String UNLOCK_URL = "/v1/formulas/{id}/unlock";
    private static final String ACCEPT_LANGUAGE = "Accept-Language";
    private static final String REASON = "Supplier changed a raw material grade";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private FormulaService formulaService;

    @MockitoBean
    private FormulaAuditService auditService;

    @MockitoBean
    private FormulaCodeService codeService;

    @Test
    @WithMockUser(username = "regaffairs", roles = "REGULATORY_AFFAIRS_SPECIALIST")
    @DisplayName("returns 403 ProblemDetail and never reaches the service when the caller is not a system administrator")
    void unlockComposition_returns403_when_callerNotSystemAdministrator() throws Exception {
        // Given
        UUID id = UUID.randomUUID();

        // When & Then
        mockMvc.perform(post(UNLOCK_URL, id).with(csrf()).header(ACCEPT_LANGUAGE, "en")
                .contentType(MediaType.APPLICATION_JSON).content(unlockBody())).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403)).andExpect(jsonPath("$.title").value("Authorization Failed"))
                .andExpect(
                        jsonPath("$.detail").value("Access denied. You do not have permission to perform this action."))
                .andExpect(jsonPath("$.instance").value("/v1/formulas/" + id + "/unlock"));

        verifyNoInteractions(formulaService);
    }

    @Test
    @WithMockUser(username = "sysadmin", roles = "SYSTEM_ADMINISTRATOR")
    @DisplayName("returns 200 and delegates to the service when the caller is a system administrator")
    void unlockComposition_returns200_when_callerSystemAdministrator() throws Exception {
        // Given
        UUID id = UUID.randomUUID();
        when(formulaService.unlockComposition(eq(id), any(UnlockFormulaCompositionRequest.class)))
                .thenReturn(formulaResponse(id));

        // When & Then
        mockMvc.perform(post(UNLOCK_URL, id).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(unlockBody()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.statusCode").value("DEVELOPMENT"));

        ArgumentCaptor<UnlockFormulaCompositionRequest> captor =
                ArgumentCaptor.forClass(UnlockFormulaCompositionRequest.class);
        verify(formulaService).unlockComposition(eq(id), captor.capture());
        assertThat(captor.getValue().reason()).isEqualTo(REASON);
    }

    @Test
    @DisplayName("returns 401 and never reaches the service when the caller is not authenticated")
    void unlockComposition_returns401_when_notAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(post(UNLOCK_URL, UUID.randomUUID()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(unlockBody())).andExpect(status().isUnauthorized());

        verifyNoInteractions(formulaService);
    }

    private String unlockBody() throws Exception {
        return objectMapper.writeValueAsString(new UnlockFormulaCompositionRequest(REASON));
    }

    private static FormulaResponse formulaResponse(UUID id) {
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of("UTC"));
        return new FormulaResponse(id, UUID.randomUUID(), "PRJ01.V01", "PRJ01.V01.01", null, "Hydrating cream",
                UUID.randomUUID(), "Lyon plant", UUID.randomUUID(), "Jane Doe", UUID.randomUUID(), "DEVELOPMENT",
                "Development", false, new BigDecimal("1000.00"), null, null, false, null, now, now, "sysadmin",
                "sysadmin");
    }
}
