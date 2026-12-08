package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUseCategory;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceApplicationAndUseRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceApplicationAndUseResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceApplicationAndUseRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.service.referencedata.SubstanceReferenceDataService;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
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
 * Controller tests for SubstanceReferenceDataController with mocked service layer.
 *
 * <p>
 * Tests focus on HTTP request/response mapping, authentication, validation, and error handling. Service layer business
 * logic is mocked to isolate controller behavior.
 *
 * @since 1.3
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("SubstanceReferenceDataController Tests")
class SubstanceReferenceDataControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SubstanceReferenceDataService service;

    @Nested
    @DisplayName("SubstanceApplicationAndUse CRUD Operations")
    class ApplicationAndUseTests {

        @Test
        @DisplayName("Create application returns 201 when authenticated as sysadmin")
        void createApplication_returns201_when_authenticatedAsSysadmin() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new CreateSubstanceApplicationAndUseRequest("Skin Care",
                    SubstanceApplicationAndUseCategory.PRODUCT_FORM, "For skin care products");
            var response = new SubstanceApplicationAndUseResponse(UUID.randomUUID(), "Skin Care",
                    SubstanceApplicationAndUseCategory.PRODUCT_FORM, "For skin care products", true,
                    ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

            when(service.createSubstanceApplicationAndUse(any(CreateSubstanceApplicationAndUseRequest.class)))
                    .thenReturn(response);

            // When & Then
            mockMvc.perform(post("/v1/reference-data/substances/applications-and-uses").headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                    .andExpect(jsonPath("$.name").value("Skin Care"))
                    .andExpect(jsonPath("$.category").value("PRODUCT_FORM"))
                    .andExpect(jsonPath("$.description").value("For skin care products"));

            verify(service).createSubstanceApplicationAndUse(any(CreateSubstanceApplicationAndUseRequest.class));
        }

        @Test
        @DisplayName("Create application returns 401 when not authenticated")
        void createApplication_returns401_when_notAuthenticated() throws Exception {
            // Given
            var request = new CreateSubstanceApplicationAndUseRequest("Skin Care",
                    SubstanceApplicationAndUseCategory.PRODUCT_FORM, "For skin care products");

            // When & Then
            mockMvc.perform(post("/v1/reference-data/substances/applications-and-uses")
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Create application returns 409 when name already exists")
        void createApplication_returns409_when_nameAlreadyExists() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new CreateSubstanceApplicationAndUseRequest("Skin Care",
                    SubstanceApplicationAndUseCategory.PRODUCT_FORM, "For skin care products");

            when(service.createSubstanceApplicationAndUse(any(CreateSubstanceApplicationAndUseRequest.class)))
                    .thenThrow(new DuplicateResourceException(
                            "Substance application and use with name 'Skin Care' already exists"));

            // When & Then
            mockMvc.perform(post("/v1/reference-data/substances/applications-and-uses").headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"))
                    .andExpect(jsonPath("$.detail")
                            .value("Substance application and use with name 'Skin Care' already exists"));

            verify(service).createSubstanceApplicationAndUse(any(CreateSubstanceApplicationAndUseRequest.class));
        }

        @Test
        @DisplayName("Create application returns 400 when validation fails")
        void createApplication_returns400_when_validationFails() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new CreateSubstanceApplicationAndUseRequest("",
                    SubstanceApplicationAndUseCategory.PRODUCT_FORM, "Description"); // Blank name

            // When & Then
            mockMvc.perform(post("/v1/reference-data/substances/applications-and-uses").headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation Failed"));
        }

        @Test
        @DisplayName("FindById returns 200 when application exists and authenticated")
        void findById_returns200_when_applicationExistsAndAuthenticated() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            var response = new SubstanceApplicationAndUseResponse(id, "Skin Care",
                    SubstanceApplicationAndUseCategory.PRODUCT_FORM, "For skin care products", true,
                    ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

            when(service.findSubstanceApplicationAndUseById(id)).thenReturn(response);

            // When & Then
            mockMvc.perform(get("/v1/reference-data/substances/applications-and-uses/{id}", id).headers(headers))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id.toString()))
                    .andExpect(jsonPath("$.name").value("Skin Care"))
                    .andExpect(jsonPath("$.category").value("PRODUCT_FORM"));

            verify(service).findSubstanceApplicationAndUseById(id);
        }

        @Test
        @DisplayName("FindById returns 404 when application not found")
        void findById_returns404_when_applicationNotFound() throws Exception {
            // Given
            UUID id = UUID.fromString("00000000-0000-0000-0000-000000000000");
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");

            when(service.findSubstanceApplicationAndUseById(id)).thenThrow(new ResourceNotFoundException(
                    "exception.application.not.found.by.id", "00000000-0000-0000-0000-000000000000"));

            // When & Then
            mockMvc.perform(get("/v1/reference-data/substances/applications-and-uses/{id}", id).headers(headers))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                    .andExpect(jsonPath("$.detail").value(
                            "Substance application and use with ID '00000000-0000-0000-0000-000000000000' not found"));

            verify(service).findSubstanceApplicationAndUseById(id);
        }

        @Test
        @DisplayName("FindById returns 401 when not authenticated")
        void findById_returns401_when_notAuthenticated() throws Exception {
            // Given
            UUID id = UUID.randomUUID();

            // When & Then
            mockMvc.perform(get("/v1/reference-data/substances/applications-and-uses/{id}", id))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("FindByName returns 200 when application exists and authenticated")
        void findByName_returns200_when_applicationExistsAndAuthenticated() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            var response = new SubstanceApplicationAndUseResponse(UUID.randomUUID(), "Skin Care",
                    SubstanceApplicationAndUseCategory.PRODUCT_FORM, "For skin care products", true,
                    ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

            when(service.findSubstanceApplicationAndUseByName("Skin Care")).thenReturn(response);

            // When & Then
            mockMvc.perform(get("/v1/reference-data/substances/applications-and-uses/name/{name}", "Skin Care")
                    .headers(headers)).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Skin Care"))
                    .andExpect(jsonPath("$.category").value("PRODUCT_FORM"));

            verify(service).findSubstanceApplicationAndUseByName("Skin Care");
        }

        @Test
        @DisplayName("FindByName returns 404 when application not found")
        void findByName_returns404_when_applicationNotFound() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");

            when(service.findSubstanceApplicationAndUseByName("Unknown"))
                    .thenThrow(new ResourceNotFoundException("exception.application.not.found.by.name", "Unknown"));

            // When & Then
            mockMvc.perform(
                    get("/v1/reference-data/substances/applications-and-uses/name/{name}", "Unknown").headers(headers))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                    .andExpect(
                            jsonPath("$.detail").value("Substance application and use with name 'Unknown' not found"));

            verify(service).findSubstanceApplicationAndUseByName("Unknown");
        }

        @Test
        @DisplayName("FindByName returns 401 when not authenticated")
        void findByName_returns401_when_notAuthenticated() throws Exception {
            // When & Then
            mockMvc.perform(get("/v1/reference-data/substances/applications-and-uses/name/{name}", "Skin Care"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Update application returns 200 when authenticated as sysadmin")
        void updateApplication_returns200_when_authenticatedAsSysadmin() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new UpdateSubstanceApplicationAndUseRequest(Optional.of("Skin Care Updated"),
                    Optional.of(SubstanceApplicationAndUseCategory.TARGET_AREA), Optional.of("Updated description"),
                    Optional.empty());
            var response = new SubstanceApplicationAndUseResponse(id, "Skin Care Updated",
                    SubstanceApplicationAndUseCategory.TARGET_AREA, "Updated description", true,
                    ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

            when(service.updateSubstanceApplicationAndUse(eq(id), any(UpdateSubstanceApplicationAndUseRequest.class)))
                    .thenReturn(response);

            // When & Then
            mockMvc.perform(put("/v1/reference-data/substances/applications-and-uses/{id}", id).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Skin Care Updated"))
                    .andExpect(jsonPath("$.category").value("TARGET_AREA"))
                    .andExpect(jsonPath("$.description").value("Updated description"));

            verify(service).updateSubstanceApplicationAndUse(eq(id),
                    any(UpdateSubstanceApplicationAndUseRequest.class));
        }

        @Test
        @DisplayName("Update application returns 404 when application not found")
        void updateApplication_returns404_when_applicationNotFound() throws Exception {
            // Given
            UUID id = UUID.fromString("00000000-0000-0000-0000-000000000000");
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new UpdateSubstanceApplicationAndUseRequest(Optional.of("Updated Name"), Optional.empty(),
                    Optional.empty(), Optional.empty());

            when(service.updateSubstanceApplicationAndUse(eq(id), any(UpdateSubstanceApplicationAndUseRequest.class)))
                    .thenThrow(new ResourceNotFoundException("exception.application.not.found.by.id",
                            "00000000-0000-0000-0000-000000000000"));

            // When & Then
            mockMvc.perform(put("/v1/reference-data/substances/applications-and-uses/{id}", id).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                    .andExpect(jsonPath("$.detail").value(
                            "Substance application and use with ID '00000000-0000-0000-0000-000000000000' not found"));

            verify(service).updateSubstanceApplicationAndUse(eq(id),
                    any(UpdateSubstanceApplicationAndUseRequest.class));
        }

        @Test
        @DisplayName("Update application returns 409 when duplicate name")
        void updateApplication_returns409_when_duplicateName() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new UpdateSubstanceApplicationAndUseRequest(Optional.of("Hair Care"), Optional.empty(),
                    Optional.empty(), Optional.empty());

            when(service.updateSubstanceApplicationAndUse(eq(id), any(UpdateSubstanceApplicationAndUseRequest.class)))
                    .thenThrow(new DuplicateResourceException("exception.application.duplicate.name", "Hair Care"));

            // When & Then
            mockMvc.perform(put("/v1/reference-data/substances/applications-and-uses/{id}", id).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"))
                    .andExpect(jsonPath("$.detail")
                            .value("Substance application and use with name 'Hair Care' already exists"));

            verify(service).updateSubstanceApplicationAndUse(eq(id),
                    any(UpdateSubstanceApplicationAndUseRequest.class));
        }

        @Test
        @DisplayName("Delete application returns 204 when authenticated as sysadmin")
        void deleteApplication_returns204_when_authenticatedAsSysadmin() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            doNothing().when(service).deleteSubstanceApplicationAndUse(id);

            // When & Then
            mockMvc.perform(delete("/v1/reference-data/substances/applications-and-uses/{id}", id).headers(headers))
                    .andExpect(status().isNoContent());

            verify(service).deleteSubstanceApplicationAndUse(id);
        }

        @Test
        @DisplayName("Delete application returns 404 when application not found")
        void deleteApplication_returns404_when_applicationNotFound() throws Exception {
            // Given
            UUID id = UUID.fromString("00000000-0000-0000-0000-000000000000");
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");

            doThrow(new ResourceNotFoundException("exception.application.not.found.by.id",
                    "00000000-0000-0000-0000-000000000000")).when(service).deleteSubstanceApplicationAndUse(id);

            // When & Then
            mockMvc.perform(delete("/v1/reference-data/substances/applications-and-uses/{id}", id).headers(headers))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                    .andExpect(jsonPath("$.detail").value(
                            "Substance application and use with ID '00000000-0000-0000-0000-000000000000' not found"));

            verify(service).deleteSubstanceApplicationAndUse(id);
        }

        @Test
        @DisplayName("Delete application returns 400 when application is in use")
        void deleteApplication_returns400_when_applicationIsInUse() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");

            doThrow(new BusinessRuleException("exception.application.in.use.cannot.delete", "Skin Care", 3))
                    .when(service).deleteSubstanceApplicationAndUse(id);

            // When & Then
            mockMvc.perform(delete("/v1/reference-data/substances/applications-and-uses/{id}", id).headers(headers))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation Failed"))
                    .andExpect(jsonPath("$.detail").value(
                            "Substance application and use 'Skin Care' cannot be deleted because it is referenced by 3 substance restriction(s)"));

            verify(service).deleteSubstanceApplicationAndUse(id);
        }
    }
}
