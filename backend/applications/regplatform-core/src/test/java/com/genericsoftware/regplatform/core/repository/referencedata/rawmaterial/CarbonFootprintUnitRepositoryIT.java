package com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.CarbonFootprintUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@Transactional
@DisplayName("CarbonFootprintUnitRepository Integration Tests")
public abstract class CarbonFootprintUnitRepositoryIT {

    @Autowired
    protected CarbonFootprintUnitRepository repository;

    protected CarbonFootprintUnit testEntity;
    protected UUID testId;

    @BeforeEach
    void setUp() {
        repository.deleteAll();

        testEntity = CarbonFootprintUnit.builder().name("mg CO₂ / kg").build();
    }

    @Test
    @DisplayName("Save persists carbon footprint unit when valid data")
    void save_persistsCarbonFootprintUnit_when_validData() {
        // When
        CarbonFootprintUnit saved = repository.save(testEntity);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("mg CO₂ / kg");
    }

    @Test
    @DisplayName("FindById returns carbon footprint unit when exists")
    void findById_returnsCarbonFootprintUnit_when_exists() {
        // Given
        CarbonFootprintUnit saved = repository.save(testEntity);

        // When
        Optional<CarbonFootprintUnit> found = repository.findById(saved.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("mg CO₂ / kg");
    }

    @Test
    @DisplayName("FindById returns empty when not exists")
    void findById_returnsEmpty_when_notExists() {
        // When
        Optional<CarbonFootprintUnit> found = repository.findById(UUID.randomUUID());

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("FindByName returns carbon footprint unit when exists")
    void findByName_returnsCarbonFootprintUnit_when_exists() {
        // Given
        repository.save(testEntity);

        // When
        Optional<CarbonFootprintUnit> found = repository.findByName("mg CO₂ / kg");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("mg CO₂ / kg");
    }

    @Test
    @DisplayName("FindByName returns empty when not exists")
    void findByName_returnsEmpty_when_notExists() {
        // When
        Optional<CarbonFootprintUnit> found = repository.findByName("NonExistent");

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("ExistsByName returns true when exists")
    void existsByName_returnsTrue_when_exists() {
        // Given
        repository.save(testEntity);

        // When
        boolean exists = repository.existsByName("mg CO₂ / kg");

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("ExistsByName returns false when not exists")
    void existsByName_returnsFalse_when_notExists() {
        // When
        boolean exists = repository.existsByName("NonExistent");

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("ExistsByNameAndIdNot returns true when name exists for different entity")
    void existsByNameAndIdNot_returnsTrue_when_nameExistsForDifferentEntity() {
        // Given
        CarbonFootprintUnit saved = repository.save(testEntity);
        UUID differentId = UUID.randomUUID();

        // When
        boolean exists = repository.existsByNameAndIdNot("mg CO₂ / kg", differentId);

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("ExistsByNameAndIdNot returns false when same entity")
    void existsByNameAndIdNot_returnsFalse_when_sameEntity() {
        // Given
        CarbonFootprintUnit saved = repository.save(testEntity);

        // When
        boolean exists = repository.existsByNameAndIdNot("mg CO₂ / kg", saved.getId());

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("ExistsByNameAndIdNot returns false when name not exists")
    void existsByNameAndIdNot_returnsFalse_when_nameNotExists() {
        // When
        boolean exists = repository.existsByNameAndIdNot("NonExistent", UUID.randomUUID());

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("Update modifies carbon footprint unit when exists")
    void update_modifiesCarbonFootprintUnit_when_exists() {
        // Given
        CarbonFootprintUnit saved = repository.save(testEntity);
        saved.setName("kg CO₂ / kg");

        // When
        CarbonFootprintUnit updated = repository.save(saved);

        // Then
        assertThat(updated.getName()).isEqualTo("kg CO₂ / kg");
    }

    @Test
    @DisplayName("Delete removes carbon footprint unit when exists")
    void delete_removesCarbonFootprintUnit_when_exists() {
        // Given
        CarbonFootprintUnit saved = repository.save(testEntity);

        // When
        repository.deleteById(saved.getId());

        // Then
        assertThat(repository.findById(saved.getId())).isEmpty();
    }

    @Test
    @DisplayName("DeleteAll removes all carbon footprint units")
    void deleteAll_removesAllCarbonFootprintUnits() {
        // Given
        repository.save(testEntity);
        repository.save(CarbonFootprintUnit.builder().name("kg CO₂ / kg").build());

        // When
        repository.deleteAll();

        // Then
        assertThat(repository.findAll()).isEmpty();
    }

    // ========================================
    // Audit Trail Tests
    // ========================================

    @Test
    @WithMockUser(username = "test-user")
    @DisplayName("Save sets audit fields when authenticated user creates entity")
    void save_setsAuditFields_when_authenticatedUserCreatesEntity() {
        // When
        CarbonFootprintUnit saved = repository.save(testEntity);
        repository.flush(); // Ensure JPA listener is triggered

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getCreatedDate()).isNotNull();
        assertThat(saved.getModifiedDate()).isNotNull();
        assertThat(saved.getCreatedBy()).isEqualTo("test-user");
        assertThat(saved.getModifiedBy()).isEqualTo("test-user");

        // Verify createdDate and modifiedDate are approximately the same (same operation)
        assertThat(saved.getCreatedDate()).isCloseTo(saved.getModifiedDate(),
                within(1, java.time.temporal.ChronoUnit.SECONDS));

        // Verify entity is persisted with audit fields
        CarbonFootprintUnit retrieved = repository.findById(saved.getId()).orElseThrow();
        assertThat(retrieved.getCreatedBy()).isEqualTo("test-user");
        assertThat(retrieved.getModifiedBy()).isEqualTo("test-user");
    }

    @Test
    @WithMockUser(username = "user1")
    @DisplayName("Save updates audit fields when authenticated user modifies entity")
    void save_updatesAuditFields_when_authenticatedUserModifiesEntity() {
        // Given - Create entity as user1
        CarbonFootprintUnit saved = repository.save(testEntity);
        repository.flush();

        java.time.ZonedDateTime originalCreatedDate = saved.getCreatedDate();
        String originalCreatedBy = saved.getCreatedBy();

        // Wait a moment to ensure different timestamp
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // When - Update as user2 (simulate different user via annotation on this test would require separate method)
        // For this test, we'll update as same user and verify modified fields change
        saved.setName("Updated Name");
        CarbonFootprintUnit updated = repository.save(saved);
        repository.flush();

        // Then
        assertThat(updated.getCreatedDate()).isEqualTo(originalCreatedDate); // Creation audit preserved
        assertThat(updated.getCreatedBy()).isEqualTo(originalCreatedBy); // Creation user preserved
        assertThat(updated.getModifiedDate()).isAfter(updated.getCreatedDate()); // Modified timestamp updated
        assertThat(updated.getModifiedBy()).isEqualTo("user1"); // Modified by current user
    }

    @Test
    @DisplayName("Save leaves audit fields null when system operation with no authentication")
    void save_leavesAuditFieldsNull_when_systemOperationWithNoAuth() {
        // When - Save without authentication (no @WithMockUser)
        CarbonFootprintUnit saved = repository.save(testEntity);
        repository.flush();

        // Then - All audit fields should be NULL (system operation)
        assertThat(saved.getCreatedDate()).isNull();
        assertThat(saved.getModifiedDate()).isNull();
        assertThat(saved.getCreatedBy()).isNull();
        assertThat(saved.getModifiedBy()).isNull();

        // Verify persistence
        CarbonFootprintUnit retrieved = repository.findById(saved.getId()).orElseThrow();
        assertThat(retrieved.getCreatedDate()).isNull();
        assertThat(retrieved.getModifiedDate()).isNull();
        assertThat(retrieved.getCreatedBy()).isNull();
        assertThat(retrieved.getModifiedBy()).isNull();
    }

    @Test
    @WithMockUser(username = "test-user")
    @DisplayName("Save stores timestamps in UTC when authenticated")
    void save_storesTimestampsInUTC_when_authenticated() {
        // When
        CarbonFootprintUnit saved = repository.save(testEntity);
        repository.flush();

        // Then - Verify timestamps are in UTC
        assertThat(saved.getCreatedDate()).isNotNull();
        assertThat(saved.getModifiedDate()).isNotNull();
        assertThat(saved.getCreatedDate().getZone()).isEqualTo(ZoneId.of("UTC"));
        assertThat(saved.getModifiedDate().getZone()).isEqualTo(ZoneId.of("UTC"));

        // Verify persistence maintains UTC
        CarbonFootprintUnit retrieved = repository.findById(saved.getId()).orElseThrow();
        assertThat(retrieved.getCreatedDate().getZone()).isEqualTo(ZoneId.of("UTC"));
        assertThat(retrieved.getModifiedDate().getZone()).isEqualTo(ZoneId.of("UTC"));
    }
}
