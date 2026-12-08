package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ConcentrationUnit;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.CreateImpurityCompositionRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.ImpurityCompositionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.UpdateImpurityCompositionRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.service.rawmaterial.ImpurityCompositionService;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller tests for ImpurityCompositionController with mocked service layer.
 *
 * <p>
 * Tests focus on HTTP request/response mapping, authentication, validation, and error handling. Service layer business
 * logic is mocked to isolate controller behavior.
 *
 * @since 1.0
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("ImpurityCompositionController Tests")
class ImpurityCompositionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ImpurityCompositionService impurityCompositionService;

    private static final UUID RAW_MATERIAL_ID = UUID.randomUUID();
    private static final UUID COMPOSITION_ID = UUID.randomUUID();
    private static final UUID IMPURITY_ID = UUID.randomUUID();
    private static final UUID IMPURITY_COMPOSITION_ID = UUID.randomUUID();

    private ImpurityCompositionResponse createTestResponse(UUID id) {
        return new ImpurityCompositionResponse(id, IMPURITY_ID, "Lead", List.of("7439-92-1"), new BigDecimal("10.5"),
                new BigDecimal("50.75"), ConcentrationUnit.PPM, "Test impurity", List.of("SVHC", "P65"), "sysadmin",
                ZonedDateTime.now(), "sysadmin", ZonedDateTime.now());
    }

    @Test
    @DisplayName("Add impurity returns 201 when authenticated as sysadmin")
    void addImpurity_returns201_when_authenticatedAsSysadmin() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateImpurityCompositionRequest(IMPURITY_ID, new BigDecimal("10.5"), new BigDecimal("50.75"),
                ConcentrationUnit.PPM, "Test impurity");
        var response = createTestResponse(IMPURITY_COMPOSITION_ID);

        when(impurityCompositionService.addImpurityToComposition(eq(COMPOSITION_ID),
                any(CreateImpurityCompositionRequest.class), anyString())).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities",
                RAW_MATERIAL_ID, COMPOSITION_ID).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(IMPURITY_COMPOSITION_ID.toString()))
                .andExpect(jsonPath("$.impurityName").value("Lead"))
                .andExpect(jsonPath("$.minConcentration").value(10.5))
                .andExpect(jsonPath("$.maxConcentration").value(50.75))
                .andExpect(jsonPath("$.concentrationUnit").value("PPM"));

        verify(impurityCompositionService).addImpurityToComposition(eq(COMPOSITION_ID),
                any(CreateImpurityCompositionRequest.class), anyString());
    }

    @Test
    @DisplayName("Add impurity returns 401 when not authenticated")
    void addImpurity_returns401_when_notAuthenticated() throws Exception {
        // Given
        var request = new CreateImpurityCompositionRequest(IMPURITY_ID, new BigDecimal("10.5"), new BigDecimal("50.75"),
                ConcentrationUnit.PPM, null);

        // When & Then
        mockMvc.perform(post("/v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities",
                RAW_MATERIAL_ID, COMPOSITION_ID).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Add impurity returns 404 when composition not found")
    void addImpurity_returns404_when_compositionNotFound() throws Exception {
        // Given
        UUID notFoundCompositionId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateImpurityCompositionRequest(IMPURITY_ID, new BigDecimal("10.5"), new BigDecimal("50.75"),
                ConcentrationUnit.PPM, null);

        when(impurityCompositionService.addImpurityToComposition(eq(notFoundCompositionId),
                any(CreateImpurityCompositionRequest.class), anyString()))
                .thenThrow(new ResourceNotFoundException("exception.raw.material.composition.not.found.by.id",
                        notFoundCompositionId));

        // When & Then
        mockMvc.perform(post("/v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities",
                RAW_MATERIAL_ID, notFoundCompositionId).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));

        verify(impurityCompositionService).addImpurityToComposition(eq(notFoundCompositionId),
                any(CreateImpurityCompositionRequest.class), anyString());
    }

    @Test
    @DisplayName("Add impurity returns 409 when duplicate impurity in composition")
    void addImpurity_returns409_when_duplicateInComposition() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateImpurityCompositionRequest(IMPURITY_ID, new BigDecimal("10.5"), new BigDecimal("50.75"),
                ConcentrationUnit.PPM, null);

        when(impurityCompositionService.addImpurityToComposition(eq(COMPOSITION_ID),
                any(CreateImpurityCompositionRequest.class), anyString()))
                .thenThrow(new DuplicateResourceException("exception.impurity.composition.duplicate", "Lead"));

        // When & Then
        mockMvc.perform(post("/v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities",
                RAW_MATERIAL_ID, COMPOSITION_ID).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate Resource"));

        verify(impurityCompositionService).addImpurityToComposition(eq(COMPOSITION_ID),
                any(CreateImpurityCompositionRequest.class), anyString());
    }

    @Test
    @DisplayName("Get impurities returns 200 with paginated list when authenticated")
    void getImpurities_returns200_when_authenticatedAsSysadmin() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        ImpurityCompositionResponse response = createTestResponse(IMPURITY_COMPOSITION_ID);
        Page<ImpurityCompositionResponse> page = new PageImpl<>(List.of(response), PageRequest.of(0, 20), 1);

        when(impurityCompositionService.getImpuritiesByComposition(eq(COMPOSITION_ID), any())).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities",
                RAW_MATERIAL_ID, COMPOSITION_ID).headers(headers).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].impurityName").value("Lead"))
                .andExpect(jsonPath("$.page.totalElements").value(1));

        verify(impurityCompositionService).getImpuritiesByComposition(eq(COMPOSITION_ID), any());
    }

    @Test
    @DisplayName("Get single impurity returns 200 when found")
    void getImpurity_returns200_when_found() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        ImpurityCompositionResponse response = createTestResponse(IMPURITY_COMPOSITION_ID);

        when(impurityCompositionService.getImpurityCompositionById(eq(IMPURITY_COMPOSITION_ID))).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities/{id}",
                RAW_MATERIAL_ID, COMPOSITION_ID, IMPURITY_COMPOSITION_ID).headers(headers)
                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(IMPURITY_COMPOSITION_ID.toString()))
                .andExpect(jsonPath("$.impurityName").value("Lead"));

        verify(impurityCompositionService).getImpurityCompositionById(IMPURITY_COMPOSITION_ID);
    }

    @Test
    @DisplayName("Get single impurity returns 404 when not found")
    void getImpurity_returns404_when_notFound() throws Exception {
        // Given
        UUID notFoundId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        when(impurityCompositionService.getImpurityCompositionById(eq(notFoundId)))
                .thenThrow(new ResourceNotFoundException("exception.impurity.composition.not.found.by.id", notFoundId));

        // When & Then
        mockMvc.perform(get("/v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities/{id}",
                RAW_MATERIAL_ID, COMPOSITION_ID, notFoundId).headers(headers).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));

        verify(impurityCompositionService).getImpurityCompositionById(notFoundId);
    }

    @Test
    @DisplayName("Update impurity returns 200 when successful")
    void updateImpurity_returns200_when_successful() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateImpurityCompositionRequest(Optional.of(new BigDecimal("20.0")),
                Optional.of(new BigDecimal("60.0")), Optional.of(ConcentrationUnit.PPB),
                Optional.of("Updated comment"));
        ImpurityCompositionResponse response = new ImpurityCompositionResponse(IMPURITY_COMPOSITION_ID, IMPURITY_ID,
                "Lead", List.of("7439-92-1"), new BigDecimal("20.0"), new BigDecimal("60.0"), ConcentrationUnit.PPB,
                "Updated comment", List.of("SVHC"), "sysadmin", ZonedDateTime.now(), "sysadmin", ZonedDateTime.now());

        when(impurityCompositionService.updateImpurityComposition(eq(IMPURITY_COMPOSITION_ID),
                any(UpdateImpurityCompositionRequest.class), anyString())).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities/{id}",
                RAW_MATERIAL_ID, COMPOSITION_ID, IMPURITY_COMPOSITION_ID).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.minConcentration").value(20.0))
                .andExpect(jsonPath("$.maxConcentration").value(60.0))
                .andExpect(jsonPath("$.concentrationUnit").value("PPB"));

        verify(impurityCompositionService).updateImpurityComposition(eq(IMPURITY_COMPOSITION_ID),
                any(UpdateImpurityCompositionRequest.class), anyString());
    }

    @Test
    @DisplayName("Update impurity returns 404 when not found")
    void updateImpurity_returns404_when_notFound() throws Exception {
        // Given
        UUID notFoundId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateImpurityCompositionRequest(Optional.of(new BigDecimal("20.0")), Optional.empty(),
                Optional.empty(), Optional.empty());

        when(impurityCompositionService.updateImpurityComposition(eq(notFoundId),
                any(UpdateImpurityCompositionRequest.class), anyString()))
                .thenThrow(new ResourceNotFoundException("exception.impurity.composition.not.found.by.id", notFoundId));

        // When & Then
        mockMvc.perform(put("/v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities/{id}",
                RAW_MATERIAL_ID, COMPOSITION_ID, notFoundId).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));

        verify(impurityCompositionService).updateImpurityComposition(eq(notFoundId),
                any(UpdateImpurityCompositionRequest.class), anyString());
    }

    @Test
    @DisplayName("Delete impurity returns 204 when successful")
    void deleteImpurity_returns204_when_successful() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        doNothing().when(impurityCompositionService).deleteImpurityComposition(eq(IMPURITY_COMPOSITION_ID));

        // When & Then
        mockMvc.perform(delete("/v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities/{id}",
                RAW_MATERIAL_ID, COMPOSITION_ID, IMPURITY_COMPOSITION_ID).headers(headers)
                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().isNoContent());

        verify(impurityCompositionService).deleteImpurityComposition(IMPURITY_COMPOSITION_ID);
    }

    @Test
    @DisplayName("Delete impurity returns 404 when not found")
    void deleteImpurity_returns404_when_notFound() throws Exception {
        // Given
        UUID notFoundId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        doThrow(new ResourceNotFoundException("exception.impurity.composition.not.found.by.id", notFoundId))
                .when(impurityCompositionService).deleteImpurityComposition(eq(notFoundId));

        // When & Then
        mockMvc.perform(delete("/v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities/{id}",
                RAW_MATERIAL_ID, COMPOSITION_ID, notFoundId).headers(headers).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));

        verify(impurityCompositionService).deleteImpurityComposition(notFoundId);
    }
}
