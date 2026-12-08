package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.UsageAndStorageConditions;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateUsageAndStorageConditionsRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateUsageAndStorageConditionsRequest;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.UsageAndStorageConditionsRepository;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@KeycloakBatchH2IntegrationTest
@DisplayName("UsageAndStorageConditions Controller Integration Tests")
class UsageAndStorageConditionsControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RawMaterialRepository rawMaterialRepository;

    @Autowired
    private UsageAndStorageConditionsRepository conditionsRepository;

    private RawMaterial testRawMaterial;

    @BeforeEach
    @Transactional
    void setUp() {
        conditionsRepository.deleteAll();
        rawMaterialRepository.deleteAll();
        testRawMaterial = rawMaterialRepository.save(RawMaterial.builder().commercialName("Test Material").build());
    }

    @Nested
    @DisplayName("UsageAndStorageConditions Operations")
    class ConditionsOperations {

        @Test
        @DisplayName("Create returns 201 when authenticated")
        void create_returns201_when_authenticated() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new CreateUsageAndStorageConditionsRequest("Incompatible", "Guidance", "Storage", 24,
                    new BigDecimal("1.05"), "Soluble", new BigDecimal("0.50"), null, new BigDecimal("0.50"),
                    new BigDecimal("5.00"), "Disposal");

            // When & Then
            mockMvc.perform(
                    post("/v1/raw-materials/{rawMaterialId}/usage-storage", testRawMaterial.getId()).headers(headers)
                            .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                    .andExpect(jsonPath("$.incompatibility").value("Incompatible"))
                    .andExpect(jsonPath("$.createdBy").value("sysadmin"));
        }

        @Test
        @DisplayName("Create returns 401 when not authenticated")
        void create_returns401_when_notAuthenticated() throws Exception {
            // Given
            var request = new CreateUsageAndStorageConditionsRequest("Incompatible", "Guidance", "Storage", 24,
                    new BigDecimal("1.05"), "Soluble", new BigDecimal("0.50"), null, new BigDecimal("0.50"),
                    new BigDecimal("5.00"), "Disposal");

            // When & Then
            mockMvc.perform(post("/v1/raw-materials/{rawMaterialId}/usage-storage", testRawMaterial.getId())
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("FindById returns 200 when conditions exist")
        void findById_returns200_when_conditionsExist() throws Exception {
            // Given
            UsageAndStorageConditions saved =
                    conditionsRepository.save(UsageAndStorageConditions.builder().rawMaterialId(testRawMaterial.getId())
                            .incompatibility("Incompatible").density(new BigDecimal("1.05")).build());
            HttpHeaders headers = authHelper.sysadminHeaders();

            // When & Then
            mockMvc.perform(
                    get("/v1/raw-materials/{rawMaterialId}/usage-storage", testRawMaterial.getId()).headers(headers))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.incompatibility").value("Incompatible"))
                    .andExpect(jsonPath("$.rawMaterialId").value(testRawMaterial.getId().toString()));
        }

        @Test
        @DisplayName("FindById returns 401 when not authenticated")
        void findById_returns401_when_notAuthenticated() throws Exception {
            // When & Then
            mockMvc.perform(get("/v1/raw-materials/{rawMaterialId}/usage-storage", testRawMaterial.getId()))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("FindById returns 404 when conditions not found")
        void findById_returns404_when_conditionsNotFound() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");

            // When & Then
            mockMvc.perform(
                    get("/v1/raw-materials/{rawMaterialId}/usage-storage", testRawMaterial.getId()).headers(headers))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
        }

        @Test
        @DisplayName("Update returns 200 when authenticated")
        void update_returns200_when_authenticated() throws Exception {
            // Given
            conditionsRepository.save(UsageAndStorageConditions.builder().rawMaterialId(testRawMaterial.getId())
                    .incompatibility("Incompatible").build());
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new UpdateUsageAndStorageConditionsRequest(Optional.of("Updated"), Optional.empty(),
                    Optional.empty(), Optional.empty(), Optional.of(new BigDecimal("1.06")), Optional.empty(),
                    Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

            // When & Then
            mockMvc.perform(
                    put("/v1/raw-materials/{rawMaterialId}/usage-storage", testRawMaterial.getId()).headers(headers)
                            .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.incompatibility").value("Updated"))
                    .andExpect(jsonPath("$.modifiedBy").value("sysadmin"));
        }

        @Test
        @DisplayName("Delete returns 204 when authenticated")
        void delete_returns204_when_authenticated() throws Exception {
            // Given
            conditionsRepository.save(UsageAndStorageConditions.builder().rawMaterialId(testRawMaterial.getId())
                    .incompatibility("Incompatible").build());
            HttpHeaders headers = authHelper.sysadminHeaders();

            // When & Then
            mockMvc.perform(
                    delete("/v1/raw-materials/{rawMaterialId}/usage-storage", testRawMaterial.getId()).headers(headers))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("Delete returns 401 when not authenticated")
        void delete_returns401_when_notAuthenticated() throws Exception {
            // When & Then
            mockMvc.perform(delete("/v1/raw-materials/{rawMaterialId}/usage-storage", testRawMaterial.getId()))
                    .andExpect(status().isUnauthorized());
        }
    }
}
