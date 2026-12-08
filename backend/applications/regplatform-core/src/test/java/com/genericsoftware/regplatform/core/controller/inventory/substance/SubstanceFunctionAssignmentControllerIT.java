package com.genericsoftware.regplatform.core.controller.inventory.substance;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFunction;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceFunctionAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceFunctionRepository;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for SubstanceFunctionAssignmentController with real database.
 *
 * <p>
 * Tests CRUD operations on substance-function (one-to-one) assignments with actual database operations.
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
    private SubstanceRepository substanceRepository;
    @Autowired
    private InciRepository inciRepository;
    @Autowired
    private SubstanceFunctionRepository functionRepository;
    @Autowired
    private SubstanceFunctionAssignmentRepository assignmentRepository;

    private Substance testSubstance;
    private SubstanceFunction testFunction;
    private SubstanceFunction testFunction2;

    @BeforeEach
    @Transactional
    void setUp() {
        // Delete in correct order to avoid foreign key constraint violations
        assignmentRepository.deleteAll();
        substanceRepository.deleteAll();
        functionRepository.deleteAll();
        inciRepository.deleteAll();

        Inci euInci = inciRepository.save(Inci.builder().name("Test EU Name").build());
        Inci usInci = inciRepository.save(Inci.builder().name("Test US Name").build());

        testSubstance = substanceRepository.save(Substance.builder().euName(euInci).usName(usInci).build());
        testFunction =
                functionRepository.save(SubstanceFunction.builder().name("ANTIOXIDANT").type("Functional").build());
        testFunction2 =
                functionRepository.save(SubstanceFunction.builder().name("HUMECTANT").type("Functional").build());
    }

    @Test
    @DisplayName("Assign function returns 200 when authenticated as sysadmin and resources exist")
    void assignFunction_returns200_when_authenticatedAndResourcesExist() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(
                put("/v1/substances/{substanceId}/function/{functionId}", testSubstance.getId(), testFunction.getId())
                        .headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.substanceId").value(testSubstance.getId().toString()))
                .andExpect(jsonPath("$.functionId").value(testFunction.getId().toString()))
                .andExpect(jsonPath("$.substanceFunction.name").value("ANTIOXIDANT"));
    }

    @Test
    @DisplayName("Assign function returns 401 when not authenticated")
    void assignFunction_returns401_when_notAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(
                put("/v1/substances/{substanceId}/function/{functionId}", testSubstance.getId(), testFunction.getId()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Assign function returns 404 when substance not found")
    void assignFunction_returns404_when_substanceNotFound() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String nonExistentSubstanceId = "00000000-0000-0000-0000-000000000000";

        // When & Then
        mockMvc.perform(
                put("/v1/substances/{substanceId}/function/{functionId}", nonExistentSubstanceId, testFunction.getId())
                        .headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("Assign function returns 404 when function not found")
    void assignFunction_returns404_when_functionNotFound() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String nonExistentFunctionId = "00000000-0000-0000-0000-000000000000";

        // When & Then
        mockMvc.perform(
                put("/v1/substances/{substanceId}/function/{functionId}", testSubstance.getId(), nonExistentFunctionId)
                        .headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("Assign function updates existing assignment when already assigned")
    void assignFunction_updatesExisting_when_alreadyAssigned() throws Exception {
        // Given - assign first function
        mockMvc.perform(
                put("/v1/substances/{substanceId}/function/{functionId}", testSubstance.getId(), testFunction.getId())
                        .headers(authHelper.sysadminHeaders()))
                .andExpect(status().isOk());

        // When - update with different function
        mockMvc.perform(
                put("/v1/substances/{substanceId}/function/{functionId}", testSubstance.getId(), testFunction2.getId())
                        .headers(authHelper.sysadminHeaders()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.functionId").value(testFunction2.getId().toString()))
                .andExpect(jsonPath("$.substanceFunction.name").value("HUMECTANT"));
    }

    @Test
    @DisplayName("Get function returns 200 with assignment when authenticated and function assigned")
    void getFunction_returns200_when_authenticatedAndAssigned() throws Exception {
        // Given - assign function
        mockMvc.perform(
                put("/v1/substances/{substanceId}/function/{functionId}", testSubstance.getId(), testFunction.getId())
                        .headers(authHelper.sysadminHeaders()))
                .andExpect(status().isOk());

        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/function", testSubstance.getId())
                .headers(authHelper.sysadminHeaders())).andExpect(status().isOk())
                .andExpect(jsonPath("$.substanceId").value(testSubstance.getId().toString()))
                .andExpect(jsonPath("$.functionId").value(testFunction.getId().toString()));
    }

    @Test
    @DisplayName("Get function returns 401 when not authenticated")
    void getFunction_returns401_when_notAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/function", testSubstance.getId()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Get function returns 404 when substance not found")
    void getFunction_returns404_when_substanceNotFound() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String nonExistentSubstanceId = "00000000-0000-0000-0000-000000000000";

        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/function", nonExistentSubstanceId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("Get function returns 404 when no function assigned")
    void getFunction_returns404_when_noFunctionAssigned() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/function", testSubstance.getId()).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("Delete function returns 204 when function exists and authenticated")
    void deleteFunction_returns204_when_functionExistsAndAuthenticated() throws Exception {
        // Given - assign function
        mockMvc.perform(
                put("/v1/substances/{substanceId}/function/{functionId}", testSubstance.getId(), testFunction.getId())
                        .headers(authHelper.sysadminHeaders()))
                .andExpect(status().isOk());

        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/function", testSubstance.getId())
                .headers(authHelper.sysadminHeaders())).andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Delete function returns 401 when not authenticated")
    void deleteFunction_returns401_when_notAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/function", testSubstance.getId()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Delete function returns 404 when substance not found")
    void deleteFunction_returns404_when_substanceNotFound() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String nonExistentSubstanceId = "00000000-0000-0000-0000-000000000000";

        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/function", nonExistentSubstanceId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("Delete function returns 404 when no function assigned")
    void deleteFunction_returns404_when_noFunctionAssigned() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/function", testSubstance.getId()).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }
}
