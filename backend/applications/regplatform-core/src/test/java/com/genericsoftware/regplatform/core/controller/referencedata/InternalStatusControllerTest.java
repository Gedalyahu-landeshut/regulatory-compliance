package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateInternalStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.InternalStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateInternalStatusRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.InternalStatusService;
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

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.List;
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
 * Controller tests for InternalStatusController.
 *
 * <p>
 * Tests REST endpoints with mocked service layer, authentication, validation, and error handling.
 *
 * @since 1.0
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("InternalStatusController Tests")
class InternalStatusControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private InternalStatusService service;

    @Test
    @DisplayName("create returns 201 when authenticated as sysadmin")
    void create_returns201_when_authenticatedAsSysadmin() throws Exception {
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateInternalStatusRequest("STATUS001", "#FF0000");
        var response = new InternalStatusResponse(UUID.randomUUID(), "STATUS001", "#FF0000", true, false, false,
                ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(service.create(any(CreateInternalStatusRequest.class))).thenReturn(response);

        mockMvc.perform(post("/v1/reference-data/raw-materials/internal-statuses").headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.code").value("STATUS001")).andExpect(jsonPath("$.color").value("#FF0000"));

        verify(service).create(any(CreateInternalStatusRequest.class));
    }

    @Test
    @DisplayName("create returns 401 when not authenticated")
    void create_returns401_when_notAuthenticated() throws Exception {
        var request = new CreateInternalStatusRequest("STATUS001", "#FF0000");

        mockMvc.perform(post("/v1/reference-data/raw-materials/internal-statuses")
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("create returns 409 when code already exists")
    void create_returns409_when_codeAlreadyExists() throws Exception {
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateInternalStatusRequest("STATUS001", "#FF0000");

        when(service.create(any(CreateInternalStatusRequest.class))).thenThrow(
                new DuplicateResourceException("exception.internal.status.code.already.exists", "STATUS001"));

        mockMvc.perform(post("/v1/reference-data/raw-materials/internal-statuses").headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"));

        verify(service).create(any(CreateInternalStatusRequest.class));
    }

    @Test
    @DisplayName("getById returns 200 when internal status exists and authenticated")
    void getById_returns200_when_internalStatusExistsAndAuthenticated() throws Exception {
        UUID id = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        var response = new InternalStatusResponse(id, "STATUS001", "#FF0000", true, true, false,
                ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(service.getById(id)).thenReturn(response);

        mockMvc.perform(get("/v1/reference-data/raw-materials/internal-statuses/{id}", id).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.code").value("STATUS001")).andExpect(jsonPath("$.color").value("#FF0000"))
                .andExpect(jsonPath("$.usableInFormula").value(true))
                .andExpect(jsonPath("$.defaultForNewRawMaterial").value(false));

        verify(service).getById(id);
    }

    @Test
    @DisplayName("getById returns 404 when internal status not found")
    void getById_returns404_when_internalStatusNotFound() throws Exception {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        when(service.getById(id))
                .thenThrow(new ResourceNotFoundException("exception.internal.status.not.found.by.id", id));

        mockMvc.perform(get("/v1/reference-data/raw-materials/internal-statuses/{id}", id).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));

        verify(service).getById(id);
    }

    @Test
    @DisplayName("getAll returns 200 with paginated internal statuses when authenticated")
    void getAll_returns200_when_internalStatusesExist() throws Exception {
        HttpHeaders headers = authHelper.sysadminHeaders();
        var internalStatus = new InternalStatusResponse(UUID.randomUUID(), "STATUS001", "#FF0000", true, false, false,
                ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");
        Page<InternalStatusResponse> page = new PageImpl<>(List.of(internalStatus), PageRequest.of(0, 20), 1);

        when(service.getAllFiltered(any(), any())).thenReturn(page);

        mockMvc.perform(get("/v1/reference-data/raw-materials/internal-statuses").headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].code").value("STATUS001"))
                .andExpect(jsonPath("$.content[0].color").value("#FF0000"));

        verify(service).getAllFiltered(any(), any());
    }

    @Test
    @DisplayName("update returns 200 when authenticated as sysadmin")
    void update_returns200_when_authenticatedAsSysadmin() throws Exception {
        UUID id = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateInternalStatusRequest(Optional.of("STATUS002"), Optional.of("#00FF00"),
                Optional.empty(), Optional.of(true), Optional.of(true));
        var response = new InternalStatusResponse(id, "STATUS002", "#00FF00", true, true, true,
                ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(service.update(eq(id), any(UpdateInternalStatusRequest.class))).thenReturn(response);

        mockMvc.perform(put("/v1/reference-data/raw-materials/internal-statuses/{id}", id).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value("STATUS002"))
                .andExpect(jsonPath("$.color").value("#00FF00")).andExpect(jsonPath("$.usableInFormula").value(true))
                .andExpect(jsonPath("$.defaultForNewRawMaterial").value(true));

        verify(service).update(id, request);
    }

    @Test
    @DisplayName("update returns 400 when an inactive status is made the default for new raw materials")
    void update_returns400_when_inactiveStatusMadeDefault() throws Exception {
        UUID id = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateInternalStatusRequest(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.of(true));

        when(service.update(id, request))
                .thenThrow(new BusinessRuleException("exception.internal.status.default.must.be.active", "OBSOLETE"));

        mockMvc.perform(put("/v1/reference-data/raw-materials/internal-statuses/{id}", id).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.detail").value("Internal status 'OBSOLETE' is inactive, so it cannot be the "
                        + "default status for new raw materials. Make it active first."));

        verify(service).update(id, request);
    }

    @Test
    @DisplayName("delete returns 204 when internal status exists and authenticated")
    void delete_returns204_when_internalStatusExists() throws Exception {
        UUID id = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();

        mockMvc.perform(delete("/v1/reference-data/raw-materials/internal-statuses/{id}", id).headers(headers))
                .andExpect(status().isNoContent());

        verify(service).delete(id);
    }

    @Test
    @DisplayName("delete returns 404 when internal status not found")
    void delete_returns404_when_internalStatusNotFound() throws Exception {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        doThrow(new ResourceNotFoundException("exception.internal.status.not.found.by.id", id)).when(service)
                .delete(id);

        mockMvc.perform(delete("/v1/reference-data/raw-materials/internal-statuses/{id}", id).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));

        verify(service).delete(id);
    }
}
