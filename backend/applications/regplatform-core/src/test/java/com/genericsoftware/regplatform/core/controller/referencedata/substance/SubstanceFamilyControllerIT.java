package com.genericsoftware.regplatform.core.controller.referencedata.substance;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFamily;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceFamilyRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceFamilyRequest;
import java.util.Optional;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceFamilyRepository;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for SubstanceFamilyController.
 *
 * <p>
 * Tests CRUD operations with authentication and error scenarios.
 *
 * @since 1.0
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("SubstanceFamilyController Integration Tests")
class SubstanceFamilyControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SubstanceFamilyRepository substanceFamilyRepository;

    @BeforeEach
    @Transactional
    void setUp() {
        substanceFamilyRepository.deleteAll();
    }

    @Test
    @DisplayName("create returns 201 when authenticated as sysadmin")
    void create_returns201_when_authenticatedAsSysadmin() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateSubstanceFamilyRequest("PRESERVATIVES");

        // When & Then
        mockMvc.perform(post("/v1/reference-data/substance/family").headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("PRESERVATIVES"));
    }

    @Test
    @DisplayName("create returns 401 when not authenticated")
    void create_returns401_when_notAuthenticated() throws Exception {
        // Given
        var request = new CreateSubstanceFamilyRequest("PRESERVATIVES");

        // When & Then
        mockMvc.perform(post("/v1/reference-data/substance/family").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("create returns 409 when substance family already exists")
    void create_returns409_when_substanceFamilyAlreadyExists() throws Exception {
        // Given
        substanceFamilyRepository.save(SubstanceFamily.builder().name("EXISTING").build());
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateSubstanceFamilyRequest("EXISTING");

        // When & Then
        mockMvc.perform(post("/v1/reference-data/substance/family").headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"));
    }

    @Test
    @DisplayName("getById returns 200 when substance family exists")
    void getById_returns200_when_substanceFamilyExists() throws Exception {
        // Given
        SubstanceFamily saved = substanceFamilyRepository.save(SubstanceFamily.builder().name("FIND_ME").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/reference-data/substance/family/{id}", saved.getId()).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("FIND_ME"));
    }

    @Test
    @DisplayName("getById returns 404 when substance family not found")
    void getById_returns404_when_substanceFamilyNotFound() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String nonExistentId = "00000000-0000-0000-0000-000000000000";

        // When & Then
        mockMvc.perform(get("/v1/reference-data/substance/family/{id}", nonExistentId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("getAll returns 200 and paged results")
    void getAll_returns200_and_pagedResults() throws Exception {
        // Given
        substanceFamilyRepository.save(SubstanceFamily.builder().name("FAMILY_A").build());
        substanceFamilyRepository.save(SubstanceFamily.builder().name("FAMILY_B").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/reference-data/substance/family?page=0&size=1").headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page.totalElements").value(2))
                .andExpect(jsonPath("$.content.length()").value(1));
    }

    @Test
    @DisplayName("update returns 200 when substance family is updated")
    void update_returns200_when_successfullyUpdated() throws Exception {
        // Given
        SubstanceFamily saved = substanceFamilyRepository.save(SubstanceFamily.builder().name("UPDATE_ME").build());
        HttpHeaders headers = authHelper.sysadminHeaders();
        var request = new UpdateSubstanceFamilyRequest("UPDATED", Optional.empty());

        // When & Then
        mockMvc.perform(put("/v1/reference-data/substance/family/{id}", saved.getId()).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("UPDATED"));
    }

    @Test
    @DisplayName("delete returns 204 when substance family is deleted")
    void delete_returns204_when_successfullyDeleted() throws Exception {
        // Given
        SubstanceFamily saved = substanceFamilyRepository.save(SubstanceFamily.builder().name("DELETE_ME").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(delete("/v1/reference-data/substance/family/{id}", saved.getId()).headers(headers))
                .andExpect(status().isNoContent());
    }
}
