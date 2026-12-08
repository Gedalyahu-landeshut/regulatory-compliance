package com.genericsoftware.regplatform.core.controller.inventory.substance;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceAllergenGroupAssignment;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceAllergenGroup;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
import com.genericsoftware.regplatform.core.repository.inventory.RegulatoryNoteRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAllergenGroupAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceClassAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceAllergenGroupRepository;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for SubstanceAllergenGroupAssignmentController.
 *
 * <p>
 * Tests CRUD operations for one-to-one substance allergen group relationships with authentication and error scenarios.
 *
 * @since 1.0
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("SubstanceAllergenGroupAssignmentController Integration Tests")
class SubstanceAllergenGroupAssignmentControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SubstanceRepository substanceRepository;

    @Autowired
    private SubstanceAllergenGroupRepository allergenGroupRepository;

    @Autowired
    private SubstanceAllergenGroupAssignmentRepository substanceAllergenGroupAssignmentRepository;

    @Autowired
    private SubstanceClassAssignmentRepository substanceClassRepository;

    @Autowired
    private RegulatoryNoteRepository regulatoryNoteRepository;

    @Autowired
    private InciRepository inciRepository;

    private UUID substanceId;
    private UUID groupId1;
    private UUID groupId2;

    @BeforeEach
    void setUp() {
        // Delete in correct order to avoid foreign key constraint violations
        substanceAllergenGroupAssignmentRepository.deleteAll();
        substanceClassRepository.deleteAll();
        regulatoryNoteRepository.deleteAll();
        substanceRepository.deleteAll();
        allergenGroupRepository.deleteAll();
        inciRepository.deleteAll();

        // Create test INCI objects with unique names to avoid constraint violations across test methods
        String uniqueSuffix = java.util.UUID.randomUUID().toString().substring(0, 8);
        Inci euInci = Inci.builder().name("EU-INCI-Test-" + uniqueSuffix).build();
        euInci = inciRepository.save(euInci);

        Inci usInci = Inci.builder().name("US-INCI-Test-" + uniqueSuffix).build();
        usInci = inciRepository.save(usInci);

        // Create test substance
        Substance substance = Substance.builder().euName(euInci).usName(usInci).build();
        substance = substanceRepository.save(substance);
        substanceId = substance.getId();

        // Create test allergen groups with unique names to avoid constraint violations
        SubstanceAllergenGroup allergenGroup1 = SubstanceAllergenGroup.builder().name("Citral-" + uniqueSuffix).build();
        allergenGroup1 = allergenGroupRepository.save(allergenGroup1);
        groupId1 = allergenGroup1.getId();

        SubstanceAllergenGroup allergenGroup2 =
                SubstanceAllergenGroup.builder().name("Eugenol-" + uniqueSuffix).build();
        allergenGroup2 = allergenGroupRepository.save(allergenGroup2);
        groupId2 = allergenGroup2.getId();
    }

    @Test
    @DisplayName("PUT assigns allergen group and returns 200 when authenticated as sysadmin")
    void assignAllergenGroup_returns200_whenAuthenticatedAsSysadmin() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(
                put("/v1/substances/{substanceId}/allergen-group/{groupId}", substanceId, groupId1).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.substanceId").value(substanceId.toString()))
                .andExpect(jsonPath("$.groupId").value(groupId1.toString()));
    }

    @Test
    @DisplayName("PUT returns 401 when not authenticated")
    void assignAllergenGroup_returns401_whenNotAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(put("/v1/substances/{substanceId}/allergen-group/{groupId}", substanceId, groupId1))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("PUT returns 404 when substance not found")
    void assignAllergenGroup_returns404_whenSubstanceNotFound() throws Exception {
        // Given
        UUID nonExistentSubstanceId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(put("/v1/substances/{substanceId}/allergen-group/{groupId}", nonExistentSubstanceId, groupId1)
                .headers(headers)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("PUT returns 404 when allergen group not found")
    void assignAllergenGroup_returns404_whenGroupNotFound() throws Exception {
        // Given
        UUID nonExistentGroupId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(put("/v1/substances/{substanceId}/allergen-group/{groupId}", substanceId, nonExistentGroupId)
                .headers(headers)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("PUT replaces existing allergen group assignment (upsert behavior)")
    @Transactional
    void assignAllergenGroup_replacesExisting_whenGroupAlreadyAssigned() throws Exception {
        // Given - First assignment (within transaction so entities are managed)
        Substance substance = substanceRepository.findById(substanceId).orElseThrow();
        SubstanceAllergenGroup allergenGroup1 = allergenGroupRepository.findById(groupId1).orElseThrow();

        SubstanceAllergenGroupAssignment existing =
                SubstanceAllergenGroupAssignment.builder().substance(substance).allergenGroup(allergenGroup1).build();
        substanceAllergenGroupAssignmentRepository.saveAndFlush(existing);

        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then - Second assignment should replace the first (upsert)
        mockMvc.perform(
                put("/v1/substances/{substanceId}/allergen-group/{groupId}", substanceId, groupId2).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.substanceId").value(substanceId.toString()))
                .andExpect(jsonPath("$.groupId").value(groupId2.toString()));
    }

    @Test
    @DisplayName("GET returns 200 with assignment when allergen group assigned")
    @Transactional
    void getAllergenGroup_returns200_whenGroupAssigned() throws Exception {
        // Given
        Substance substance = substanceRepository.findById(substanceId).orElseThrow();
        SubstanceAllergenGroup allergenGroup1 = allergenGroupRepository.findById(groupId1).orElseThrow();

        SubstanceAllergenGroupAssignment assignment =
                SubstanceAllergenGroupAssignment.builder().substance(substance).allergenGroup(allergenGroup1).build();
        substanceAllergenGroupAssignmentRepository.saveAndFlush(assignment);

        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/allergen-group", substanceId).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.substanceId").value(substanceId.toString()))
                .andExpect(jsonPath("$.groupId").value(groupId1.toString()));
    }

    @Test
    @DisplayName("GET returns 401 when not authenticated")
    void getAllergenGroup_returns401_whenNotAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/allergen-group", substanceId))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET returns 404 when substance not found")
    void getAllergenGroup_returns404_whenSubstanceNotFound() throws Exception {
        // Given
        UUID nonExistentSubstanceId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/allergen-group", nonExistentSubstanceId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("GET returns 404 when no allergen group assigned")
    void getAllergenGroup_returns404_whenNoGroupAssigned() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/allergen-group", substanceId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("PUT updates allergen group and returns 200 when existing assignment present")
    @Transactional
    void updateAllergenGroup_returns200_whenSuccessfullyUpdated() throws Exception {
        // Given - Create initial assignment
        Substance substance = substanceRepository.findById(substanceId).orElseThrow();
        SubstanceAllergenGroup allergenGroup1 = allergenGroupRepository.findById(groupId1).orElseThrow();

        SubstanceAllergenGroupAssignment existing =
                SubstanceAllergenGroupAssignment.builder().substance(substance).allergenGroup(allergenGroup1).build();
        substanceAllergenGroupAssignmentRepository.saveAndFlush(existing);

        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(
                put("/v1/substances/{substanceId}/allergen-group/{groupId}", substanceId, groupId2).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.substanceId").value(substanceId.toString()))
                .andExpect(jsonPath("$.groupId").value(groupId2.toString()));
    }

    @Test
    @DisplayName("PUT returns 404 when substance not found for update")
    void updateAllergenGroup_returns404_whenSubstanceNotFound() throws Exception {
        // Given
        UUID nonExistentSubstanceId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(put("/v1/substances/{substanceId}/allergen-group/{groupId}", nonExistentSubstanceId, groupId1)
                .headers(headers)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("DELETE removes allergen group assignment and returns 204")
    @Transactional
    void removeAllergenGroup_returns204_whenSuccessfullyDeleted() throws Exception {
        // Given
        Substance substance = substanceRepository.findById(substanceId).orElseThrow();
        SubstanceAllergenGroup allergenGroup1 = allergenGroupRepository.findById(groupId1).orElseThrow();

        SubstanceAllergenGroupAssignment assignment =
                SubstanceAllergenGroupAssignment.builder().substance(substance).allergenGroup(allergenGroup1).build();
        substanceAllergenGroupAssignmentRepository.saveAndFlush(assignment);

        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/allergen-group", substanceId).headers(headers))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE returns 401 when not authenticated")
    @Transactional
    void removeAllergenGroup_returns401_whenNotAuthenticated() throws Exception {
        // Given
        Substance substance = substanceRepository.findById(substanceId).orElseThrow();
        SubstanceAllergenGroup allergenGroup1 = allergenGroupRepository.findById(groupId1).orElseThrow();

        SubstanceAllergenGroupAssignment assignment =
                SubstanceAllergenGroupAssignment.builder().substance(substance).allergenGroup(allergenGroup1).build();
        substanceAllergenGroupAssignmentRepository.saveAndFlush(assignment);

        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/allergen-group", substanceId))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("DELETE returns 404 when substance not found")
    void removeAllergenGroup_returns404_whenSubstanceNotFound() throws Exception {
        // Given
        UUID nonExistentSubstanceId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/allergen-group", nonExistentSubstanceId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("DELETE returns 404 when no assignment found")
    void removeAllergenGroup_returns404_whenNoAssignmentFound() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/allergen-group", substanceId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }
}
