package com.genericsoftware.regplatform.core.service.referencedata;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.CarbonFootprintUnit;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateCarbonFootprintUnitRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CarbonFootprintUnitResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateCarbonFootprintUnitRequest;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.CarbonFootprintUnitRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Abstract base class for CarbonFootprintUnit service integration tests with comprehensive audit trail testing.
 *
 * <p>
 * Tests service-level business logic with real database persistence and authentication context. NO MOCKING - uses real
 * Spring beans, real repository, real audit mechanisms.
 * </p>
 *
 * <p>
 * Concrete implementations:
 * <ul>
 * <li>CarbonFootprintUnitServiceH2IT - runs against H2 in-memory database</li>
 * <li>CarbonFootprintUnitServicePostgresIT - runs against PostgreSQL TestContainer</li>
 * </ul>
 * </p>
 *
 * @since 1.0
 */
@DisplayName("CarbonFootprintUnit Service Integration Tests - Audit Trail Focus")
@Transactional
public abstract class CarbonFootprintUnitServiceAbstractIT {

    @Autowired
    protected RawMaterialReferenceDataService service;

    @Autowired
    protected CarbonFootprintUnitRepository repository;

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
        CreateCarbonFootprintUnitRequest request = new CreateCarbonFootprintUnitRequest("mg CO₂ / kg");

        // When
        CarbonFootprintUnitResponse response = service.createCarbonFootprintUnit(request);

        // Then - Verify response has audit fields
        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("mg CO₂ / kg");
        assertThat(response.createdDate()).isNotNull();
        assertThat(response.modifiedDate()).isNotNull();
        assertThat(response.createdBy()).isEqualTo("sysadmin");
        assertThat(response.modifiedBy()).isEqualTo("sysadmin");

        // Verify timestamps are approximately the same (creation)
        assertThat(response.createdDate()).isCloseTo(response.modifiedDate(),
                within(1, java.time.temporal.ChronoUnit.SECONDS));

        // Verify entity in database has correct audit fields
        CarbonFootprintUnit entity = repository.findById(response.id()).orElseThrow();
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
        CreateCarbonFootprintUnitRequest request = new CreateCarbonFootprintUnitRequest("kg CO₂ / kg");

        // When
        CarbonFootprintUnitResponse response = service.createCarbonFootprintUnit(request);

        // Then
        assertThat(response.createdBy()).isEqualTo("regaffairs");
        assertThat(response.modifiedBy()).isEqualTo("regaffairs");

