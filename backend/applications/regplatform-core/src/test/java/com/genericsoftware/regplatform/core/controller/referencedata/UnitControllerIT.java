package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.UnitType;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateUnitRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateUnitRequest;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitTypeRepository;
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
@DisplayName("Unit Controller Integration Tests")
class UnitControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UnitRepository repository;

    @Autowired
    private UnitTypeRepository unitTypeRepository;

    private UnitType weightType;
    private UnitType volumeType;

    @BeforeEach
    @Transactional
    void setUp() {
        repository.deleteAll();
        unitTypeRepository.deleteAll();
        weightType = unitTypeRepository.save(UnitType.builder().code("WEIGHT").name("Weight").build());
        volumeType = unitTypeRepository.save(UnitType.builder().code("VOLUME").name("Volume").build());
    }

    @Nested
    @DisplayName("Unit Operations")
    class UnitOperations {

        @Test
        @DisplayName("Create returns 201 when authenticated as sysadmin")
        void create_returns201_when_authenticatedAsSysadmin() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new CreateUnitRequest("Kg", "Kilogram", weightType.getId(), true);

            // When & Then
            mockMvc.perform(post("/v1/reference-data/units").headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isCreated())
                    .andExpect(header().exists("Location")).andExpect(jsonPath("$.code").value("Kg"))
                    .andExpect(jsonPath("$.name").value("Kilogram"))
                    .andExpect(jsonPath("$.unitTypeName").value("Weight"))
                    .andExpect(jsonPath("$.isDefault").value(true))
                    .andExpect(jsonPath("$.createdBy").value("sysadmin"));
        }

        @Test
        @DisplayName("Create returns 401 when not authenticated")
        void create_returns401_when_notAuthenticated() throws Exception {
            // Given
            var request = new CreateUnitRequest("Kg", "Kilogram", weightType.getId(), false);

            // When & Then
            mockMvc.perform(post("/v1/reference-data/units").contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Create returns 409 when unit code already exists")
        void create_returns409_when_unitCodeAlreadyExists() throws Exception {
            // Given
            repository.save(Unit.builder().code("Kg").name("Kilogram").unitType(weightType).isDefault(true).build());
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new CreateUnitRequest("Kg", "Kilogram", weightType.getId(), false);

            // When & Then
            mockMvc.perform(post("/v1/reference-data/units").headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isConflict())
                    .andExpect(jsonPath("$.title").value("Duplicate Resource"))
                    .andExpect(jsonPath("$.detail").value("Unit with code 'Kg' already exists"));
        }

        @Test
        @DisplayName("Create returns 400 when request is invalid")
        void create_returns400_when_requestIsInvalid() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new CreateUnitRequest("", "Kilogram", weightType.getId(), false); // Invalid - empty code

            // When & Then
            mockMvc.perform(post("/v1/reference-data/units").headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("Validation Failed"));
        }

        @Test
        @DisplayName("FindById returns 200 when unit exists")
        void findById_returns200_when_unitExists() throws Exception {
            // Given
            Unit saved = repository
                    .save(Unit.builder().code("Kg").name("Kilogram").unitType(weightType).isDefault(true).build());
            HttpHeaders headers = authHelper.sysadminHeaders();

            // When & Then
            mockMvc.perform(get("/v1/reference-data/units/{id}", saved.getId()).headers(headers))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.code").value("Kg"))
                    .andExpect(jsonPath("$.name").value("Kilogram"))
                    .andExpect(jsonPath("$.unitTypeName").value("Weight"))
                    .andExpect(jsonPath("$.isDefault").value(true))
                    .andExpect(jsonPath("$.id").value(saved.getId().toString()));
        }

        @Test
        @DisplayName("FindById returns 401 when not authenticated")
        void findById_returns401_when_notAuthenticated() throws Exception {
            // Given
            Unit saved = repository
                    .save(Unit.builder().code("Kg").name("Kilogram").unitType(weightType).isDefault(true).build());

            // When & Then
            mockMvc.perform(get("/v1/reference-data/units/{id}", saved.getId())).andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("FindById returns 404 when unit not found")
        void findById_returns404_when_unitNotFound() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            String nonExistentId = "00000000-0000-0000-0000-000000000000";

            // When & Then
            mockMvc.perform(get("/v1/reference-data/units/{id}", nonExistentId).headers(headers))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                    .andExpect(jsonPath("$.detail")
                            .value("Unit with ID '00000000-0000-0000-0000-000000000000' not found"));
        }

        @Test
        @DisplayName("FindAll returns 200 with paginated units")
        void findAll_returns200_with_paginatedUnits() throws Exception {
            // Given
            repository.save(Unit.builder().code("Kg").name("Kilogram").unitType(weightType).isDefault(true).build());
            repository.save(Unit.builder().code("L").name("Liter").unitType(volumeType).isDefault(true).build());
            HttpHeaders headers = authHelper.sysadminHeaders();

            // When & Then
            mockMvc.perform(get("/v1/reference-data/units?page=0&size=20").headers(headers)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray()).andExpect(jsonPath("$.content.length()").value(2))
                    .andExpect(jsonPath("$.page.totalElements").value(2));
        }

        @Test
        @DisplayName("FindAll returns 401 when not authenticated")
        void findAll_returns401_when_notAuthenticated() throws Exception {
            // When & Then
            mockMvc.perform(get("/v1/reference-data/units")).andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Update returns 200 when authenticated as sysadmin")
        void update_returns200_when_authenticatedAsSysadmin() throws Exception {
            // Given
            Unit saved = repository
                    .save(Unit.builder().code("Kg").name("Kilogram").unitType(weightType).isDefault(false).build());
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new UpdateUnitRequest(Optional.empty(), Optional.of("Updated Kilogram"), Optional.empty(),
                    Optional.empty(), Optional.empty());

            // When & Then
            mockMvc.perform(put("/v1/reference-data/units/{id}", saved.getId()).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Updated Kilogram"))
                    .andExpect(jsonPath("$.code").value("Kg")).andExpect(jsonPath("$.modifiedBy").value("sysadmin"));
        }

        @Test
        @DisplayName("Update returns 401 when not authenticated")
        void update_returns401_when_notAuthenticated() throws Exception {
            // Given
            Unit saved = repository
                    .save(Unit.builder().code("Kg").name("Kilogram").unitType(weightType).isDefault(false).build());
            var request = new UpdateUnitRequest(Optional.empty(), Optional.of("Updated Kilogram"), Optional.empty(),
                    Optional.empty(), Optional.empty());

            // When & Then
            mockMvc.perform(put("/v1/reference-data/units/{id}", saved.getId()).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Update returns 404 when unit not found")
        void update_returns404_when_unitNotFound() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            String nonExistentId = "00000000-0000-0000-0000-000000000000";
            var request = new UpdateUnitRequest(Optional.empty(), Optional.of("Updated Kilogram"), Optional.empty(),
                    Optional.empty(), Optional.empty());

            // When & Then
            mockMvc.perform(put("/v1/reference-data/units/{id}", nonExistentId).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
        }

        @Test
        @DisplayName("Update returns 409 when new code already exists for another unit")
        void update_returns409_when_newCodeAlreadyExists() throws Exception {
            // Given
            Unit unit1 = repository
                    .save(Unit.builder().code("Kg").name("Kilogram").unitType(weightType).isDefault(false).build());
            Unit unit2 = repository
                    .save(Unit.builder().code("G").name("Gram").unitType(weightType).isDefault(false).build());
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new UpdateUnitRequest(Optional.of("Kg"), Optional.empty(), Optional.empty(), Optional.empty(),
                    Optional.empty()); // Try
            // to
            // change
            // unit2's
            // code
            // to
            // unit1's
            // code

            // When & Then
            mockMvc.perform(put("/v1/reference-data/units/{id}", unit2.getId()).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"));
        }

        @Test
        @DisplayName("Delete returns 204 when authenticated as sysadmin")
        void delete_returns204_when_authenticatedAsSysadmin() throws Exception {
            // Given
            Unit saved = repository
                    .save(Unit.builder().code("Kg").name("Kilogram").unitType(weightType).isDefault(true).build());
            HttpHeaders headers = authHelper.sysadminHeaders();

            // When & Then
            mockMvc.perform(delete("/v1/reference-data/units/{id}", saved.getId()).headers(headers))
                    .andExpect(status().isNoContent());

            // Verify deletion
            mockMvc.perform(get("/v1/reference-data/units/{id}", saved.getId()).headers(headers))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Delete returns 401 when not authenticated")
        void delete_returns401_when_notAuthenticated() throws Exception {
            // Given
            Unit saved = repository
                    .save(Unit.builder().code("Kg").name("Kilogram").unitType(weightType).isDefault(true).build());

            // When & Then
            mockMvc.perform(delete("/v1/reference-data/units/{id}", saved.getId()))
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
            mockMvc.perform(delete("/v1/reference-data/units/{id}", nonExistentId).headers(headers))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
        }

        @Test
        @DisplayName("Create sets isDefault to false when isDefault is null")
        void create_setsIsDefaultToFalseWhen_isDefaultIsNull() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new CreateUnitRequest("Kg", "Kilogram", weightType.getId(), null);

            // When & Then
            mockMvc.perform(post("/v1/reference-data/units").headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isCreated())
                    .andExpect(jsonPath("$.isDefault").value(false));
        }

        @Test
        @DisplayName("Create unsets previous default when creating new default for same type")
        void create_unsetsPreviousDefault_whenCreatingNewDefaultForSameType() throws Exception {
            // Given
            Unit existingDefault = repository
                    .save(Unit.builder().code("Kg").name("Kilogram").unitType(weightType).isDefault(true).build());
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new CreateUnitRequest("G", "Gram", weightType.getId(), true);

            // When
            mockMvc.perform(post("/v1/reference-data/units").headers(headers).contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))).andExpect(status().isCreated());

            // Then - verify the new unit is default
            Unit newUnit = repository.findByCode("G").orElseThrow();
            assert newUnit.getIsDefault() == true;

            // And the old unit is no longer default
            Unit oldUnit = repository.findByCode("Kg").orElseThrow();
            assert oldUnit.getIsDefault() == false;
        }
    }
}
