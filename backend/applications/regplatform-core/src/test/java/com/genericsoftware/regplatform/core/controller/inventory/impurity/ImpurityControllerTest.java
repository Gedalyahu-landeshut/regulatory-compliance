package com.genericsoftware.regplatform.core.controller.inventory.impurity;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.CreateImpurityRequest;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ImpurityResponse;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ImpuritySearchCriteria;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.UpdateImpurityRequest;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.service.inventory.impurity.ImpurityService;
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

import java.time.ZoneId;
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
 * Controller tests for ImpurityController with mocked service layer.
 *
 * <p>
 * Tests focus on HTTP request/response mapping, authentication, validation, and error handling. Service layer business
 * logic is mocked to isolate controller behavior.
 *
 * @since 1.7
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("ImpurityController Tests")
class ImpurityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ImpurityService impurityService;

    @Test
    @DisplayName("Create impurity returns 201 when authenticated as sysadmin")
    void create_returns201_when_authenticatedAsSysadmin() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateImpurityRequest("Lead", List.of("7439-92-1"), "Heavy metal impurity");
        var response = new ImpurityResponse(UUID.randomUUID(), "Lead", List.of("7439-92-1"), "Heavy metal impurity",
                List.of(), ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin",
                "sysadmin");

        when(impurityService.create(any(CreateImpurityRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/v1/impurities").headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isCreated())
                .andExpect(header().exists("Location")).andExpect(jsonPath("$.name").value("Lead"))
                .andExpect(jsonPath("$.casNumbers").isArray()).andExpect(jsonPath("$.casNumbers[0]").value("7439-92-1"))
                .andExpect(jsonPath("$.comment").value("Heavy metal impurity"));

        verify(impurityService).create(any(CreateImpurityRequest.class));
    }

    @Test
    @DisplayName("Create impurity returns 401 when not authenticated")
    void create_returns401_when_notAuthenticated() throws Exception {
        // Given
        var request = new CreateImpurityRequest("Lead", List.of("7439-92-1"), "Heavy metal impurity");

        // When & Then
        mockMvc.perform(post("/v1/impurities").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Create impurity returns 400 when validation fails")
    void create_returns400_when_validationFails() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateImpurityRequest("", List.of("invalid-cas"), null); // Blank name, invalid CAS

        // When & Then
        mockMvc.perform(post("/v1/impurities").headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://api.example.invalid/problems/validation-error"))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.detail").value("Validation failed for one or more fields"))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors[?(@.pointer=='#/name')].detail").value("Impurity name is required"))
                .andExpect(jsonPath("$.errors[?(@.pointer=='#/casNumbers[0]')].detail")
                        .value("Invalid CAS format (e.g., 7439-92-1)"));
    }

    @Test
    @DisplayName("Create impurity returns 400 when CAS number is blank")
    void create_returns400_when_casNumberIsBlank() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateImpurityRequest("Lead", List.of(""), "Comment");

        // When & Then
        mockMvc.perform(post("/v1/impurities").headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://api.example.invalid/problems/validation-error"))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.detail").value("Validation failed for one or more fields")).andExpect(
                        jsonPath("$.errors[?(@.pointer=='#/casNumbers[0]' && @.detail=='CAS number cannot be blank')]")
                                .exists());
    }

    @Test
    @DisplayName("Create impurity returns 400 when CAS number is whitespace only")
    void create_returns400_when_casNumberIsWhitespaceOnly() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateImpurityRequest("Lead", List.of("   "), "Comment");

        // When & Then
        mockMvc.perform(post("/v1/impurities").headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://api.example.invalid/problems/validation-error"))
                .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(
                        jsonPath("$.errors[?(@.pointer=='#/casNumbers[0]' && @.detail=='CAS number cannot be blank')]")
                                .exists());
    }

    @Test
    @DisplayName("Update impurity returns 400 when CAS number list contains blank")
    void update_returns400_when_casNumberListContainsBlank() throws Exception {
        // Given
        UUID id = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request =
                new UpdateImpurityRequest(Optional.empty(), Optional.of(List.of("7439-92-1", "")), Optional.empty());

        // When & Then
        when(impurityService.update(any(UUID.class), any(UpdateImpurityRequest.class))).thenReturn(new ImpurityResponse(
                id, "Lead", List.of("7439-92-1"), "Comment", List.of(), ZonedDateTime.now(ZoneId.of("UTC")),
                ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin"));

        mockMvc.perform(put("/v1/impurities/{id}", id).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://api.example.invalid/problems/validation-error"))
                .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(
                        jsonPath("$.errors[?(@.pointer=='#/casNumbers[1]' && @.detail=='CAS number cannot be blank')]")
                                .exists());

        verify(impurityService, never()).update(any(UUID.class), any(UpdateImpurityRequest.class));
    }

    @Test
    @DisplayName("Create impurity returns 201 when multiple CAS numbers provided")
    void create_returns201_when_multipleCasNumbers() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateImpurityRequest("Lead Compound", List.of("7439-92-1", "7439-97-6", "301-04-2"),
                "Heavy metal compound with multiple CAS numbers");
        var response = new ImpurityResponse(UUID.randomUUID(), "Lead Compound",
                List.of("7439-92-1", "7439-97-6", "301-04-2"), "Heavy metal compound with multiple CAS numbers",
                List.of(), ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin",
                "sysadmin");

        when(impurityService.create(any(CreateImpurityRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/v1/impurities").headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isCreated())
                .andExpect(header().exists("Location")).andExpect(jsonPath("$.name").value("Lead Compound"))
                .andExpect(jsonPath("$.casNumbers").isArray()).andExpect(jsonPath("$.casNumbers.length()").value(3))
                .andExpect(jsonPath("$.casNumbers[0]").value("7439-92-1"))
                .andExpect(jsonPath("$.casNumbers[1]").value("7439-97-6"))
                .andExpect(jsonPath("$.casNumbers[2]").value("301-04-2"))
                .andExpect(jsonPath("$.comment").value("Heavy metal compound with multiple CAS numbers"));

        verify(impurityService).create(any(CreateImpurityRequest.class));
    }

    @Test
    @DisplayName("FindById returns 200 when impurity exists and authenticated")
    void findById_returns200_when_impurityExistsAndAuthenticated() throws Exception {
        // Given
        UUID id = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        var response = new ImpurityResponse(id, "Lead", List.of("7439-92-1"), "Heavy metal impurity", List.of(),
                ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(impurityService.findById(id)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/v1/impurities/{id}", id).headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString())).andExpect(jsonPath("$.name").value("Lead"))
                .andExpect(jsonPath("$.casNumbers").isArray())
                .andExpect(jsonPath("$.casNumbers[0]").value("7439-92-1"));

        verify(impurityService).findById(id);
    }

    @Test
    @DisplayName("FindById returns 404 when impurity not found")
    void findById_returns404_when_impurityNotFound() throws Exception {
        // Given
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        when(impurityService.findById(id))
                .thenThrow(new ResourceNotFoundException("exception.impurity.not.found.by.id", id));

        // When & Then
        mockMvc.perform(get("/v1/impurities/{id}", id).headers(headers)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.detail")
                        .value("Impurity with id '00000000-0000-0000-0000-000000000000' not found"));

        verify(impurityService).findById(id);
    }

    @Test
    @DisplayName("FindAll returns 200 with page of impurities when authenticated")
    void findAll_returns200_withPageOfImpurities_when_authenticated() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        List<ImpurityResponse> impurities = List.of(
                new ImpurityResponse(UUID.randomUUID(), "Lead", List.of("7439-92-1"), "Heavy metal", List.of(),
                        ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin",
                        "sysadmin"),
                new ImpurityResponse(UUID.randomUUID(), "Mercury", List.of("7439-97-6"), "Heavy metal", List.of(),
                        ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin",
                        "sysadmin"));
        Page<ImpurityResponse> page = new PageImpl<>(impurities, PageRequest.of(0, 20), 2);

        when(impurityService.findAll(any())).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/v1/impurities").headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray()).andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].restrictionLists").isArray())
                .andExpect(jsonPath("$.page.totalElements").value(2));

        verify(impurityService).findAll(any());
    }

    @Test
    @DisplayName("Search returns 200 with matching impurities when authenticated")
    void search_returns200_withMatchingImpurities_when_authenticated() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        List<ImpurityResponse> impurities = List.of(new ImpurityResponse(UUID.randomUUID(), "Lead",
                List.of("7439-92-1"), "Heavy metal", List.of(), ZonedDateTime.now(ZoneId.of("UTC")),
                ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin"));
        Page<ImpurityResponse> page = new PageImpl<>(impurities, PageRequest.of(0, 20), 1);

        when(impurityService.search(any(ImpuritySearchCriteria.class), any())).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/v1/impurities/search").headers(headers).param("text", "lead")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray()).andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Lead"))
                .andExpect(jsonPath("$.content[0].restrictionLists").isArray());

        verify(impurityService).search(any(ImpuritySearchCriteria.class), any());
    }

    @Test
    @DisplayName("Search returns impurities with restriction lists when restrictions exist")
    void search_returnsImpuritiesWithRestrictionLists_when_restrictionsExist() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        var restrictionList1 = new com.genericsoftware.regplatform.core.dto.inventory.impurity.RestrictionListSummaryDto(
                UUID.randomUUID(), "EU Cosmetic Regulation");
        var restrictionList2 = new com.genericsoftware.regplatform.core.dto.inventory.impurity.RestrictionListSummaryDto(
                UUID.randomUUID(), "FDA Prohibited Ingredients");

        List<ImpurityResponse> impurities = List.of(new ImpurityResponse(UUID.randomUUID(), "Lead",
                List.of("7439-92-1"), "Heavy metal", List.of(restrictionList1, restrictionList2),
                ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin"));
        Page<ImpurityResponse> page = new PageImpl<>(impurities, PageRequest.of(0, 20), 1);

        when(impurityService.search(any(ImpuritySearchCriteria.class), any())).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/v1/impurities/search").headers(headers).param("text", "lead")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray()).andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Lead"))
                .andExpect(jsonPath("$.content[0].restrictionLists").isArray())
                .andExpect(jsonPath("$.content[0].restrictionLists.length()").value(2))
                .andExpect(jsonPath("$.content[0].restrictionLists[0].name").value("EU Cosmetic Regulation"))
                .andExpect(jsonPath("$.content[0].restrictionLists[1].name").value("FDA Prohibited Ingredients"));

        verify(impurityService).search(any(ImpuritySearchCriteria.class), any());
    }

    @Test
    @DisplayName("Update impurity returns 200 when authenticated as sysadmin")
    void update_returns200_when_authenticatedAsSysadmin() throws Exception {
        // Given
        UUID id = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateImpurityRequest(Optional.of("Lead (Updated)"), Optional.of(List.of("7439-92-1")),
                Optional.of("Updated comment"));
        var response = new ImpurityResponse(id, "Lead (Updated)", List.of("7439-92-1"), "Updated comment", List.of(),
                ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(impurityService.update(eq(id), any(UpdateImpurityRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/v1/impurities/{id}", id).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Lead (Updated)")).andExpect(jsonPath("$.casNumbers").isArray())
                .andExpect(jsonPath("$.casNumbers[0]").value("7439-92-1"))
                .andExpect(jsonPath("$.comment").value("Updated comment"));

        verify(impurityService).update(eq(id), any(UpdateImpurityRequest.class));
    }

    @Test
    @DisplayName("Update impurity sets optional fields to null when not provided (full replacement)")
    void update_setsFieldsToNull_when_optionalFieldsNotProvided() throws Exception {
        // Given
        UUID id = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateImpurityRequest(Optional.of("Lead (Updated)"), Optional.empty(), Optional.empty());
        var response = new ImpurityResponse(id, "Lead (Updated)", null, null, List.of(),
                ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(impurityService.update(eq(id), any(UpdateImpurityRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/v1/impurities/{id}", id).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Lead (Updated)"))
                .andExpect(jsonPath("$.casNumbers").doesNotExist()).andExpect(jsonPath("$.comment").doesNotExist());

        verify(impurityService).update(eq(id), any(UpdateImpurityRequest.class));
    }

    @Test
    @DisplayName("Update impurity from single CAS to multiple CAS returns 200")
    void update_returns200_when_updatingFromSingleToMultipleCas() throws Exception {
        // Given - Impurity currently has 1 CAS, updating to 3 CAS
        UUID id = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateImpurityRequest(Optional.of("Lead Compound (Updated)"),
                Optional.of(List.of("7439-92-1", "7439-97-6", "301-04-2")), Optional.of("Now with multiple CAS"));
        var response = new ImpurityResponse(id, "Lead Compound (Updated)",
                List.of("7439-92-1", "7439-97-6", "301-04-2"), "Now with multiple CAS", List.of(),
                ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(impurityService.update(eq(id), any(UpdateImpurityRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/v1/impurities/{id}", id).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Lead Compound (Updated)"))
                .andExpect(jsonPath("$.casNumbers").isArray()).andExpect(jsonPath("$.casNumbers.length()").value(3))
                .andExpect(jsonPath("$.casNumbers[0]").value("7439-92-1"))
                .andExpect(jsonPath("$.casNumbers[1]").value("7439-97-6"))
                .andExpect(jsonPath("$.casNumbers[2]").value("301-04-2"))
                .andExpect(jsonPath("$.comment").value("Now with multiple CAS"));

        verify(impurityService).update(eq(id), any(UpdateImpurityRequest.class));
    }

    @Test
    @DisplayName("Update impurity from multiple CAS to different multiple CAS returns 200")
    void update_returns200_when_updatingMultipleCasNumbers() throws Exception {
        // Given - Impurity currently has 2 CAS, updating to 3 different CAS
        UUID id = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateImpurityRequest(Optional.of("Mercury Compound"),
                Optional.of(List.of("7439-97-6", "10045-94-0", "1344-48-5")),
                Optional.of("Updated with different CAS numbers"));
        var response = new ImpurityResponse(id, "Mercury Compound", List.of("7439-97-6", "10045-94-0", "1344-48-5"),
                "Updated with different CAS numbers", List.of(), ZonedDateTime.now(ZoneId.of("UTC")),
                ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(impurityService.update(eq(id), any(UpdateImpurityRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/v1/impurities/{id}", id).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mercury Compound")).andExpect(jsonPath("$.casNumbers").isArray())
                .andExpect(jsonPath("$.casNumbers.length()").value(3))
                .andExpect(jsonPath("$.casNumbers[0]").value("7439-97-6"))
                .andExpect(jsonPath("$.casNumbers[1]").value("10045-94-0"))
                .andExpect(jsonPath("$.casNumbers[2]").value("1344-48-5"))
                .andExpect(jsonPath("$.comment").value("Updated with different CAS numbers"));

        verify(impurityService).update(eq(id), any(UpdateImpurityRequest.class));
    }

    @Test
    @DisplayName("Update returns 404 when impurity not found")
    void update_returns404_when_impurityNotFound() throws Exception {
        // Given
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateImpurityRequest(Optional.of("Lead (Updated)"), Optional.empty(), Optional.empty());

        when(impurityService.update(eq(id), any(UpdateImpurityRequest.class)))
                .thenThrow(new ResourceNotFoundException("exception.impurity.not.found.by.id", id));

        // When & Then
        mockMvc.perform(put("/v1/impurities/{id}", id).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.detail")
                        .value("Impurity with id '00000000-0000-0000-0000-000000000000' not found"));

        verify(impurityService).update(eq(id), any(UpdateImpurityRequest.class));
    }

    @Test
    @DisplayName("Delete impurity returns 204 when authenticated as sysadmin")
    void delete_returns204_when_authenticatedAsSysadmin() throws Exception {
        // Given
        UUID id = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        doNothing().when(impurityService).delete(id);

        // When & Then
        mockMvc.perform(delete("/v1/impurities/{id}", id).headers(headers)).andExpect(status().isNoContent());

        verify(impurityService).delete(id);
    }

    @Test
    @DisplayName("Delete returns 404 when impurity not found")
    void delete_returns404_when_impurityNotFound() throws Exception {
        // Given
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        doThrow(new ResourceNotFoundException("exception.impurity.not.found.by.id", id)).when(impurityService)
                .delete(id);

        // When & Then
        mockMvc.perform(delete("/v1/impurities/{id}", id).headers(headers)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.detail")
                        .value("Impurity with id '00000000-0000-0000-0000-000000000000' not found"));

        verify(impurityService).delete(id);
    }

    @Test
    @DisplayName("Delete returns 401 when not authenticated")
    void delete_returns401_when_notAuthenticated() throws Exception {
        // Given
        UUID id = UUID.randomUUID();

        // When & Then
        mockMvc.perform(delete("/v1/impurities/{id}", id)).andExpect(status().isUnauthorized());
    }
}
