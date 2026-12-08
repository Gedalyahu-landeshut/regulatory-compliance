package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialSupplierRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSupplierResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialSupplierRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawmaterialSupplierService;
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
 * Controller tests for RawmaterialSupplierController.
 *
 * <p>
 * Tests REST endpoints with mocked service layer, authentication, validation, and error handling.
 *
 * @since 3.1.1
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("RawmaterialSupplierController Tests")
class RawmaterialSupplierControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RawmaterialSupplierService service;

    @Test
    @DisplayName("create returns 201 when authenticated as sysadmin")
    void create_returns201_when_authenticatedAsSysadmin() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        UUID supplierId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateRawmaterialSupplierRequest(rawmaterialId, supplierId);
        var response = new RawmaterialSupplierResponse(UUID.randomUUID(), rawmaterialId, supplierId, "SUP001",
                "Test Supplier", ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin",
                "sysadmin");

        when(service.create(any(CreateRawmaterialSupplierRequest.class))).thenReturn(response);

        mockMvc.perform(post("/v1/raw-materials/{rawmaterialId}/supplier", rawmaterialId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.rawmaterialId").value(rawmaterialId.toString()))
                .andExpect(jsonPath("$.supplierId").value(supplierId.toString()))
                .andExpect(jsonPath("$.supplierCode").value("SUP001"))
                .andExpect(jsonPath("$.supplierName").value("Test Supplier"));

        verify(service).create(any(CreateRawmaterialSupplierRequest.class));
    }

    @Test
    @DisplayName("create returns 401 when not authenticated")
    void create_returns401_when_notAuthenticated() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        var request = new CreateRawmaterialSupplierRequest(rawmaterialId, UUID.randomUUID());

        mockMvc.perform(post("/v1/raw-materials/{rawmaterialId}/supplier", rawmaterialId)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("create returns 409 when rawmaterial already has supplier")
    void create_returns409_when_rawmaterialAlreadyHasSupplier() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        UUID supplierId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateRawmaterialSupplierRequest(rawmaterialId, supplierId);

        when(service.create(any(CreateRawmaterialSupplierRequest.class))).thenThrow(
                new DuplicateResourceException("exception.rawmaterial.supplier.already.exists", rawmaterialId));

        mockMvc.perform(post("/v1/raw-materials/{rawmaterialId}/supplier", rawmaterialId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"));

        verify(service).create(any(CreateRawmaterialSupplierRequest.class));
    }

    @Test
    @DisplayName("getByRawmaterialId returns 200 when supplier exists for rawmaterial")
    void getByRawmaterialId_returns200_when_supplierExists() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        UUID supplierId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        var response = new RawmaterialSupplierResponse(UUID.randomUUID(), rawmaterialId, supplierId, "SUP001",
                "Test Supplier", ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin",
                "sysadmin");

        when(service.getByRawmaterialId(rawmaterialId)).thenReturn(response);

        mockMvc.perform(get("/v1/raw-materials/{rawmaterialId}/supplier", rawmaterialId).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.rawmaterialId").value(rawmaterialId.toString()))
                .andExpect(jsonPath("$.supplierId").value(supplierId.toString()))
                .andExpect(jsonPath("$.supplierCode").value("SUP001"))
                .andExpect(jsonPath("$.supplierName").value("Test Supplier"));

        verify(service).getByRawmaterialId(rawmaterialId);
    }

    @Test
    @DisplayName("getByRawmaterialId returns 404 when supplier not found for rawmaterial")
    void getByRawmaterialId_returns404_when_supplierNotFound() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        when(service.getByRawmaterialId(rawmaterialId)).thenThrow(new ResourceNotFoundException(
                "exception.rawmaterial.supplier.not.found.by.rawmaterial.id", rawmaterialId));

        mockMvc.perform(get("/v1/raw-materials/{rawmaterialId}/supplier", rawmaterialId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));

        verify(service).getByRawmaterialId(rawmaterialId);
    }

    @Test
    @DisplayName("update returns 200 when authenticated as sysadmin")
    void update_returns200_when_authenticatedAsSysadmin() throws Exception {
        UUID supplierId = UUID.randomUUID();
        UUID rawmaterialId = UUID.randomUUID();
        UUID newSupplierId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateRawmaterialSupplierRequest(Optional.of(newSupplierId));
        var response = new RawmaterialSupplierResponse(supplierId, rawmaterialId, newSupplierId, "SUP002",
                "Updated Supplier", ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")),
                "sysadmin", "sysadmin");

        when(service.update(eq(supplierId), any(UpdateRawmaterialSupplierRequest.class))).thenReturn(response);

        mockMvc.perform(put("/v1/raw-materials/{rawmaterialId}/supplier/{supplierId}", rawmaterialId, supplierId)
                .headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isOk())
                .andExpect(jsonPath("$.supplierId").value(newSupplierId.toString()));

        verify(service).update(eq(supplierId), any(UpdateRawmaterialSupplierRequest.class));
    }

    @Test
    @DisplayName("delete returns 204 when association exists and authenticated")
    void delete_returns204_when_associationExists() throws Exception {
        UUID supplierId = UUID.randomUUID();
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();

        mockMvc.perform(delete("/v1/raw-materials/{rawmaterialId}/supplier/{supplierId}", rawmaterialId, supplierId)
                .headers(headers)).andExpect(status().isNoContent());

        verify(service).delete(supplierId);
    }

    @Test
    @DisplayName("delete returns 404 when association not found")
    void delete_returns404_when_associationNotFound() throws Exception {
        UUID supplierId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        doThrow(new ResourceNotFoundException("exception.rawmaterial.supplier.not.found.by.id", supplierId))
                .when(service).delete(supplierId);

        mockMvc.perform(delete("/v1/raw-materials/{rawmaterialId}/supplier/{supplierId}", rawmaterialId, supplierId)
                .headers(headers)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));

        verify(service).delete(supplierId);
    }
}
