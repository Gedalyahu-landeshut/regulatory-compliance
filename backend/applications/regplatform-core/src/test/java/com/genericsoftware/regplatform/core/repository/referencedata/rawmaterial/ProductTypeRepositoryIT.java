package com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ProductType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@Transactional
@DisplayName("ProductTypeRepository Integration Tests")
public abstract class ProductTypeRepositoryIT {

    @Autowired
    protected ProductTypeRepository repository;

    protected ProductType testEntity;
    protected UUID testId;

    @BeforeEach
    void setUp() {
        repository.deleteAll();

        testEntity = ProductType.builder().name("Cream").build();
    }

    @Test
    @DisplayName("Save persists product type when valid data")
    void save_persistsProductType_when_validData() {
        // When
        ProductType saved = repository.save(testEntity);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Cream");
    }

    @Test
    @DisplayName("FindById returns product type when exists")
    void findById_returnsProductType_when_exists() {
        // Given
        ProductType saved = repository.save(testEntity);

        // When
        Optional<ProductType> found = repository.findById(saved.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Cream");
    }

    @Test
    @DisplayName("FindById returns empty when not exists")
    void findById_returnsEmpty_when_notExists() {
        // When
        Optional<ProductType> found = repository.findById(UUID.randomUUID());

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("FindByName returns product type when exists")
    void findByName_returnsProductType_when_exists() {
        // Given
        repository.save(testEntity);

        // When
        Optional<ProductType> found = repository.findByName("Cream");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Cream");
    }

    @Test
    @DisplayName("FindByName returns empty when not exists")
    void findByName_returnsEmpty_when_notExists() {
        // When
        Optional<ProductType> found = repository.findByName("NonExistent");

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("ExistsByName returns true when exists")
    void existsByName_returnsTrue_when_exists() {
        // Given
        repository.save(testEntity);

        // When
        boolean exists = repository.existsByName("Cream");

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
        ProductType saved = repository.save(testEntity);
        UUID differentId = UUID.randomUUID();

        // When
        boolean exists = repository.existsByNameAndIdNot("Cream", differentId);

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("ExistsByNameAndIdNot returns false when same entity")
    void existsByNameAndIdNot_returnsFalse_when_sameEntity() {
        // Given
        ProductType saved = repository.save(testEntity);

        // When
        boolean exists = repository.existsByNameAndIdNot("Cream", saved.getId());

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
    @DisplayName("Update modifies product type when exists")
    void update_modifiesProductType_when_exists() {
        // Given
        ProductType saved = repository.save(testEntity);
        saved.setName("Updated Cream");

        // When
        ProductType updated = repository.save(saved);

        // Then
        assertThat(updated.getName()).isEqualTo("Updated Cream");
    }

    @Test
    @DisplayName("Delete removes product type when exists")
    void delete_removesProductType_when_exists() {
        // Given
        ProductType saved = repository.save(testEntity);

        // When
        repository.deleteById(saved.getId());

        // Then
        assertThat(repository.findById(saved.getId())).isEmpty();
    }

    @Test
    @DisplayName("DeleteAll removes all product types")
    void deleteAll_removesAllProductTypes() {
        // Given
        repository.save(testEntity);
        repository.save(ProductType.builder().name("Lotion").build());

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
        ProductType saved = repository.save(testEntity);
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
        ProductType retrieved = repository.findById(saved.getId()).orElseThrow();
        assertThat(retrieved.getCreatedBy()).isEqualTo("test-user");
        assertThat(retrieved.getModifiedBy()).isEqualTo("test-user");
    }

    @Test
    @WithMockUser(username = "user1")
    @DisplayName("Save updates audit fields when authenticated user modifies entity")
    void save_updatesAuditFields_when_authenticatedUserModifiesEntity() {
        // Given - Create entity as user1
        ProductType saved = repository.save(testEntity);
        repository.flush();

        ZonedDateTime originalCreatedDate = saved.getCreatedDate();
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
        ProductType updated = repository.save(saved);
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
        ProductType saved = repository.save(testEntity);
        repository.flush();

        // Then - All audit fields should be NULL (system operation)
        assertThat(saved.getCreatedDate()).isNull();
        assertThat(saved.getModifiedDate()).isNull();
        assertThat(saved.getCreatedBy()).isNull();
        assertThat(saved.getModifiedBy()).isNull();

        // Verify persistence
        ProductType retrieved = repository.findById(saved.getId()).orElseThrow();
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
        ProductType saved = repository.save(testEntity);
        repository.flush();

        // Then - Verify timestamps are in UTC
        assertThat(saved.getCreatedDate()).isNotNull();
        assertThat(saved.getModifiedDate()).isNotNull();
        assertThat(saved.getCreatedDate().getZone()).isEqualTo(ZoneId.of("UTC"));
        assertThat(saved.getModifiedDate().getZone()).isEqualTo(ZoneId.of("UTC"));

        // Verify persistence maintains UTC
        ProductType retrieved = repository.findById(saved.getId()).orElseThrow();
        assertThat(retrieved.getCreatedDate().getZone()).isEqualTo(ZoneId.of("UTC"));
        assertThat(retrieved.getModifiedDate().getZone()).isEqualTo(ZoneId.of("UTC"));
    }
}
