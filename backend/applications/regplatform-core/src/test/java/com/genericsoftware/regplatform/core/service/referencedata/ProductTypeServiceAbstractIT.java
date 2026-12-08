package com.genericsoftware.regplatform.core.service.referencedata;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ProductType;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateProductTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.ProductTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateProductTypeRequest;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.ProductTypeRepository;
import com.genericsoftware.regplatform.core.util.DateTimeUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.mockStatic;

/**
 * Abstract base class for ProductType service integration tests with comprehensive audit trail testing.
 *
 * <p>
 * Tests service-level business logic with real database persistence and authentication context. NO MOCKING - uses real
 * Spring beans, real repository, real audit mechanisms.
 * </p>
 *
 * <p>
 * Concrete implementations:
 * <ul>
 * <li>ProductTypeServiceH2IT - runs against H2 in-memory database</li>
 * <li>ProductTypeServicePostgresIT - runs against PostgreSQL TestContainer</li>
 * </ul>
 * </p>
 *
 * @since 1.0
 */
@DisplayName("ProductType Service Integration Tests - Audit Trail Focus")
@Transactional
public abstract class ProductTypeServiceAbstractIT {

    @Autowired
    protected RawMaterialReferenceDataService service;

    @Autowired
    protected ProductTypeRepository repository;

    @AfterEach
    void tearDown() {
        repository.deleteAll();
    }

    // ========================================
    // Audit Trail Tests - Creation
    // ========================================

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("Create sets audit fields when authenticated as sysadmin")
    void create_setsAuditFields_when_authenticatedAsSysadmin() {
        // Given
        CreateProductTypeRequest request = new CreateProductTypeRequest("Cream");

        // When
        ProductTypeResponse response = service.createProductType(request);

        // Then - Verify response has audit fields
        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("Cream");
        assertThat(response.createdDate()).isNotNull();
        assertThat(response.modifiedDate()).isNotNull();
        assertThat(response.createdBy()).isEqualTo("sysadmin");
        assertThat(response.modifiedBy()).isEqualTo("sysadmin");

        // Verify timestamps are approximately the same (creation)
        assertThat(response.createdDate()).isCloseTo(response.modifiedDate(),
                within(1, java.time.temporal.ChronoUnit.SECONDS));

        // Verify entity in database has correct audit fields
        ProductType entity = repository.findById(response.id()).orElseThrow();
        assertThat(entity.getCreatedDate()).isNotNull();
        assertThat(entity.getModifiedDate()).isNotNull();
        assertThat(entity.getCreatedBy()).isEqualTo("sysadmin");
        assertThat(entity.getModifiedBy()).isEqualTo("sysadmin");

        // Verify UTC timezone
        assertThat(entity.getCreatedDate().getZone()).isEqualTo(ZoneId.of("UTC"));
        assertThat(entity.getModifiedDate().getZone()).isEqualTo(ZoneId.of("UTC"));
    }

    @Test
    @WithMockUser(username = "regaffairs")
    @DisplayName("Create sets audit fields when authenticated as regaffairs")
    void create_setsAuditFields_when_authenticatedAsRegaffairs() {
        // Given
        CreateProductTypeRequest request = new CreateProductTypeRequest("Lotion");

        // When
        ProductTypeResponse response = service.createProductType(request);

        // Then
        assertThat(response.createdBy()).isEqualTo("regaffairs");
        assertThat(response.modifiedBy()).isEqualTo("regaffairs");

        // Verify database
        ProductType entity = repository.findById(response.id()).orElseThrow();
        assertThat(entity.getCreatedBy()).isEqualTo("regaffairs");
        assertThat(entity.getModifiedBy()).isEqualTo("regaffairs");
    }

    @Test
    @DisplayName("Create leaves audit fields null when no authentication (system operation)")
    void create_leavesAuditFieldsNull_when_noAuthentication() {
        // Given - No @WithMockUser annotation = no authentication context
        CreateProductTypeRequest request = new CreateProductTypeRequest("Gel");

        // When
        ProductTypeResponse response = service.createProductType(request);

        // Then - Response has null audit fields (system operation)
        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("Gel");
        assertThat(response.createdDate()).isNull();
        assertThat(response.modifiedDate()).isNull();
        assertThat(response.createdBy()).isNull();
        assertThat(response.modifiedBy()).isNull();

        // Verify database entity also has null audit fields
        ProductType entity = repository.findById(response.id()).orElseThrow();
        assertThat(entity.getCreatedDate()).isNull();
        assertThat(entity.getModifiedDate()).isNull();
        assertThat(entity.getCreatedBy()).isNull();
        assertThat(entity.getModifiedBy()).isNull();
    }

