package com.genericsoftware.regplatform.core.controller.referencedata.substance;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceClass;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceClassRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceClassRequest;
import java.util.Optional;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceClassRepository;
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
 * Integration tests for SubstanceClassController.
 *
 * <p>
 * Tests CRUD operations with authentication and error scenarios.
 *
 * @since 1.0
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("SubstanceClassController Integration Tests")
class SubstanceClassControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SubstanceClassRepository classRepository;

    @BeforeEach
    @Transactional
    void setUp() {
        classRepository.deleteAll();
    }

    // ==================== Create Tests ====================

    @Test
    @DisplayName("create returns 201 when authenticated as sysadmin")
    void create_returns201_when_authenticatedAsSysadmin() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateSubstanceClassRequest("FRAGRANCE");

        // When & Then
        mockMvc.perform(post("/v1/reference-data/substance/class").headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("FRAGRANCE"));
    }

    @Test
    @DisplayName("create returns 401 when not authenticated")
    void create_returns401_when_notAuthenticated() throws Exception {
        // Given
        var request = new CreateSubstanceClassRequest("FRAGRANCE");

        // When & Then
        mockMvc.perform(post("/v1/reference-data/substance/class").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("create returns 409 when class already exists")
    void create_returns409_when_classAlreadyExists() throws Exception {
        // Given
        classRepository.save(SubstanceClass.builder().name("EXISTING").build());
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateSubstanceClassRequest("EXISTING");

        // When & Then
        mockMvc.perform(post("/v1/reference-data/substance/class").headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"));
    }

    @Test
    @DisplayName("create returns 400 when request is invalid")
    void create_returns400_when_requestIsInvalid() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateSubstanceClassRequest(""); // Blank name

        // When & Then
        mockMvc.perform(post("/v1/reference-data/substance/class").headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    // ==================== Get By ID Tests ====================

    @Test
    @DisplayName("getById returns 200 when class exists and authenticated")
    void getById_returns200_when_classExistsAndAuthenticated() throws Exception {
        // Given
        SubstanceClass saved = classRepository.save(SubstanceClass.builder().name("FIND_ME").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/reference-data/substance/class/{id}", saved.getId()).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("FIND_ME"));
    }

    @Test
    @DisplayName("getById returns 404 when class not found")
    void getById_returns404_when_classNotFound() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String nonExistentId = "00000000-0000-0000-0000-000000000000";

        // When & Then
        mockMvc.perform(get("/v1/reference-data/substance/class/{id}", nonExistentId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("getById returns 401 when not authenticated")
    void getById_returns401_when_notAuthenticated() throws Exception {
        // Given
        SubstanceClass saved = classRepository.save(SubstanceClass.builder().name("FIND_ME").build());

        // When & Then
        mockMvc.perform(get("/v1/reference-data/substance/class/{id}", saved.getId()))
                .andExpect(status().isUnauthorized());
    }

    // ==================== Get All Tests ====================

    @Test
    @DisplayName("getAll returns 200 and paged results")
    void getAll_returns200_and_pagedResults() throws Exception {
        // Given
        classRepository.save(SubstanceClass.builder().name("CLASS_A").build());
        classRepository.save(SubstanceClass.builder().name("CLASS_B").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/reference-data/substance/class?page=0&size=1").headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page.totalElements").value(2))
                .andExpect(jsonPath("$.content.length()").value(1));
    }

    @Test
    @DisplayName("getAll returns 401 when not authenticated")
    void getAll_returns401_when_notAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(get("/v1/reference-data/substance/class")).andExpect(status().isUnauthorized());
    }

    // ==================== Update Tests ====================

    @Test
    @DisplayName("update returns 200 when class is updated successfully")
    void update_returns200_when_successfullyUpdated() throws Exception {
        // Given
        SubstanceClass saved = classRepository.save(SubstanceClass.builder().name("UPDATE_ME").build());
        HttpHeaders headers = authHelper.sysadminHeaders();
        var request = new UpdateSubstanceClassRequest("UPDATED", Optional.empty());

        // When & Then
        mockMvc.perform(put("/v1/reference-data/substance/class/{id}", saved.getId()).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("UPDATED"));
    }

    @Test
    @DisplayName("update returns 404 when class not found")
    void update_returns404_when_classNotFound() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String nonExistentId = "00000000-0000-0000-0000-000000000000";
        var request = new UpdateSubstanceClassRequest("UPDATED", Optional.empty());

        // When & Then
        mockMvc.perform(put("/v1/reference-data/substance/class/{id}", nonExistentId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("update returns 401 when not authenticated")
    void update_returns401_when_notAuthenticated() throws Exception {
        // Given
        SubstanceClass saved = classRepository.save(SubstanceClass.builder().name("UPDATE_ME").build());
        var request = new UpdateSubstanceClassRequest("UPDATED", Optional.empty());

        // When & Then
        mockMvc.perform(put("/v1/reference-data/substance/class/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    // ==================== Delete Tests ====================

    @Test
    @DisplayName("delete returns 204 when class is deleted successfully")
    void delete_returns204_when_successfullyDeleted() throws Exception {
        // Given
        SubstanceClass saved = classRepository.save(SubstanceClass.builder().name("DELETE_ME").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(delete("/v1/reference-data/substance/class/{id}", saved.getId()).headers(headers))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("delete returns 404 when class not found")
    void delete_returns404_when_classNotFound() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String nonExistentId = "00000000-0000-0000-0000-000000000000";

        // When & Then
        mockMvc.perform(delete("/v1/reference-data/substance/class/{id}", nonExistentId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("delete returns 401 when not authenticated")
    void delete_returns401_when_notAuthenticated() throws Exception {
        // Given
        SubstanceClass saved = classRepository.save(SubstanceClass.builder().name("DELETE_ME").build());

        // When & Then
        mockMvc.perform(delete("/v1/reference-data/substance/class/{id}", saved.getId()))
                .andExpect(status().isUnauthorized());
    }
}
