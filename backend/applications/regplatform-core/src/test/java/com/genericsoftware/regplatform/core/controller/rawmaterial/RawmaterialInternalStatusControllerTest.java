package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialInternalStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialInternalStatusResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialInternalStatusRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawmaterialInternalStatusService;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller tests for RawmaterialInternalStatusController.
 *
 * <p>
 * Tests REST endpoints with mocked service layer, authentication, validation, and error handling.
 *
 * @since 1.0
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("RawmaterialInternalStatusController Tests")
class RawmaterialInternalStatusControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RawmaterialInternalStatusService service;

    @Test
    @DisplayName("create returns 201 when authenticated as sysadmin")
    void create_returns201_when_authenticatedAsSysadmin() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        UUID internalStatusId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateRawmaterialInternalStatusRequest(rawmaterialId, internalStatusId);
        var response = new RawmaterialInternalStatusResponse(UUID.randomUUID(), rawmaterialId, internalStatusId,
                "STATUS001", "#00FF00", ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")),
                "sysadmin", "sysadmin");

        when(service.create(any(CreateRawmaterialInternalStatusRequest.class))).thenReturn(response);

        mockMvc.perform(post("/v1/raw-materials/{rawmaterialId}/internal-status", rawmaterialId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.rawmaterialId").value(rawmaterialId.toString()))
                .andExpect(jsonPath("$.internalStatusId").value(internalStatusId.toString()))
                .andExpect(jsonPath("$.internalStatusCode").value("STATUS001"))
                .andExpect(jsonPath("$.internalStatusColor").value("#00FF00"));

        verify(service).create(any(CreateRawmaterialInternalStatusRequest.class));
    }

    @Test
    @DisplayName("create returns 401 when not authenticated")
    void create_returns401_when_notAuthenticated() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        var request = new CreateRawmaterialInternalStatusRequest(rawmaterialId, UUID.randomUUID());

        mockMvc.perform(post("/v1/raw-materials/{rawmaterialId}/internal-status", rawmaterialId)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("create returns 409 when rawmaterial already has internal status")
    void create_returns409_when_rawmaterialAlreadyHasInternalStatus() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        UUID internalStatusId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateRawmaterialInternalStatusRequest(rawmaterialId, internalStatusId);

        when(service.create(any(CreateRawmaterialInternalStatusRequest.class))).thenThrow(
                new DuplicateResourceException("exception.rawmaterial.internal.status.already.exists", rawmaterialId));

        mockMvc.perform(post("/v1/raw-materials/{rawmaterialId}/internal-status", rawmaterialId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"));

        verify(service).create(any(CreateRawmaterialInternalStatusRequest.class));
    }

    @Test
    @DisplayName("update returns 200 when authenticated as sysadmin")
    void update_returns200_when_authenticatedAsSysadmin() throws Exception {
        UUID internalStatusId = UUID.randomUUID();
        UUID rawmaterialId = UUID.randomUUID();
        UUID newInternalStatusId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateRawmaterialInternalStatusRequest(Optional.of(newInternalStatusId));
        var response = new RawmaterialInternalStatusResponse(internalStatusId, rawmaterialId, newInternalStatusId,
                "STATUS002", "#FF0000", ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")),
                "sysadmin", "sysadmin");

        when(service.update(eq(internalStatusId), any(UpdateRawmaterialInternalStatusRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/v1/raw-materials/{rawmaterialId}/internal-status/{internalStatusId}", rawmaterialId,
                internalStatusId).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isOk())
                .andExpect(jsonPath("$.internalStatusId").value(newInternalStatusId.toString()));

        verify(service).update(eq(internalStatusId), any(UpdateRawmaterialInternalStatusRequest.class));
    }

    @Test
    @DisplayName("getByRawmaterialId returns 200 when internal status exists for rawmaterial")
    void getByRawmaterialId_returns200_when_internalStatusExists() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        UUID internalStatusId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        var response = new RawmaterialInternalStatusResponse(UUID.randomUUID(), rawmaterialId, internalStatusId,
                "STATUS001", "#00FF00", ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")),
                "sysadmin", "sysadmin");

        when(service.getByRawmaterialId(rawmaterialId)).thenReturn(response);

        mockMvc.perform(get("/v1/raw-materials/{rawmaterialId}/internal-status", rawmaterialId).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.rawmaterialId").value(rawmaterialId.toString()))
                .andExpect(jsonPath("$.internalStatusId").value(internalStatusId.toString()))
                .andExpect(jsonPath("$.internalStatusCode").value("STATUS001"))
                .andExpect(jsonPath("$.internalStatusColor").value("#00FF00"));

        verify(service).getByRawmaterialId(rawmaterialId);
    }

    @Test
    @DisplayName("getByRawmaterialId returns 404 when internal status not found for rawmaterial")
    void getByRawmaterialId_returns404_when_internalStatusNotFound() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        when(service.getByRawmaterialId(rawmaterialId)).thenThrow(new ResourceNotFoundException(
                "exception.rawmaterial.internal.status.not.found.by.rawmaterial.id", rawmaterialId));

        mockMvc.perform(get("/v1/raw-materials/{rawmaterialId}/internal-status", rawmaterialId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));

        verify(service).getByRawmaterialId(rawmaterialId);
    }

    @Test
    @DisplayName("delete returns 204 when association exists and authenticated")
    void delete_returns204_when_associationExists() throws Exception {
        UUID internalStatusId = UUID.randomUUID();
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();

        mockMvc.perform(delete("/v1/raw-materials/{rawmaterialId}/internal-status/{internalStatusId}", rawmaterialId,
                internalStatusId).headers(headers)).andExpect(status().isNoContent());

        verify(service).delete(internalStatusId);
    }

    @Test
    @DisplayName("delete returns 404 when association not found")
    void delete_returns404_when_associationNotFound() throws Exception {
        UUID internalStatusId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        doThrow(new ResourceNotFoundException("exception.rawmaterial.internal.status.not.found.by.id",
                internalStatusId)).when(service).delete(internalStatusId);

        mockMvc.perform(delete("/v1/raw-materials/{rawmaterialId}/internal-status/{internalStatusId}", rawmaterialId,
                internalStatusId).headers(headers)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));

        verify(service).delete(internalStatusId);
    }
}