    // ========================================
    // Audit Trail Tests - Updates
    // ========================================

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("Update preserves creation audit and updates modification audit")
    void update_preservesCreationAudit_when_authenticatedUserModifies() {
        // Given - Mock fixed timestamps for deterministic testing
        ZonedDateTime creationTime = ZonedDateTime.of(2025, 1, 1, 10, 0, 0, 0, ZoneId.of("UTC"));
        ZonedDateTime updateTime = ZonedDateTime.of(2025, 1, 1, 10, 1, 0, 0, ZoneId.of("UTC"));

        try (MockedStatic<DateTimeUtils> mockedStatic = mockStatic(DateTimeUtils.class)) {
            // Mock creation timestamp
            mockedStatic.when(DateTimeUtils::nowUtc).thenReturn(creationTime);

            // Create entity as sysadmin
            CreateProductTypeRequest createRequest = new CreateProductTypeRequest("Serum");
            ProductTypeResponse created = service.createProductType(createRequest);

            ZonedDateTime originalCreatedDate = created.createdDate();
            String originalCreatedBy = created.createdBy();

            // Mock update timestamp (1 minute later)
            mockedStatic.when(DateTimeUtils::nowUtc).thenReturn(updateTime);

            // When - Update as same user
            UpdateProductTypeRequest updateRequest =
                    new UpdateProductTypeRequest(Optional.of("Updated Serum"), Optional.empty());
            ProductTypeResponse updated = service.updateProductType(created.id(), updateRequest);

            // Then - Creation audit preserved, modification audit updated
            assertThat(updated.name()).isEqualTo("Updated Serum");
            assertThat(updated.createdDate()).isEqualTo(originalCreatedDate); // Preserved
            assertThat(updated.createdBy()).isEqualTo(originalCreatedBy); // Preserved
            assertThat(updated.modifiedDate()).isAfter(originalCreatedDate); // Updated
            assertThat(updated.modifiedBy()).isEqualTo("sysadmin"); // Current user

            // Verify database entity
            ProductType entity = repository.findById(updated.id()).orElseThrow();
            assertThat(entity.getCreatedDate()).isEqualTo(originalCreatedDate);
            assertThat(entity.getCreatedBy()).isEqualTo(originalCreatedBy);
            assertThat(entity.getModifiedDate()).isAfter(originalCreatedDate);
            assertThat(entity.getModifiedBy()).isEqualTo("sysadmin");
        }
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("Update by same user updates modification audit correctly")
    void update_updatesByMe_when_sameUserModifies() {
        // Given - Mock fixed timestamps for deterministic testing
        ZonedDateTime creationTime = ZonedDateTime.of(2025, 1, 1, 10, 0, 0, 0, ZoneId.of("UTC"));
        ZonedDateTime updateTime = ZonedDateTime.of(2025, 1, 1, 10, 1, 0, 0, ZoneId.of("UTC"));

        try (MockedStatic<DateTimeUtils> mockedStatic = mockStatic(DateTimeUtils.class)) {
            // Mock creation timestamp
            mockedStatic.when(DateTimeUtils::nowUtc).thenReturn(creationTime);

            // Create entity as sysadmin
            CreateProductTypeRequest createRequest = new CreateProductTypeRequest("Balm");
            ProductTypeResponse created = service.createProductType(createRequest);

            // Mock update timestamp (1 minute later)
            mockedStatic.when(DateTimeUtils::nowUtc).thenReturn(updateTime);

            // When - Update as same user
            UpdateProductTypeRequest updateRequest =
                    new UpdateProductTypeRequest(Optional.of("Updated Balm"), Optional.empty());
            ProductTypeResponse updated = service.updateProductType(created.id(), updateRequest);

            // Then - Verify creation audit is preserved, modification audit updated
            assertThat(updated.createdBy()).isEqualTo("sysadmin");
            assertThat(updated.modifiedBy()).isEqualTo("sysadmin");
            assertThat(updated.createdDate()).isNotNull();
            assertThat(updated.modifiedDate()).isAfter(updated.createdDate());
        }
    }

    // ========================================
    // Audit Trail Tests - Retrieval
    // ========================================

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("FindById returns entity with all audit fields")
    void findById_returnsEntityWithAuditFields_when_exists() {
        // Given - Create entity
        CreateProductTypeRequest createRequest = new CreateProductTypeRequest("Oil");
        ProductTypeResponse created = service.createProductType(createRequest);

        // When - Retrieve by ID
        ProductTypeResponse found = service.findProductTypeById(created.id());

        // Then - All audit fields present
        assertThat(found).isNotNull();
        assertThat(found.name()).isEqualTo("Oil");
        assertThat(found.createdDate()).isNotNull();
        assertThat(found.modifiedDate()).isNotNull();
        assertThat(found.createdBy()).isEqualTo("sysadmin");
        assertThat(found.modifiedBy()).isEqualTo("sysadmin");
    }

    @Test
    @DisplayName("FindById returns entity with null audit fields for system-created entities")
    void findById_returnsEntityWithNullAuditFields_when_systemCreated() {
        // Given - Create entity without authentication (system operation)
        CreateProductTypeRequest createRequest = new CreateProductTypeRequest("Foam");
        ProductTypeResponse created = service.createProductType(createRequest);

        // When - Retrieve by ID
        ProductTypeResponse found = service.findProductTypeById(created.id());

        // Then - Audit fields are null
        assertThat(found).isNotNull();
        assertThat(found.name()).isEqualTo("Foam");
        assertThat(found.createdDate()).isNull();
        assertThat(found.modifiedDate()).isNull();
        assertThat(found.createdBy()).isNull();
        assertThat(found.modifiedBy()).isNull();
    }
}
