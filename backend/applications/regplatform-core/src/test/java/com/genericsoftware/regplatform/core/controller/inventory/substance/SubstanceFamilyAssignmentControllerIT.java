package com.genericsoftware.regplatform.core.controller.inventory.substance;

import com.genericsoftware.regplatform.core.config.KeycloakPostgresIntegrationTest;
import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceFamilyAssignment;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFamily;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
import com.genericsoftware.regplatform.core.repository.inventory.RegulatoryNoteRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceClassAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceFamilyAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceFamilyRepository;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for SubstanceFamilyAssignmentController.
 *
 * <p>
 * Tests CRUD operations for many-to-many substance family relationships with authentication and error scenarios. Uses
 * the new list-based API: GET (list), PUT (update with diff logic), DELETE (remove all).
 *
 * @since 1.0
 */
@KeycloakPostgresIntegrationTest
@DisplayName("SubstanceFamilyAssignmentController Integration Tests")
class SubstanceFamilyAssignmentControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SubstanceRepository substanceRepository;

    @Autowired
    private SubstanceFamilyRepository substanceFamilyRepository;

    @Autowired
    private SubstanceFamilyAssignmentRepository substanceFamilyAssignmentRepository;

    @Autowired
    private SubstanceClassAssignmentRepository substanceClassRepository;

    @Autowired
    private RegulatoryNoteRepository regulatoryNoteRepository;

    @Autowired
    private InciRepository inciRepository;

    private UUID substanceId;
    private UUID familyId1;
    private UUID familyId2;
    private UUID familyId3;

    @BeforeEach
    void setUp() {
        // Delete in correct order to avoid foreign key constraint violations
        substanceFamilyAssignmentRepository.deleteAll();
        substanceClassRepository.deleteAll();
        regulatoryNoteRepository.deleteAll();
        substanceRepository.deleteAll();
        substanceFamilyRepository.deleteAll();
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

        // Create test families with unique names to avoid constraint violations
        SubstanceFamily family1 = SubstanceFamily.builder().name("Emollients-" + uniqueSuffix).build();
        family1 = substanceFamilyRepository.save(family1);
        familyId1 = family1.getId();

        SubstanceFamily family2 = SubstanceFamily.builder().name("Surfactants-" + uniqueSuffix).build();
        family2 = substanceFamilyRepository.save(family2);
        familyId2 = family2.getId();

        SubstanceFamily family3 = SubstanceFamily.builder().name("Preservatives-" + uniqueSuffix).build();
        family3 = substanceFamilyRepository.save(family3);
        familyId3 = family3.getId();
    }

    @Test
    @DisplayName("PUT creates assignments and returns 200 with list when authenticated")
    void updateFamilyAssignments_returns200WithList_whenCreatingNewAssignments() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String requestBody = """
                {
                    "familyIds": ["%s", "%s"]
                }
                """.formatted(familyId1, familyId2);

        // When & Then
        mockMvc.perform(put("/v1/substances/{substanceId}/family", substanceId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(requestBody)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].substanceId").value(substanceId.toString()))
                .andExpect(jsonPath("$[1].substanceId").value(substanceId.toString()));
    }

    @Test
    @DisplayName("PUT returns 401 when not authenticated")
    void updateFamilyAssignments_returns401_whenNotAuthenticated() throws Exception {
        // Given
        String requestBody = """
                {
                    "familyIds": ["%s"]
                }
                """.formatted(familyId1);

        // When & Then
        mockMvc.perform(put("/v1/substances/{substanceId}/family", substanceId).contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("PUT returns 404 when substance not found")
    void updateFamilyAssignments_returns404_whenSubstanceNotFound() throws Exception {
        // Given
        UUID nonExistentSubstanceId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String requestBody = """
                {
                    "familyIds": ["%s"]
                }
                """.formatted(familyId1);

        // When & Then
        mockMvc.perform(put("/v1/substances/{substanceId}/family", nonExistentSubstanceId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(requestBody)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("PUT returns 404 when family not found")
    void updateFamilyAssignments_returns404_whenFamilyNotFound() throws Exception {
        // Given
        UUID nonExistentFamilyId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String requestBody = """
                {
                    "familyIds": ["%s"]
                }
                """.formatted(nonExistentFamilyId);

        // When & Then
        mockMvc.perform(put("/v1/substances/{substanceId}/family", substanceId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(requestBody)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("PUT replaces existing assignments using diff logic")
    @Transactional
    void updateFamilyAssignments_replacesExisting_whenAssignmentsAlreadyExist() throws Exception {
        // Given - Create initial assignments (family1 and family2)
        Substance substance = substanceRepository.findById(substanceId).orElseThrow();
        SubstanceFamily family1 = substanceFamilyRepository.findById(familyId1).orElseThrow();
        SubstanceFamily family2 = substanceFamilyRepository.findById(familyId2).orElseThrow();

        substanceFamilyAssignmentRepository.saveAndFlush(
                SubstanceFamilyAssignment.builder().substance(substance).substanceFamily(family1).build());
        substanceFamilyAssignmentRepository.saveAndFlush(
                SubstanceFamilyAssignment.builder().substance(substance).substanceFamily(family2).build());

        // When - Update to replace with family2 and family3 (removes family1, keeps family2, adds family3)
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String requestBody = """
                {
                    "familyIds": ["%s", "%s"]
                }
                """.formatted(familyId2, familyId3);

        // Then
        mockMvc.perform(put("/v1/substances/{substanceId}/family", substanceId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(requestBody)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[?(@.familyId == '%s')]", familyId2.toString()).exists())
                .andExpect(jsonPath("$[?(@.familyId == '%s')]", familyId3.toString()).exists());
    }

    @Test
    @DisplayName("PUT removes all assignments when empty list provided")
    @Transactional
    void updateFamilyAssignments_removesAll_whenEmptyListProvided() throws Exception {
        // Given - Create initial assignments (family1 and family2)
        Substance substance = substanceRepository.findById(substanceId).orElseThrow();
        SubstanceFamily family1 = substanceFamilyRepository.findById(familyId1).orElseThrow();
        SubstanceFamily family2 = substanceFamilyRepository.findById(familyId2).orElseThrow();

        substanceFamilyAssignmentRepository.saveAndFlush(
                SubstanceFamilyAssignment.builder().substance(substance).substanceFamily(family1).build());
        substanceFamilyAssignmentRepository.saveAndFlush(
                SubstanceFamilyAssignment.builder().substance(substance).substanceFamily(family2).build());

        // Verify initial state: 2 assignments exist
        assertThat(substanceFamilyAssignmentRepository.findBySubstanceId(substanceId)).hasSize(2);

        // When - Update with empty list to clear all assignments
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String requestBody = """
                {
                    "familyIds": []
                }
                """;

        // Then - Expect 200 OK with empty array response
        mockMvc.perform(put("/v1/substances/{substanceId}/family", substanceId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(requestBody)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        // Verify all assignments were removed
        assertThat(substanceFamilyAssignmentRepository.findBySubstanceId(substanceId)).isEmpty();
    }

    @Test
    @DisplayName("GET returns assignments with 200 when assignments exist")
    @Transactional
    void getFamilyAssignments_returns200WithList_whenAssignmentsExist() throws Exception {
        // Given
        Substance substance = substanceRepository.findById(substanceId).orElseThrow();
        SubstanceFamily family1 = substanceFamilyRepository.findById(familyId1).orElseThrow();
        SubstanceFamily family2 = substanceFamilyRepository.findById(familyId2).orElseThrow();

        substanceFamilyAssignmentRepository.saveAndFlush(
                SubstanceFamilyAssignment.builder().substance(substance).substanceFamily(family1).build());
        substanceFamilyAssignmentRepository.saveAndFlush(
                SubstanceFamilyAssignment.builder().substance(substance).substanceFamily(family2).build());

        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/family", substanceId).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].substanceId").value(substanceId.toString()))
                .andExpect(jsonPath("$[1].substanceId").value(substanceId.toString()));
    }

    @Test
    @DisplayName("GET returns 401 when not authenticated")
    void getFamilyAssignments_returns401_whenNotAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/family", substanceId)).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET returns 404 when substance not found")
    void getFamilyAssignments_returns404_whenSubstanceNotFound() throws Exception {
        // Given
        UUID nonExistentSubstanceId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/family", nonExistentSubstanceId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("GET returns empty list with 200 when no assignments exist")
    void getFamilyAssignments_returns200WithEmptyList_whenNoAssignments() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/family", substanceId).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("DELETE removes all assignments and returns 204")
    @Transactional
    void removeFamilyAssignments_returns204_whenSuccessfullyDeleted() throws Exception {
        // Given
        Substance substance = substanceRepository.findById(substanceId).orElseThrow();
        SubstanceFamily family1 = substanceFamilyRepository.findById(familyId1).orElseThrow();
        SubstanceFamily family2 = substanceFamilyRepository.findById(familyId2).orElseThrow();

        substanceFamilyAssignmentRepository.saveAndFlush(
                SubstanceFamilyAssignment.builder().substance(substance).substanceFamily(family1).build());
        substanceFamilyAssignmentRepository.saveAndFlush(
                SubstanceFamilyAssignment.builder().substance(substance).substanceFamily(family2).build());

        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/family", substanceId).headers(headers))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE returns 401 when not authenticated")
    @Transactional
    void removeFamilyAssignments_returns401_whenNotAuthenticated() throws Exception {
        // Given
        Substance substance = substanceRepository.findById(substanceId).orElseThrow();
        SubstanceFamily family1 = substanceFamilyRepository.findById(familyId1).orElseThrow();

        substanceFamilyAssignmentRepository.saveAndFlush(
                SubstanceFamilyAssignment.builder().substance(substance).substanceFamily(family1).build());

        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/family", substanceId))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("DELETE returns 404 when substance not found")
    void removeFamilyAssignments_returns404_whenSubstanceNotFound() throws Exception {
        // Given
        UUID nonExistentSubstanceId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/family", nonExistentSubstanceId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }
}
