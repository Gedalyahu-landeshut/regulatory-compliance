package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateSupplierRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.SupplierResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateSupplierRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.SupplierService;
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
 * Controller tests for SupplierController.
 *
 * <p>
 * Tests REST endpoints with mocked service layer, authentication, validation, and error handling.
 *
 * @since 3.1.1
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("SupplierController Tests")
class SupplierControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SupplierService service;

    // ==================== Create Tests ====================

    @Test
    @DisplayName("create returns 201 when authenticated as sysadmin")
    void create_returns201_when_authenticatedAsSysadmin() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateSupplierRequest("SUP001", "Acme Chemicals");
        var response = new SupplierResponse(UUID.randomUUID(), "SUP001", "Acme Chemicals",
                ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(service.create(any(CreateSupplierRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/v1/reference-data/raw-materials/suppliers").headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.code").value("SUP001")).andExpect(jsonPath("$.name").value("Acme Chemicals"));

        verify(service).create(any(CreateSupplierRequest.class));
    }

    @Test
    @DisplayName("create returns 401 when not authenticated")
    void create_returns401_when_notAuthenticated() throws Exception {
        // Given
        var request = new CreateSupplierRequest("SUP001", "Acme Chemicals");

        // When & Then
        mockMvc.perform(post("/v1/reference-data/raw-materials/suppliers").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("create returns 409 when code already exists")
    void create_returns409_when_codeAlreadyExists() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateSupplierRequest("SUP001", "Acme Chemicals");

        when(service.create(any(CreateSupplierRequest.class)))
                .thenThrow(new DuplicateResourceException("exception.supplier.code.already.exists", "SUP001"));

        // When & Then
        mockMvc.perform(post("/v1/reference-data/raw-materials/suppliers").headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"));

        verify(service).create(any(CreateSupplierRequest.class));
    }

    @Test
    @DisplayName("create returns 400 when validation fails")
    void create_returns400_when_validationFails() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateSupplierRequest("", "Acme Chemicals");

        // When & Then
        mockMvc.perform(post("/v1/reference-data/raw-materials/suppliers").headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    // ==================== Get By ID Tests ====================

    @Test
    @DisplayName("getById returns 200 when supplier exists and authenticated")
    void getById_returns200_when_supplierExistsAndAuthenticated() throws Exception {
        // Given
        UUID id = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        var response = new SupplierResponse(id, "SUP001", "Acme Chemicals", ZonedDateTime.now(ZoneId.of("UTC")),
                ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(service.getById(id)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/v1/reference-data/raw-materials/suppliers/{id}", id).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.code").value("SUP001")).andExpect(jsonPath("$.name").value("Acme Chemicals"));

        verify(service).getById(id);
    }

    @Test
    @DisplayName("getById returns 404 when supplier not found")
    void getById_returns404_when_supplierNotFound() throws Exception {
        // Given
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        when(service.getById(id)).thenThrow(new ResourceNotFoundException("exception.supplier.not.found.by.id", id));

        // When & Then
        mockMvc.perform(get("/v1/reference-data/raw-materials/suppliers/{id}", id).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));

        verify(service).getById(id);
    }

    @Test
    @DisplayName("getById returns 401 when not authenticated")
    void getById_returns401_when_notAuthenticated() throws Exception {
        // Given
        UUID id = UUID.randomUUID();

        // When & Then
        mockMvc.perform(get("/v1/reference-data/raw-materials/suppliers/{id}", id))
                .andExpect(status().isUnauthorized());
    }

    // ==================== Get All Tests ====================

    @Test
    @DisplayName("getAll returns 200 with paginated suppliers when authenticated")
    void getAll_returns200_when_suppliersExist() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        var supplier = new SupplierResponse(UUID.randomUUID(), "SUP001", "Acme Chemicals",
                ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");
        Page<SupplierResponse> page = new PageImpl<>(List.of(supplier), PageRequest.of(0, 20), 1);

        when(service.getAll(any())).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/v1/reference-data/raw-materials/suppliers").headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].code").value("SUP001"))
                .andExpect(jsonPath("$.content[0].name").value("Acme Chemicals"));

        verify(service).getAll(any());
    }

    @Test
    @DisplayName("getAll returns 401 when not authenticated")
    void getAll_returns401_when_notAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(get("/v1/reference-data/raw-materials/suppliers")).andExpect(status().isUnauthorized());
    }

    // ==================== Update Tests ====================

    @Test
    @DisplayName("update returns 200 when authenticated as sysadmin")
    void update_returns200_when_authenticatedAsSysadmin() throws Exception {
        // Given
        UUID id = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateSupplierRequest(Optional.of("SUP002"), Optional.of("Beta Chemicals"));
        var response = new SupplierResponse(id, "SUP002", "Beta Chemicals", ZonedDateTime.now(ZoneId.of("UTC")),
                ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(service.update(eq(id), any(UpdateSupplierRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/v1/reference-data/raw-materials/suppliers/{id}", id).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value("SUP002"))
                .andExpect(jsonPath("$.name").value("Beta Chemicals"));

        verify(service).update(eq(id), any(UpdateSupplierRequest.class));
    }

    @Test
    @DisplayName("update returns 404 when supplier not found")
    void update_returns404_when_supplierNotFound() throws Exception {
        // Given
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateSupplierRequest(Optional.of("SUP002"), Optional.empty());

        when(service.update(eq(id), any(UpdateSupplierRequest.class)))
                .thenThrow(new ResourceNotFoundException("exception.supplier.not.found.by.id", id));

        // When & Then
        mockMvc.perform(put("/v1/reference-data/raw-materials/suppliers/{id}", id).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));

        verify(service).update(eq(id), any(UpdateSupplierRequest.class));
    }

    // ==================== Delete Tests ====================

    @Test
    @DisplayName("delete returns 204 when supplier exists and authenticated")
    void delete_returns204_when_supplierExists() throws Exception {
        // Given
        UUID id = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(delete("/v1/reference-data/raw-materials/suppliers/{id}", id).headers(headers))
                .andExpect(status().isNoContent());

        verify(service).delete(id);
    }

    @Test
    @DisplayName("delete returns 404 when supplier not found")
    void delete_returns404_when_supplierNotFound() throws Exception {
        // Given
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        doThrow(new ResourceNotFoundException("exception.supplier.not.found.by.id", id)).when(service).delete(id);

        // When & Then
        mockMvc.perform(delete("/v1/reference-data/raw-materials/suppliers/{id}", id).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));

        verify(service).delete(id);
    }

    @Test
    @DisplayName("delete returns 401 when not authenticated")
    void delete_returns401_when_notAuthenticated() throws Exception {
        // Given
        UUID id = UUID.randomUUID();

        // When & Then
        mockMvc.perform(delete("/v1/reference-data/raw-materials/suppliers/{id}", id))
                .andExpect(status().isUnauthorized());
    }
}
