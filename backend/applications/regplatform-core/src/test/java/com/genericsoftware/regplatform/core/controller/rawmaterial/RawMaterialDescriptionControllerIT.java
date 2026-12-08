package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ProductType;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialDescription;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialDescriptionRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialDescriptionRequest;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.ProductTypeRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialDescriptionRepository;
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

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@KeycloakBatchH2IntegrationTest
@DisplayName("RawMaterialDescriptionController Integration Tests")
class RawMaterialDescriptionControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RawMaterialDescriptionRepository descriptionRepository;

    @Autowired
    private RawMaterialRepository rawMaterialRepository;

    @Autowired
    private ProductTypeRepository productTypeRepository;

    private RawMaterial testRawMaterial;
    private ProductType testProductType;

    @BeforeEach
    @Transactional
    void setUp() {
        descriptionRepository.deleteAll();
        rawMaterialRepository.deleteAll();
        productTypeRepository.deleteAll();

        // Create test raw material
        testRawMaterial = RawMaterial.builder().commercialName("Test Raw Material").build();
        testRawMaterial = rawMaterialRepository.save(testRawMaterial);

        // Create test product type
        testProductType = ProductType.builder().name("Test Product Type").build();
        testProductType = productTypeRepository.save(testProductType);
    }

    @Test
    @DisplayName("Create returns 201 when authenticated as sysadmin")
    void create_returns201_when_authenticatedAsSysadmin() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateRawMaterialDescriptionRequest("Test description", testProductType.getId(),
                LocalDate.of(2025, 1, 1));

        // When & Then
        mockMvc.perform(post("/v1/raw-materials/{rawMaterialId}/descriptions", testRawMaterial.getId()).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.description").value("Test description"))
                .andExpect(jsonPath("$.productTypeName").value("Test Product Type"))
                .andExpect(jsonPath("$.createdBy").value("sysadmin"));
    }

    @Test
    @DisplayName("Create returns 401 when not authenticated")
    void create_returns401_when_notAuthenticated() throws Exception {
        // Given
        var request = new CreateRawMaterialDescriptionRequest("Test description", testProductType.getId(),
                LocalDate.of(2025, 1, 1));

        // When & Then
        mockMvc.perform(post("/v1/raw-materials/{rawMaterialId}/descriptions", testRawMaterial.getId())
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Create returns 409 when description already exists for raw material")
    void create_returns409_when_descriptionAlreadyExists() throws Exception {
        // Given
        RawMaterialDescription existing = RawMaterialDescription.builder().rawMaterialId(testRawMaterial.getId())
                .description("Existing description").productType(testProductType).launchDate(LocalDate.of(2025, 1, 1))
                .build();
        descriptionRepository.save(existing);

        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateRawMaterialDescriptionRequest("New description", testProductType.getId(),
                LocalDate.of(2025, 1, 1));

        // When & Then
        mockMvc.perform(post("/v1/raw-materials/{rawMaterialId}/descriptions", testRawMaterial.getId()).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"))
                .andExpect(jsonPath("$.detail")
                        .value("Description already exists for raw material ID '" + testRawMaterial.getId() + "'"));
    }

    @Test
    @DisplayName("Create returns 404 when raw material not found")
    void create_returns404_when_rawMaterialNotFound() throws Exception {
        // Given
        UUID nonExistentRawMaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateRawMaterialDescriptionRequest("Test description", testProductType.getId(),
                LocalDate.of(2025, 1, 1));

        // When & Then
        mockMvc.perform(
                post("/v1/raw-materials/{rawMaterialId}/descriptions", nonExistentRawMaterialId).headers(headers)
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.detail")
                        .value("Raw material with ID '" + nonExistentRawMaterialId + "' not found"));
    }

    @Test
    @DisplayName("Create returns 404 when product type not found")
    void create_returns404_when_productTypeNotFound() throws Exception {
        // Given
        UUID nonExistentProductTypeId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateRawMaterialDescriptionRequest("Test description", nonExistentProductTypeId,
                LocalDate.of(2025, 1, 1));

        // When & Then
        mockMvc.perform(post("/v1/raw-materials/{rawMaterialId}/descriptions", testRawMaterial.getId()).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.detail")
                        .value("Product type with ID '" + nonExistentProductTypeId + "' not found"));
    }

    @Test
    @DisplayName("FindByRawMaterialId returns 200 when description exists")
    void findByRawMaterialId_returns200_when_descriptionExists() throws Exception {
        // Given
        RawMaterialDescription description =
                RawMaterialDescription.builder().rawMaterialId(testRawMaterial.getId()).description("Test description")
                        .productType(testProductType).launchDate(LocalDate.of(2025, 1, 1)).build();
        descriptionRepository.save(description);

        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/raw-materials/{rawMaterialId}/descriptions", testRawMaterial.getId()).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.description").value("Test description"))
                .andExpect(jsonPath("$.productTypeId").value(testProductType.getId().toString()));
    }

    @Test
    @DisplayName("FindByRawMaterialId returns 401 when not authenticated")
    void findByRawMaterialId_returns401_when_notAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(get("/v1/raw-materials/{rawMaterialId}/descriptions", testRawMaterial.getId()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("FindByRawMaterialId returns 404 when description not found")
    void findByRawMaterialId_returns404_when_descriptionNotFound() throws Exception {
        // Given
        UUID nonExistentRawMaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(
                get("/v1/raw-materials/{rawMaterialId}/descriptions", nonExistentRawMaterialId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.detail")
                        .value("Description not found for raw material ID '" + nonExistentRawMaterialId + "'"));
    }

    @Test
    @DisplayName("Update returns 200 when authenticated as sysadmin")
    void update_returns200_when_authenticatedAsSysadmin() throws Exception {
        // Given
        RawMaterialDescription description = RawMaterialDescription.builder().rawMaterialId(testRawMaterial.getId())
                .description("Original description").productType(testProductType).launchDate(LocalDate.of(2025, 1, 1))
                .build();
        descriptionRepository.save(description);

        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateRawMaterialDescriptionRequest(Optional.of("Updated description"), Optional.empty(),
                Optional.empty());

        // When & Then
        mockMvc.perform(put("/v1/raw-materials/{rawMaterialId}/descriptions", testRawMaterial.getId()).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.description").value("Updated description"))
                .andExpect(jsonPath("$.modifiedBy").value("sysadmin"));
    }

    @Test
    @DisplayName("Update returns 401 when not authenticated")
    void update_returns401_when_notAuthenticated() throws Exception {
        // Given
        RawMaterialDescription description = RawMaterialDescription.builder().rawMaterialId(testRawMaterial.getId())
                .description("Original description").productType(testProductType).launchDate(LocalDate.of(2025, 1, 1))
                .build();
        descriptionRepository.save(description);

        var request = new UpdateRawMaterialDescriptionRequest(Optional.of("Updated description"), Optional.empty(),
                Optional.empty());

        // When & Then
        mockMvc.perform(put("/v1/raw-materials/{rawMaterialId}/descriptions", testRawMaterial.getId())
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Update returns 404 when description not found")
    void update_returns404_when_descriptionNotFound() throws Exception {
        // Given
        UUID nonExistentRawMaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateRawMaterialDescriptionRequest(Optional.of("Updated description"), Optional.empty(),
                Optional.empty());

        // When & Then
        mockMvc.perform(put("/v1/raw-materials/{rawMaterialId}/descriptions", nonExistentRawMaterialId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.detail")
                        .value("Description not found for raw material ID '" + nonExistentRawMaterialId + "'"));
    }

    @Test
    @DisplayName("Update returns 404 when product type not found")
    void update_returns404_when_productTypeNotFound() throws Exception {
        // Given
        RawMaterialDescription description = RawMaterialDescription.builder().rawMaterialId(testRawMaterial.getId())
                .description("Original description").productType(testProductType).launchDate(LocalDate.of(2025, 1, 1))
                .build();
        descriptionRepository.save(description);

        UUID nonExistentProductTypeId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateRawMaterialDescriptionRequest(Optional.empty(), Optional.of(nonExistentProductTypeId),
                Optional.empty());

        // When & Then
        mockMvc.perform(put("/v1/raw-materials/{rawMaterialId}/descriptions", testRawMaterial.getId()).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.detail")
                        .value("Product type with ID '" + nonExistentProductTypeId + "' not found"));
    }

    @Test
    @DisplayName("Delete returns 204 when authenticated as sysadmin")
    void delete_returns204_when_authenticatedAsSysadmin() throws Exception {
        // Given
        RawMaterialDescription description =
                RawMaterialDescription.builder().rawMaterialId(testRawMaterial.getId()).description("Test description")
                        .productType(testProductType).launchDate(LocalDate.of(2025, 1, 1)).build();
        descriptionRepository.save(description);

        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(
                delete("/v1/raw-materials/{rawMaterialId}/descriptions", testRawMaterial.getId()).headers(headers))
                .andExpect(status().isNoContent());

        // Verify deletion
        assert !descriptionRepository.existsById(testRawMaterial.getId());
    }

    @Test
    @DisplayName("Delete returns 401 when not authenticated")
    void delete_returns401_when_notAuthenticated() throws Exception {
        // Given
        RawMaterialDescription description =
                RawMaterialDescription.builder().rawMaterialId(testRawMaterial.getId()).description("Test description")
                        .productType(testProductType).launchDate(LocalDate.of(2025, 1, 1)).build();
        descriptionRepository.save(description);

        // When & Then
        mockMvc.perform(delete("/v1/raw-materials/{rawMaterialId}/descriptions", testRawMaterial.getId()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Delete returns 404 when description not found")
    void delete_returns404_when_descriptionNotFound() throws Exception {
        // Given
        UUID nonExistentRawMaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(
                delete("/v1/raw-materials/{rawMaterialId}/descriptions", nonExistentRawMaterialId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.detail")
                        .value("Description not found for raw material ID '" + nonExistentRawMaterialId + "'"));
    }

    @Test
    @DisplayName("Update succeeds when using regaffairs user")
    void update_succeeds_when_usingRegaffairsUser() throws Exception {
        // Given
        RawMaterialDescription description = RawMaterialDescription.builder().rawMaterialId(testRawMaterial.getId())
                .description("Original description").productType(testProductType).launchDate(LocalDate.of(2025, 1, 1))
                .build();
        descriptionRepository.save(description);

        HttpHeaders headers = authHelper.regaffairsHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateRawMaterialDescriptionRequest(Optional.of("Updated by regaffairs"), Optional.empty(),
                Optional.empty());

        // When & Then
        mockMvc.perform(put("/v1/raw-materials/{rawMaterialId}/descriptions", testRawMaterial.getId()).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.description").value("Updated by regaffairs"))
                .andExpect(jsonPath("$.modifiedBy").value("regaffairs"));
    }
}