        // Verify database
        CarbonFootprintUnit entity = repository.findById(response.id()).orElseThrow();
        assertThat(entity.getCreatedBy()).isEqualTo("regaffairs");
        assertThat(entity.getModifiedBy()).isEqualTo("regaffairs");
    }

    @Test
    @DisplayName("Create leaves audit fields null when no authentication (system operation)")
    void create_leavesAuditFieldsNull_when_noAuthentication() {
        // Given - No @WithMockUser annotation = no authentication context
        CreateCarbonFootprintUnitRequest request = new CreateCarbonFootprintUnitRequest("g CO₂ / kg");

        // When
        CarbonFootprintUnitResponse response = service.createCarbonFootprintUnit(request);

        // Then - Response has null audit fields (system operation)
        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("g CO₂ / kg");
        assertThat(response.createdDate()).isNull();
        assertThat(response.modifiedDate()).isNull();
        assertThat(response.createdBy()).isNull();
        assertThat(response.modifiedBy()).isNull();

        // Verify database entity also has null audit fields
        CarbonFootprintUnit entity = repository.findById(response.id()).orElseThrow();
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
    void update_preservesCreationAudit_when_authenticatedUserModifies() throws InterruptedException {
        // Given - Create entity as sysadmin
        CreateCarbonFootprintUnitRequest createRequest = new CreateCarbonFootprintUnitRequest("mg CO₂ / kg");
        CarbonFootprintUnitResponse created = service.createCarbonFootprintUnit(createRequest);

        ZonedDateTime originalCreatedDate = created.createdDate();
        String originalCreatedBy = created.createdBy();

        // Wait to ensure different timestamp
        Thread.sleep(100);

        // When - Update as same user
        UpdateCarbonFootprintUnitRequest updateRequest =
                new UpdateCarbonFootprintUnitRequest(Optional.of("g CO₂ / kg"), Optional.empty());
        CarbonFootprintUnitResponse updated = service.updateCarbonFootprintUnit(created.id(), updateRequest);

        // Then - Creation audit preserved, modification audit updated
        assertThat(updated.name()).isEqualTo("g CO₂ / kg");
        assertThat(updated.createdDate()).isEqualTo(originalCreatedDate); // Preserved
        assertThat(updated.createdBy()).isEqualTo(originalCreatedBy); // Preserved
        assertThat(updated.modifiedDate()).isAfter(originalCreatedDate); // Updated
        assertThat(updated.modifiedBy()).isEqualTo("sysadmin"); // Current user

        // Verify database entity
        CarbonFootprintUnit entity = repository.findById(updated.id()).orElseThrow();
        assertThat(entity.getCreatedDate()).isEqualTo(originalCreatedDate);
        assertThat(entity.getCreatedBy()).isEqualTo(originalCreatedBy);
        assertThat(entity.getModifiedDate()).isAfter(originalCreatedDate);
        assertThat(entity.getModifiedBy()).isEqualTo("sysadmin");
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("Update by same user updates modification audit correctly")
    void update_updatesByMe_when_sameUserModifies() throws InterruptedException {
        // Given - Create entity as sysadmin
        CreateCarbonFootprintUnitRequest createRequest = new CreateCarbonFootprintUnitRequest("kg CO₂ / kg");
        CarbonFootprintUnitResponse created = service.createCarbonFootprintUnit(createRequest);

        Thread.sleep(100);

        // When - Update as same user
        UpdateCarbonFootprintUnitRequest updateRequest =
                new UpdateCarbonFootprintUnitRequest(Optional.of("mg CO₂ / kg"), Optional.empty());
        CarbonFootprintUnitResponse updated = service.updateCarbonFootprintUnit(created.id(), updateRequest);

        // Then - Verify creation audit is preserved, modification audit updated
        assertThat(updated.createdBy()).isEqualTo("sysadmin");
        assertThat(updated.modifiedBy()).isEqualTo("sysadmin");
        assertThat(updated.createdDate()).isNotNull();
        assertThat(updated.modifiedDate()).isAfter(updated.createdDate());
    }

    // ========================================
    // Audit Trail Tests - Retrieval
    // ========================================

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("FindById returns entity with all audit fields")
    void findById_returnsEntityWithAuditFields_when_exists() {
        // Given - Create entity
        CreateCarbonFootprintUnitRequest createRequest = new CreateCarbonFootprintUnitRequest("g CO₂ / kg");
        CarbonFootprintUnitResponse created = service.createCarbonFootprintUnit(createRequest);

        // When - Retrieve by ID
        CarbonFootprintUnitResponse found = service.findCarbonFootprintUnitById(created.id());

        // Then - All audit fields present
        assertThat(found).isNotNull();
        assertThat(found.name()).isEqualTo("g CO₂ / kg");
        assertThat(found.createdDate()).isNotNull();
        assertThat(found.modifiedDate()).isNotNull();
        assertThat(found.createdBy()).isEqualTo("sysadmin");
        assertThat(found.modifiedBy()).isEqualTo("sysadmin");
    }

    @Test
    @DisplayName("FindById returns entity with null audit fields for system-created entities")
    void findById_returnsEntityWithNullAuditFields_when_systemCreated() {
        // Given - Create entity without authentication (system operation)
        CreateCarbonFootprintUnitRequest createRequest = new CreateCarbonFootprintUnitRequest("mol CO₂ / kg");
        CarbonFootprintUnitResponse created = service.createCarbonFootprintUnit(createRequest);

        // When - Retrieve by ID
        CarbonFootprintUnitResponse found = service.findCarbonFootprintUnitById(created.id());

        // Then - Audit fields are null
        assertThat(found).isNotNull();
        assertThat(found.name()).isEqualTo("mol CO₂ / kg");
        assertThat(found.createdDate()).isNull();
        assertThat(found.modifiedDate()).isNull();
        assertThat(found.createdBy()).isNull();
        assertThat(found.modifiedBy()).isNull();
    }
}
