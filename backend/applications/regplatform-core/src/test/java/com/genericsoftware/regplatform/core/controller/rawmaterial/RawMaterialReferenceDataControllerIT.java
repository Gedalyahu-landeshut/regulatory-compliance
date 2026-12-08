package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ProductType;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateProductTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateProductTypeRequest;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.ProductTypeRepository;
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
@DisplayName("RawMaterialReferenceDataController Integration Tests")
class RawMaterialReferenceDataControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductTypeRepository productTypeRepository;

    @BeforeEach
    @Transactional
    void setUp() {
        productTypeRepository.deleteAll();
    }

    @Nested
    @DisplayName("Product Type Operations")
    class ProductTypeOperations {
        @Test
        @DisplayName("Create returns 201 when authenticated as sysadmin")
        void create_ProductType_returns201_when_authenticatedAsSysadmin() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new CreateProductTypeRequest("Cream");

            // When & Then
            mockMvc.perform(post("/v1/reference-data/raw-materials/product-types").headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                    .andExpect(jsonPath("$.name").value("Cream")).andExpect(jsonPath("$.createdBy").value("sysadmin"));
        }

        @Test
        @DisplayName("Create returns 401 when not authenticated")
        void create_ProductType_returns401_when_notAuthenticated() throws Exception {
            // Given
            var request = new CreateProductTypeRequest("Cream");

            // When & Then
            mockMvc.perform(post("/v1/reference-data/raw-materials/product-types")
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Create returns 409 when product type name already exists")
        void create_ProductType_returns409_when_productTypeNameAlreadyExists() throws Exception {
            // Given
            productTypeRepository.save(ProductType.builder().name("Cream").build());
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new CreateProductTypeRequest("Cream");

            // When & Then
            mockMvc.perform(post("/v1/reference-data/raw-materials/product-types").headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"))
                    .andExpect(jsonPath("$.detail").value("Product type with name 'Cream' already exists"));
        }

        @Test
        @DisplayName("Create returns 400 when request is invalid")
        void create_ProductType_returns400_when_requestIsInvalid() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new CreateProductTypeRequest(""); // Invalid - empty name

            // When & Then
            mockMvc.perform(post("/v1/reference-data/raw-materials/product-types").headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation Failed"));
        }

        @Test
        @DisplayName("Create returns 400 when name is too short")
        void create_ProductType_returns400_when_nameIsTooShort() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new CreateProductTypeRequest("AB"); // Too short (min 3)

            // When & Then
            mockMvc.perform(post("/v1/reference-data/raw-materials/product-types").headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation Failed"));
        }

        @Test
        @DisplayName("FindById returns 200 when product type exists")
        void findById_returns200_when_productTypeExists() throws Exception {
            // Given
            ProductType saved = productTypeRepository.save(ProductType.builder().name("Cream").build());
            HttpHeaders headers = authHelper.sysadminHeaders();

            // When & Then
            mockMvc.perform(get("/v1/reference-data/raw-materials/product-types/{id}", saved.getId()).headers(headers))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Cream"))
                    .andExpect(jsonPath("$.id").value(saved.getId().toString()));
        }

        @Test
        @DisplayName("FindById returns 401 when not authenticated")
        void findById_returns401_when_notAuthenticated() throws Exception {
            // Given
            ProductType saved = productTypeRepository.save(ProductType.builder().name("Cream").build());

            // When & Then
            mockMvc.perform(get("/v1/reference-data/raw-materials/product-types/{id}", saved.getId()))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("FindById returns 404 when product type not found")
        void findById_returns404_when_productTypeNotFound() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            String nonExistentId = "00000000-0000-0000-0000-000000000000";

            // When & Then
            mockMvc.perform(get("/v1/reference-data/raw-materials/product-types/{id}", nonExistentId).headers(headers))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                    .andExpect(jsonPath("$.detail")
                            .value("Product type with ID '00000000-0000-0000-0000-000000000000' not found"));
        }

        @Test
        @DisplayName("FindAll returns 200 with paginated product types")
        void findAll_returns200_with_paginatedProductTypes() throws Exception {
            // Given
            productTypeRepository.save(ProductType.builder().name("Cream").build());
            productTypeRepository.save(ProductType.builder().name("Lotion").build());
            HttpHeaders headers = authHelper.sysadminHeaders();

            // When & Then
            mockMvc.perform(get("/v1/reference-data/raw-materials/product-types?page=0&size=20").headers(headers))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content.length()").value(2))
                    .andExpect(jsonPath("$.page.totalElements").value(2));
        }

        @Test
        @DisplayName("FindAll returns 401 when not authenticated")
        void findAll_returns401_when_notAuthenticated() throws Exception {
            // When & Then
            mockMvc.perform(get("/v1/reference-data/raw-materials/product-types")).andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("FindAll returns empty page when no product types exist")
        void findAll_returnsEmptyPage_when_noProductTypesExist() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();

            // When & Then
            mockMvc.perform(get("/v1/reference-data/raw-materials/product-types?page=0&size=20").headers(headers))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content.length()").value(0))
                    .andExpect(jsonPath("$.page.totalElements").value(0));
        }

        @Test
        @DisplayName("Update returns 200 when authenticated as sysadmin")
        void update_returns200_when_authenticatedAsSysadmin() throws Exception {
            // Given
            ProductType saved = productTypeRepository.save(ProductType.builder().name("Cream").build());
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new UpdateProductTypeRequest(Optional.of("Updated Cream"), Optional.empty());

            // When & Then
            mockMvc.perform(put("/v1/reference-data/raw-materials/product-types/{id}", saved.getId()).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Updated Cream"))
                    .andExpect(jsonPath("$.modifiedBy").value("sysadmin"));
        }

        @Test
        @DisplayName("Update returns 401 when not authenticated")
        void update_returns401_when_notAuthenticated() throws Exception {
            // Given
            ProductType saved = productTypeRepository.save(ProductType.builder().name("Cream").build());
            var request = new UpdateProductTypeRequest(Optional.of("Updated Cream"), Optional.empty());

            // When & Then
            mockMvc.perform(put("/v1/reference-data/raw-materials/product-types/{id}", saved.getId())
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Update returns 404 when product type not found")
        void update_returns404_when_productTypeNotFound() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            String nonExistentId = "00000000-0000-0000-0000-000000000000";
            var request = new UpdateProductTypeRequest(Optional.of("Updated Cream"), Optional.empty());

            // When & Then
            mockMvc.perform(put("/v1/reference-data/raw-materials/product-types/{id}", nonExistentId).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                    .andExpect(jsonPath("$.detail")
                            .value("Product type with ID '00000000-0000-0000-0000-000000000000' not found"));
        }

        @Test
        @DisplayName("Update returns 409 when new name already exists")
        void update_returns409_when_newNameAlreadyExists() throws Exception {
            // Given
            ProductType cream = productTypeRepository.save(ProductType.builder().name("Cream").build());
            ProductType lotion = productTypeRepository.save(ProductType.builder().name("Lotion").build());
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            var request = new UpdateProductTypeRequest(Optional.of("Cream"), Optional.empty()); // Try to rename lotion
                                                                                                // to cream

            // When & Then
            mockMvc.perform(put("/v1/reference-data/raw-materials/product-types/{id}", lotion.getId()).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"))
                    .andExpect(jsonPath("$.detail").value("Product type with name 'Cream' already exists"));
        }

        @Test
        @DisplayName("Delete returns 204 when authenticated as sysadmin")
        void delete_returns204_when_authenticatedAsSysadmin() throws Exception {
            // Given
            ProductType saved = productTypeRepository.save(ProductType.builder().name("Cream").build());
            HttpHeaders headers = authHelper.sysadminHeaders();

            // When & Then
            mockMvc.perform(
                    delete("/v1/reference-data/raw-materials/product-types/{id}", saved.getId()).headers(headers))
                    .andExpect(status().isNoContent());

            // Verify deletion
            assert !productTypeRepository.existsById(saved.getId());
        }

        @Test
        @DisplayName("Delete returns 401 when not authenticated")
        void delete_returns401_when_notAuthenticated() throws Exception {
            // Given
            ProductType saved = productTypeRepository.save(ProductType.builder().name("Cream").build());

            // When & Then
            mockMvc.perform(delete("/v1/reference-data/raw-materials/product-types/{id}", saved.getId()))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Delete returns 404 when product type not found")
        void delete_returns404_when_productTypeNotFound() throws Exception {
            // Given
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");
            String nonExistentId = "00000000-0000-0000-0000-000000000000";

            // When & Then
            mockMvc.perform(
                    delete("/v1/reference-data/raw-materials/product-types/{id}", nonExistentId).headers(headers))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                    .andExpect(jsonPath("$.detail")
                            .value("Product type with ID '00000000-0000-0000-0000-000000000000' not found"));
        }

        @Test
        @DisplayName("Update succeeds when using regaffairs user")
        void update_succeeds_when_usingRegaffairsUser() throws Exception {
            // Given
            ProductType saved = productTypeRepository.save(ProductType.builder().name("Cream").build());
            HttpHeaders headers = authHelper.regaffairsHeaders();
            headers.set("Accept-Language", "en");
            var request = new UpdateProductTypeRequest(Optional.of("Cosmetic Cream"), Optional.empty());

            // When & Then
            mockMvc.perform(put("/v1/reference-data/raw-materials/product-types/{id}", saved.getId()).headers(headers)
                    .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Cosmetic Cream"))
                    .andExpect(jsonPath("$.modifiedBy").value("regaffairs"));
        }
    }
}
