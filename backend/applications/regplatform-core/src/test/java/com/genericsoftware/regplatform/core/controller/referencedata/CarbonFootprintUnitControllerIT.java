package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.CarbonFootprintUnit;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateCarbonFootprintUnitRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateCarbonFootprintUnitRequest;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.CarbonFootprintUnitRepository;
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

import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@KeycloakBatchH2IntegrationTest
@DisplayName("CarbonFootprintUnit Controller Integration Tests")
class CarbonFootprintUnitControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CarbonFootprintUnitRepository repository;

    @BeforeEach
    @Transactional
    void setUp() {
        repository.deleteAll();
    }

    @Nested
    @DisplayName("CarbonFootprintUnit Operations")
    class CarbonFootprintUnitOperations {

        @Test
        @DisplayName("Create returns 201 when authenticated as sysadmin")
        void create_returns201_when_authenticatedAsSysadmin() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new CreateCarbonFootprintUnitRequest("mg CO₂ / kg");

            // When & Then
            mockMvc.perform(post("/v1/reference-data/raw-materials/carbon-footprint-units").headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                    .andExpect(jsonPath("$.name").value("mg CO₂ / kg"))
                    .andExpect(jsonPath("$.createdBy").value("sysadmin"));
        }

        @Test
        @DisplayName("Create returns 401 when not authenticated")
        void create_returns401_when_notAuthenticated() throws Exception {
            // Given
            var request = new CreateCarbonFootprintUnitRequest("mg CO₂ / kg");

            // When & Then
            mockMvc.perform(post("/v1/reference-data/raw-materials/carbon-footprint-units")
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Create returns 409 when unit name already exists")
        void create_returns409_when_unitNameAlreadyExists() throws Exception {
            // Given
            repository.save(CarbonFootprintUnit.builder().name("mg CO₂ / kg").build());
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new CreateCarbonFootprintUnitRequest("mg CO₂ / kg");

            // When & Then
            mockMvc.perform(post("/v1/reference-data/raw-materials/carbon-footprint-units").headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"))
                    .andExpect(
                            jsonPath("$.detail").value("Carbon footprint unit with name 'mg CO₂ / kg' already exists"));
        }

        @Test
        @DisplayName("Create returns 400 when request is invalid")
        void create_returns400_when_requestIsInvalid() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new CreateCarbonFootprintUnitRequest(""); // Invalid - empty name

            // When & Then
            mockMvc.perform(post("/v1/reference-data/raw-materials/carbon-footprint-units").headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation Failed"));
        }

        @Test
        @DisplayName("FindById returns 200 when unit exists")
        void findById_returns200_when_unitExists() throws Exception {
            // Given
            CarbonFootprintUnit saved = repository.save(CarbonFootprintUnit.builder().name("mg CO₂ / kg").build());
            HttpHeaders headers = authHelper.sysadminHeaders();

            // When & Then
            mockMvc.perform(
                    get("/v1/reference-data/raw-materials/carbon-footprint-units/{id}", saved.getId()).headers(headers))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("mg CO₂ / kg"))
                    .andExpect(jsonPath("$.id").value(saved.getId().toString()));
        }

        @Test
        @DisplayName("FindById returns 401 when not authenticated")
        void findById_returns401_when_notAuthenticated() throws Exception {
            // Given
            CarbonFootprintUnit saved = repository.save(CarbonFootprintUnit.builder().name("mg CO₂ / kg").build());

            // When & Then
            mockMvc.perform(get("/v1/reference-data/raw-materials/carbon-footprint-units/{id}", saved.getId()))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("FindById returns 404 when unit not found")
        void findById_returns404_when_unitNotFound() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            String nonExistentId = "00000000-0000-0000-0000-000000000000";

            // When & Then
            mockMvc.perform(
                    get("/v1/reference-data/raw-materials/carbon-footprint-units/{id}", nonExistentId).headers(headers))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                    .andExpect(jsonPath("$.detail")
                            .value("Carbon footprint unit with ID '00000000-0000-0000-0000-000000000000' not found"));
        }

        @Test
        @DisplayName("FindAll returns 200 with paginated units")
        void findAll_returns200_with_paginatedUnits() throws Exception {
            // Given
            repository.save(CarbonFootprintUnit.builder().name("mg CO₂ / kg").build());
            repository.save(CarbonFootprintUnit.builder().name("kg CO₂ / kg").build());
            HttpHeaders headers = authHelper.sysadminHeaders();

            // When & Then
            mockMvc.perform(
                    get("/v1/reference-data/raw-materials/carbon-footprint-units?page=0&size=20").headers(headers))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content.length()").value(2))
                    .andExpect(jsonPath("$.page.totalElements").value(2));
        }

        @Test
        @DisplayName("FindAll returns 401 when not authenticated")
        void findAll_returns401_when_notAuthenticated() throws Exception {
            // When & Then
            mockMvc.perform(get("/v1/reference-data/raw-materials/carbon-footprint-units"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Update returns 200 when authenticated as sysadmin")
        void update_returns200_when_authenticatedAsSysadmin() throws Exception {
            // Given
            CarbonFootprintUnit saved = repository.save(CarbonFootprintUnit.builder().name("mg CO₂ / kg").build());
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new UpdateCarbonFootprintUnitRequest(Optional.of("kg CO₂ / kg"), Optional.empty());

            // When & Then
            mockMvc.perform(
                    put("/v1/reference-data/raw-materials/carbon-footprint-units/{id}", saved.getId()).headers(headers)
                            .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("kg CO₂ / kg"))
                    .andExpect(jsonPath("$.modifiedBy").value("sysadmin"));
        }

        @Test
        @DisplayName("Update returns 401 when not authenticated")
        void update_returns401_when_notAuthenticated() throws Exception {
            // Given
            CarbonFootprintUnit saved = repository.save(CarbonFootprintUnit.builder().name("mg CO₂ / kg").build());
            var request = new UpdateCarbonFootprintUnitRequest(Optional.of("kg CO₂ / kg"), Optional.empty());

            // When & Then
            mockMvc.perform(put("/v1/reference-data/raw-materials/carbon-footprint-units/{id}", saved.getId())
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Update returns 404 when unit not found")
        void update_returns404_when_unitNotFound() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            String nonExistentId = "00000000-0000-0000-0000-000000000000";
            var request = new UpdateCarbonFootprintUnitRequest(Optional.of("kg CO₂ / kg"), Optional.empty());

            // When & Then
            mockMvc.perform(
                    put("/v1/reference-data/raw-materials/carbon-footprint-units/{id}", nonExistentId).headers(headers)
                            .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
        }

        @Test
        @DisplayName("Delete returns 204 when authenticated as sysadmin")
        void delete_returns204_when_authenticatedAsSysadmin() throws Exception {
            // Given
            CarbonFootprintUnit saved = repository.save(CarbonFootprintUnit.builder().name("mg CO₂ / kg").build());
            HttpHeaders headers = authHelper.sysadminHeaders();

            // When & Then
            mockMvc.perform(delete("/v1/reference-data/raw-materials/carbon-footprint-units/{id}", saved.getId())
                    .headers(headers)).andExpect(status().isNoContent());

            // Verify deletion
            mockMvc.perform(
                    get("/v1/reference-data/raw-materials/carbon-footprint-units/{id}", saved.getId()).headers(headers))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Delete returns 401 when not authenticated")
        void delete_returns401_when_notAuthenticated() throws Exception {
            // Given
            CarbonFootprintUnit saved = repository.save(CarbonFootprintUnit.builder().name("mg CO₂ / kg").build());

            // When & Then
            mockMvc.perform(delete("/v1/reference-data/raw-materials/carbon-footprint-units/{id}", saved.getId()))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Delete returns 404 when unit not found")
        void delete_returns404_when_unitNotFound() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            String nonExistentId = "00000000-0000-0000-0000-000000000000";

            // When & Then
            mockMvc.perform(delete("/v1/reference-data/raw-materials/carbon-footprint-units/{id}", nonExistentId)
                    .headers(headers)).andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.title").value("Resource Not Found"));
        }
    }
}
