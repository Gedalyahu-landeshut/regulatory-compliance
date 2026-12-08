package com.genericsoftware.regplatform.core.controller.referencedata.substance;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFunction;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceFunctionRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceFunctionRequest;
import java.util.Optional;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceFunctionRepository;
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
 * Integration tests for SubstanceFunctionAssignmentController.
 *
 * <p>
 * Tests CRUD operations with authentication and error scenarios.
 *
 * @since 1.0
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("SubstanceFunctionAssignmentController Integration Tests")
class SubstanceFunctionAssignmentControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SubstanceFunctionRepository substanceFunctionRepository;

    @BeforeEach
    @Transactional
    void setUp() {
        substanceFunctionRepository.deleteAll();
    }

    @Test
    @DisplayName("create returns 201 when authenticated as sysadmin")
    void create_returns201_when_authenticatedAsSysadmin() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateSubstanceFunctionRequest("ANTIOXIDANT", "TYPE");

        // When & Then
        mockMvc.perform(post("/v1/reference-data/substance/function").headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("ANTIOXIDANT"));
    }

    @Test
    @DisplayName("create returns 401 when not authenticated")
    void create_returns401_when_notAuthenticated() throws Exception {
        // Given
        var request = new CreateSubstanceFunctionRequest("ANTIOXIDANT", "TYPE");

        // When & Then
        mockMvc.perform(post("/v1/reference-data/substance/function").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("create returns 409 when substance function already exists")
    void create_returns409_when_substanceFunctionAlreadyExists() throws Exception {
        // Given
        substanceFunctionRepository.save(SubstanceFunction.builder().name("EXISTING").type("TYPE").build());
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateSubstanceFunctionRequest("EXISTING", "TYPE");

        // When & Then
        mockMvc.perform(post("/v1/reference-data/substance/function").headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"));
    }

    @Test
    @DisplayName("getById returns 200 when substance function exists")
    void getById_returns200_when_substanceFunctionExists() throws Exception {
        // Given
        SubstanceFunction saved = substanceFunctionRepository.save(SubstanceFunction.builder().name("FIND_ME").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/reference-data/substance/function/{id}", saved.getId()).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("FIND_ME"));
    }

    @Test
    @DisplayName("getById returns 404 when substance function not found")
    void getById_returns404_when_substanceFunctionNotFound() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String nonExistentId = "00000000-0000-0000-0000-000000000000";

        // When & Then
        mockMvc.perform(get("/v1/reference-data/substance/function/{id}", nonExistentId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("getAll returns 200 and paged results")
    void getAll_returns200_and_pagedResults() throws Exception {
        // Given
        substanceFunctionRepository.save(SubstanceFunction.builder().name("FUNCTION_A").build());
        substanceFunctionRepository.save(SubstanceFunction.builder().name("FUNCTION_B").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/reference-data/substance/function?page=0&size=1").headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page.totalElements").value(2))
                .andExpect(jsonPath("$.content.length()").value(1));
    }

    @Test
    @DisplayName("update returns 200 when substance function is updated")
    void update_returns200_when_successfullyUpdated() throws Exception {
        // Given
        SubstanceFunction saved =
                substanceFunctionRepository.save(SubstanceFunction.builder().name("UPDATE_ME").type("TYPE").build());
        HttpHeaders headers = authHelper.sysadminHeaders();
        var request = new UpdateSubstanceFunctionRequest("UPDATED", null, Optional.empty());

        // When & Then
        mockMvc.perform(put("/v1/reference-data/substance/function/{id}", saved.getId()).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("UPDATED"));
    }

    @Test
    @DisplayName("delete returns 204 when substance function is deleted")
    void delete_returns204_when_successfullyDeleted() throws Exception {
        // Given
        SubstanceFunction saved =
                substanceFunctionRepository.save(SubstanceFunction.builder().name("DELETE_ME").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(delete("/v1/reference-data/substance/function/{id}", saved.getId()).headers(headers))
                .andExpect(status().isNoContent());
    }
}
