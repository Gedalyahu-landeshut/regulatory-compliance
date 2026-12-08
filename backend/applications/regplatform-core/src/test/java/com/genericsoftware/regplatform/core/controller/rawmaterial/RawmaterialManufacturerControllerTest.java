package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialManufacturerRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialManufacturerResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialManufacturerRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawmaterialManufacturerService;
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
 * Controller tests for RawmaterialManufacturerController.
 *
 * <p>
 * Tests REST endpoints with mocked service layer, authentication, validation, and error handling.
 *
 * @since 3.1.1
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("RawmaterialManufacturerController Tests")
class RawmaterialManufacturerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RawmaterialManufacturerService service;

    private RawmaterialManufacturerResponse buildResponse(UUID id, UUID rawmaterialId, UUID companyId, UUID siteId) {
        return new RawmaterialManufacturerResponse(id, rawmaterialId, companyId, "Acme Corp", siteId, "Paris Plant",
                ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");
    }

    // ==================== POST (create) ====================

    @Test
    @DisplayName("create returns 201 with Location header when authenticated as sysadmin")
    void create_returns201_when_authenticatedAsSysadmin() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        UUID companyId = UUID.randomUUID();
        UUID siteId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        var request = new CreateRawmaterialManufacturerRequest(rawmaterialId, companyId, siteId);
        var response = buildResponse(assignmentId, rawmaterialId, companyId, siteId);

        when(service.create(any(CreateRawmaterialManufacturerRequest.class))).thenReturn(response);

        mockMvc.perform(post("/v1/raw-materials/{rawmaterialId}/manufacturer", rawmaterialId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(assignmentId.toString()))
                .andExpect(jsonPath("$.rawmaterialId").value(rawmaterialId.toString()))
                .andExpect(jsonPath("$.manufacturerCompanyId").value(companyId.toString()))
                .andExpect(jsonPath("$.manufacturerSiteId").value(siteId.toString()))
                .andExpect(jsonPath("$.manufacturerCompanyName").value("Acme Corp"));

        verify(service).create(any(CreateRawmaterialManufacturerRequest.class));
    }

    @Test
    @DisplayName("create returns 401 when not authenticated")
    void create_returns401_when_notAuthenticated() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        var request = new CreateRawmaterialManufacturerRequest(rawmaterialId, UUID.randomUUID(), null);

        mockMvc.perform(post("/v1/raw-materials/{rawmaterialId}/manufacturer", rawmaterialId)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("create returns 409 when raw material already has a manufacturer")
    void create_returns409_when_manufacturerAlreadyExists() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        var request = new CreateRawmaterialManufacturerRequest(rawmaterialId, UUID.randomUUID(), null);

        when(service.create(any(CreateRawmaterialManufacturerRequest.class))).thenThrow(
                new DuplicateResourceException("exception.rawmaterial.manufacturer.already.exists", rawmaterialId));

        mockMvc.perform(post("/v1/raw-materials/{rawmaterialId}/manufacturer", rawmaterialId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"));

        verify(service).create(any(CreateRawmaterialManufacturerRequest.class));
    }

    // ==================== GET ====================

    @Test
    @DisplayName("getByRawmaterialId returns 200 with manufacturer assignment when authenticated")
    void getByRawmaterialId_returns200_when_assignmentExistsAndAuthenticated() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        UUID companyId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();

        var response = buildResponse(assignmentId, rawmaterialId, companyId, null);
        when(service.getByRawmaterialId(rawmaterialId)).thenReturn(response);

        mockMvc.perform(get("/v1/raw-materials/{rawmaterialId}/manufacturer", rawmaterialId).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(assignmentId.toString()))
                .andExpect(jsonPath("$.rawmaterialId").value(rawmaterialId.toString()))
                .andExpect(jsonPath("$.manufacturerCompanyId").value(companyId.toString()))
                .andExpect(jsonPath("$.manufacturerCompanyName").value("Acme Corp"));

        verify(service).getByRawmaterialId(rawmaterialId);
    }

    @Test
    @DisplayName("getByRawmaterialId returns 404 when no manufacturer is assigned")
    void getByRawmaterialId_returns404_when_noAssignmentFound() throws Exception {
        UUID rawmaterialId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        when(service.getByRawmaterialId(rawmaterialId)).thenThrow(
                new ResourceNotFoundException("exception.rawmaterial.manufacturer.not.found", rawmaterialId));

        mockMvc.perform(get("/v1/raw-materials/{rawmaterialId}/manufacturer", rawmaterialId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));

        verify(service).getByRawmaterialId(rawmaterialId);
    }

    @Test
    @DisplayName("getByRawmaterialId returns 401 when not authenticated")
    void getByRawmaterialId_returns401_when_notAuthenticated() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();

        mockMvc.perform(get("/v1/raw-materials/{rawmaterialId}/manufacturer", rawmaterialId))
                .andExpect(status().isUnauthorized());
    }

    // ==================== PUT (update) ====================

    @Test
    @DisplayName("update returns 200 with updated assignment when authenticated as sysadmin")
    void update_returns200_when_authenticatedAsSysadmin() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        UUID newCompanyId = UUID.randomUUID();
        UUID newSiteId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        var request = new UpdateRawmaterialManufacturerRequest(Optional.of(newCompanyId), Optional.of(newSiteId));
        var response = buildResponse(assignmentId, rawmaterialId, newCompanyId, newSiteId);

        when(service.update(eq(rawmaterialId), any(UpdateRawmaterialManufacturerRequest.class))).thenReturn(response);

        mockMvc.perform(put("/v1/raw-materials/{rawmaterialId}/manufacturer", rawmaterialId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.manufacturerCompanyId").value(newCompanyId.toString()))
                .andExpect(jsonPath("$.manufacturerSiteId").value(newSiteId.toString()));

        verify(service).update(eq(rawmaterialId), any(UpdateRawmaterialManufacturerRequest.class));
    }

    @Test
    @DisplayName("update returns 404 when no manufacturer is assigned")
    void update_returns404_when_noAssignmentFound() throws Exception {
        UUID rawmaterialId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        var request = new UpdateRawmaterialManufacturerRequest(Optional.of(UUID.randomUUID()), Optional.empty());

        when(service.update(eq(rawmaterialId), any(UpdateRawmaterialManufacturerRequest.class))).thenThrow(
                new ResourceNotFoundException("exception.rawmaterial.manufacturer.not.found", rawmaterialId));

        mockMvc.perform(put("/v1/raw-materials/{rawmaterialId}/manufacturer", rawmaterialId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));

        verify(service).update(eq(rawmaterialId), any(UpdateRawmaterialManufacturerRequest.class));
    }

    // ==================== DELETE ====================

    @Test
    @DisplayName("delete returns 204 when manufacturer assignment exists and authenticated")
    void delete_returns204_when_assignmentExists() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();

        mockMvc.perform(delete("/v1/raw-materials/{rawmaterialId}/manufacturer", rawmaterialId).headers(headers))
                .andExpect(status().isNoContent());

        verify(service).delete(rawmaterialId);
    }

    @Test
    @DisplayName("delete returns 404 when no manufacturer is assigned")
    void delete_returns404_when_noAssignmentFound() throws Exception {
        UUID rawmaterialId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        doThrow(new ResourceNotFoundException("exception.rawmaterial.manufacturer.not.found", rawmaterialId))
                .when(service).delete(rawmaterialId);

        mockMvc.perform(delete("/v1/raw-materials/{rawmaterialId}/manufacturer", rawmaterialId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));

        verify(service).delete(rawmaterialId);
    }

    @Test
    @DisplayName("delete returns 401 when not authenticated")
    void delete_returns401_when_notAuthenticated() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();

        mockMvc.perform(delete("/v1/raw-materials/{rawmaterialId}/manufacturer", rawmaterialId))
                .andExpect(status().isUnauthorized());
    }
}
