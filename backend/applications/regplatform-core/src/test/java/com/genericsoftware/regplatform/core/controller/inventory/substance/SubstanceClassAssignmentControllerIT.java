package com.genericsoftware.regplatform.core.controller.inventory.substance;

import com.genericsoftware.regplatform.core.config.KeycloakPostgresIntegrationTest;
import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceClassAssignment;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceClass;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceClassAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceClassRepository;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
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
 * Integration tests for SubstanceClassAssignmentController.
 *
 * <p>
 * Tests CRUD operations for one-to-one substance class relationships with authentication and error scenarios.
 *
 * @since 1.0
 */
@KeycloakPostgresIntegrationTest
@DisplayName("SubstanceClassAssignmentController Integration Tests")
class SubstanceClassAssignmentControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SubstanceRepository substanceRepository;

    @Autowired
    private SubstanceClassRepository classRepository;

    @Autowired
    private SubstanceClassAssignmentRepository substanceClassRepository;

    @Autowired
    private InciRepository inciRepository;

    private UUID substanceId;
    private UUID classId;

    @BeforeEach
    void setUp() {
        substanceClassRepository.deleteAll();
        substanceRepository.deleteAll();
        classRepository.deleteAll();
        inciRepository.deleteAll();

        // Create test INCI objects with unique names to avoid constraint violations
        String uniqueSuffix = java.util.UUID.randomUUID().toString().substring(0, 8);
        Inci euInci = Inci.builder().name("EU-INCI-Test-" + uniqueSuffix).build();
        euInci = inciRepository.save(euInci);

        Inci usInci = Inci.builder().name("US-INCI-Test-" + uniqueSuffix).build();
        usInci = inciRepository.save(usInci);

        // Create test substance
        Substance substance = Substance.builder().euName(euInci).usName(usInci).build();
        substance = substanceRepository.save(substance);
        substanceId = substance.getId();

        // Create test class with unique name to avoid constraint violations
        SubstanceClass substanceClass = SubstanceClass.builder().name("Test Class-" + uniqueSuffix).build();
        substanceClass = classRepository.save(substanceClass);
        classId = substanceClass.getId();
    }

    @Test
    @DisplayName("PUT assigns class and returns 200 when authenticated as sysadmin")
    void assignClass_returns200_whenAuthenticatedAsSysadmin() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(put("/v1/substances/{substanceId}/class/{classId}", substanceId, classId).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.substanceId").value(substanceId.toString()))
                .andExpect(jsonPath("$.substanceClassId").value(classId.toString()));
    }

    @Test
    @DisplayName("PUT returns 401 when not authenticated")
    void assignClass_returns401_whenNotAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(put("/v1/substances/{substanceId}/class/{classId}", substanceId, classId))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("PUT returns 404 when substance not found")
    void assignClass_returns404_whenSubstanceNotFound() throws Exception {
        // Given
        UUID nonExistentSubstanceId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(
                put("/v1/substances/{substanceId}/class/{classId}", nonExistentSubstanceId, classId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("PUT returns 404 when class not found")
    void assignClass_returns404_whenClassNotFound() throws Exception {
        // Given
        UUID nonExistentClassId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(
                put("/v1/substances/{substanceId}/class/{classId}", substanceId, nonExistentClassId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("PUT replaces existing class assignment (upsert behavior)")
    @Transactional
    void assignClass_replacesExisting_whenClassAlreadyAssigned() throws Exception {
        // Given - First assignment - refetch entities to avoid detached state
        Substance freshSubstance = substanceRepository.findById(substanceId).orElseThrow();
        SubstanceClass freshClass = classRepository.findById(classId).orElseThrow();

        SubstanceClassAssignment existing =
                SubstanceClassAssignment.builder().substance(freshSubstance).substanceClass(freshClass).build();
        substanceClassRepository.saveAndFlush(existing);

        SubstanceClass newClass = SubstanceClass.builder()
                .name("New Class-" + java.util.UUID.randomUUID().toString().substring(0, 8)).build();
        newClass = classRepository.save(newClass);

        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then - Second assignment should replace the first (upsert)
        mockMvc.perform(
                put("/v1/substances/{substanceId}/class/{classId}", substanceId, newClass.getId()).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.substanceId").value(substanceId.toString()))
                .andExpect(jsonPath("$.substanceClassId").value(newClass.getId().toString()));
    }

    @Test
    @DisplayName("GET returns 200 when class exists")
    @Transactional
    void getClass_returns200_whenClassExists() throws Exception {
        // Given
        Substance substance = substanceRepository.findById(substanceId).orElseThrow();
        SubstanceClass substanceClass = classRepository.findById(classId).orElseThrow();

        SubstanceClassAssignment assignment =
                SubstanceClassAssignment.builder().substance(substance).substanceClass(substanceClass).build();
        substanceClassRepository.saveAndFlush(assignment);

        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/class", substanceId).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.substanceId").value(substanceId.toString()))
                .andExpect(jsonPath("$.substanceClassId").value(classId.toString()));
    }

    @Test
    @DisplayName("GET returns 404 when substance not found")
    void getClass_returns404_whenSubstanceNotFound() throws Exception {
        // Given
        UUID nonExistentSubstanceId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/class", nonExistentSubstanceId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("GET returns 404 when no class assigned")
    void getClass_returns404_whenNoClassAssigned() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/class", substanceId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("PUT updates class and returns 200 when existing assignment present")
    @Transactional
    void updateClass_returns200_whenSuccessfullyUpdated() throws Exception {
        // Given
        Substance substance = substanceRepository.findById(substanceId).orElseThrow();
        SubstanceClass substanceClass = classRepository.findById(classId).orElseThrow();

        SubstanceClassAssignment existing =
                SubstanceClassAssignment.builder().substance(substance).substanceClass(substanceClass).build();
        substanceClassRepository.saveAndFlush(existing);

        SubstanceClass newClass = SubstanceClass.builder()
                .name("New Class-" + java.util.UUID.randomUUID().toString().substring(0, 8)).build();
        newClass = classRepository.save(newClass);

        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(
                put("/v1/substances/{substanceId}/class/{classId}", substanceId, newClass.getId()).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.substanceId").value(substanceId.toString()))
                .andExpect(jsonPath("$.substanceClassId").value(newClass.getId().toString()));
    }

    @Test
    @DisplayName("PUT returns 404 when substance not found for update")
    void updateClass_returns404_whenSubstanceNotFound() throws Exception {
        // Given
        UUID nonExistentSubstanceId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(
                put("/v1/substances/{substanceId}/class/{classId}", nonExistentSubstanceId, classId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("PUT returns 404 when class not found for update")
    @Transactional
    void updateClass_returns404_whenClassNotFound() throws Exception {
        // Given
        Substance substance = substanceRepository.findById(substanceId).orElseThrow();
        SubstanceClass substanceClass = classRepository.findById(classId).orElseThrow();

        SubstanceClassAssignment existing =
                SubstanceClassAssignment.builder().substance(substance).substanceClass(substanceClass).build();
        substanceClassRepository.saveAndFlush(existing);

        UUID nonExistentClassId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(
                put("/v1/substances/{substanceId}/class/{classId}", substanceId, nonExistentClassId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("DELETE removes class and returns 204")
    @Transactional
    void removeClass_returns204_whenSuccessfullyDeleted() throws Exception {
        // Given
        Substance substance = substanceRepository.findById(substanceId).orElseThrow();
        SubstanceClass substanceClass = classRepository.findById(classId).orElseThrow();

        SubstanceClassAssignment assignment =
                SubstanceClassAssignment.builder().substance(substance).substanceClass(substanceClass).build();
        substanceClassRepository.saveAndFlush(assignment);

        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/class", substanceId).headers(headers))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE returns 404 when substance not found")
    void removeClass_returns404_whenSubstanceNotFound() throws Exception {
        // Given
        UUID nonExistentSubstanceId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/class", nonExistentSubstanceId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("DELETE returns 404 when no class assigned")
    void removeClass_returns404_whenNoClassAssigned() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/class", substanceId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("DELETE returns 401 when not authenticated")
    @Transactional
    void removeClass_returns401_whenNotAuthenticated() throws Exception {
        // Given
        Substance substance = substanceRepository.findById(substanceId).orElseThrow();
        SubstanceClass substanceClass = classRepository.findById(classId).orElseThrow();

        SubstanceClassAssignment assignment =
                SubstanceClassAssignment.builder().substance(substance).substanceClass(substanceClass).build();
        substanceClassRepository.saveAndFlush(assignment);

        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/class", substanceId)).andExpect(status().isUnauthorized());
    }
}
