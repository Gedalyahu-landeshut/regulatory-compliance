package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateSiteRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.SiteResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateSiteRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.SiteService;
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
 * Controller tests for SiteController.
 *
 * <p>
 * Tests REST endpoints with mocked service layer, authentication, validation, and error handling.
 *
 * @since 1.0
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("SiteController Tests")
class SiteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SiteService service;

    @Test
    @DisplayName("create returns 201 when authenticated as sysadmin")
    void create_returns201_when_authenticatedAsSysadmin() throws Exception {
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateSiteRequest("SITE001", "Main Warehouse");
        var response = new SiteResponse(UUID.randomUUID(), "SITE001", "Main Warehouse", true,
                ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(service.create(any(CreateSiteRequest.class))).thenReturn(response);

        mockMvc.perform(post("/v1/reference-data/shared/sites").headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isCreated())
                .andExpect(header().exists("Location")).andExpect(jsonPath("$.code").value("SITE001"))
                .andExpect(jsonPath("$.name").value("Main Warehouse"));

        verify(service).create(any(CreateSiteRequest.class));
    }

    @Test
    @DisplayName("create returns 401 when not authenticated")
    void create_returns401_when_notAuthenticated() throws Exception {
        var request = new CreateSiteRequest("SITE001", "Main Warehouse");

        mockMvc.perform(post("/v1/reference-data/shared/sites").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("create returns 409 when code already exists")
    void create_returns409_when_codeAlreadyExists() throws Exception {
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateSiteRequest("SITE001", "Main Warehouse");

        when(service.create(any(CreateSiteRequest.class)))
                .thenThrow(new DuplicateResourceException("exception.site.code.already.exists", "SITE001"));

        mockMvc.perform(post("/v1/reference-data/shared/sites").headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate Resource"));

        verify(service).create(any(CreateSiteRequest.class));
    }

    @Test
    @DisplayName("getById returns 200 when site exists and authenticated")
    void getById_returns200_when_siteExistsAndAuthenticated() throws Exception {
        UUID id = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        var response = new SiteResponse(id, "SITE001", "Main Warehouse", true, ZonedDateTime.now(ZoneId.of("UTC")),
                ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(service.getById(id)).thenReturn(response);

        mockMvc.perform(get("/v1/reference-data/shared/sites/{id}", id).headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString())).andExpect(jsonPath("$.code").value("SITE001"))
                .andExpect(jsonPath("$.name").value("Main Warehouse"));

        verify(service).getById(id);
    }

    @Test
    @DisplayName("getById returns 404 when site not found")
    void getById_returns404_when_siteNotFound() throws Exception {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        when(service.getById(id)).thenThrow(new ResourceNotFoundException("exception.site.not.found.by.id", id));

        mockMvc.perform(get("/v1/reference-data/shared/sites/{id}", id).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));

        verify(service).getById(id);
    }

    @Test
    @DisplayName("getAll returns 200 with paginated sites when authenticated")
    void getAll_returns200_when_sitesExist() throws Exception {
        HttpHeaders headers = authHelper.sysadminHeaders();
        var site = new SiteResponse(UUID.randomUUID(), "SITE001", "Main Warehouse", true,
                ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");
        Page<SiteResponse> page = new PageImpl<>(List.of(site), PageRequest.of(0, 20), 1);

        when(service.getAllFiltered(any(), any())).thenReturn(page);

        mockMvc.perform(get("/v1/reference-data/shared/sites").headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].code").value("SITE001"))
                .andExpect(jsonPath("$.content[0].name").value("Main Warehouse"));

        verify(service).getAllFiltered(any(), any());
    }

    @Test
    @DisplayName("update returns 200 when authenticated as sysadmin")
    void update_returns200_when_authenticatedAsSysadmin() throws Exception {
        UUID id = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request =
                new UpdateSiteRequest(Optional.of("SITE002"), Optional.of("Secondary Warehouse"), Optional.empty());
        var response = new SiteResponse(id, "SITE002", "Secondary Warehouse", true, ZonedDateTime.now(ZoneId.of("UTC")),
                ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(service.update(eq(id), any(UpdateSiteRequest.class))).thenReturn(response);

        mockMvc.perform(put("/v1/reference-data/shared/sites/{id}", id).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value("SITE002"))
                .andExpect(jsonPath("$.name").value("Secondary Warehouse"));

        verify(service).update(eq(id), any(UpdateSiteRequest.class));
    }

    @Test
    @DisplayName("delete returns 204 when site exists and authenticated")
    void delete_returns204_when_siteExists() throws Exception {
        UUID id = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();

        mockMvc.perform(delete("/v1/reference-data/shared/sites/{id}", id).headers(headers))
                .andExpect(status().isNoContent());

        verify(service).delete(id);
    }

    @Test
    @DisplayName("delete returns 404 when site not found")
    void delete_returns404_when_siteNotFound() throws Exception {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        doThrow(new ResourceNotFoundException("exception.site.not.found.by.id", id)).when(service).delete(id);

        mockMvc.perform(delete("/v1/reference-data/shared/sites/{id}", id).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));

        verify(service).delete(id);
    }
}
