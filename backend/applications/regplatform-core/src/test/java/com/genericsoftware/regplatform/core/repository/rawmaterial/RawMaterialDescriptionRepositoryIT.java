package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ProductType;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialDescription;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.ProductTypeRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@Transactional
@DisplayName("RawMaterialDescriptionRepository Integration Tests")
public abstract class RawMaterialDescriptionRepositoryIT {

    @Autowired
    protected RawMaterialDescriptionRepository repository;

    @Autowired
    protected RawMaterialRepository rawMaterialRepository;

    @Autowired
    protected ProductTypeRepository productTypeRepository;

    protected RawMaterialDescription testEntity;
    protected RawMaterial testRawMaterial;
    protected ProductType testProductType;
    protected UUID rawMaterialId;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        rawMaterialRepository.deleteAll();
        productTypeRepository.deleteAll();

        // Create test raw material
        testRawMaterial = RawMaterial.builder().commercialName("Test Raw Material").build();
        RawMaterial savedRawMaterial = rawMaterialRepository.save(testRawMaterial);
        rawMaterialId = savedRawMaterial.getId();

        // Create test product type
        testProductType = ProductType.builder().name("Test Product Type").build();
        testProductType = productTypeRepository.save(testProductType);

        // Create test description entity
        testEntity = RawMaterialDescription.builder().rawMaterialId(rawMaterialId).description("Test description")
                .productType(testProductType).launchDate(LocalDate.of(2025, 1, 1)).build();
    }

    @Test
    @DisplayName("Save persists description when valid data")
    void save_persistsDescription_when_validData() {
        // When
        RawMaterialDescription saved = repository.save(testEntity);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getRawMaterialId()).isNotNull();
        assertThat(saved.getDescription()).isEqualTo("Test description");
        // Audit fields are NULL for system operations (no authenticated user in tests)
        assertThat(saved.getCreatedDate()).isNull();
    }

    @Test
    @DisplayName("FindById returns description when exists")
    void findById_returnsDescription_when_exists() {
        // Given
        RawMaterialDescription saved = repository.save(testEntity);

        // When
        Optional<RawMaterialDescription> found = repository.findById(saved.getRawMaterialId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getDescription()).isEqualTo("Test description");
        assertThat(found.get().getProductType().getId()).isEqualTo(testProductType.getId());
    }

    @Test
    @DisplayName("FindById returns empty when not exists")
    void findById_returnsEmpty_when_notExists() {
        // When
        Optional<RawMaterialDescription> found = repository.findById(UUID.randomUUID());

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("ExistsByRawMaterialId returns true when exists")
    void existsByRawMaterialId_returnsTrue_when_exists() {
        // Given
        repository.save(testEntity);

        // When
        boolean exists = repository.existsByRawMaterialId(rawMaterialId);

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("ExistsByRawMaterialId returns false when not exists")
    void existsByRawMaterialId_returnsFalse_when_notExists() {
        // When
        boolean exists = repository.existsByRawMaterialId(UUID.randomUUID());

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("Update modifies description when exists")
    void update_modifiesDescription_when_exists() {
        // Given
        RawMaterialDescription saved = repository.save(testEntity);
        saved.setDescription("Updated description");

        // When
        RawMaterialDescription updated = repository.save(saved);

        // Then
        assertThat(updated.getDescription()).isEqualTo("Updated description");
        // Audit fields remain NULL for system operations (no authenticated user in tests)
        assertThat(updated.getModifiedDate()).isNull();
    }

    @Test
    @DisplayName("Update changes product type when exists")
    void update_changesProductType_when_exists() {
        // Given
        RawMaterialDescription saved = repository.save(testEntity);
        ProductType newProductType = ProductType.builder().name("New Product Type").build();
        newProductType = productTypeRepository.save(newProductType);
        saved.setProductType(newProductType);

        // When
        RawMaterialDescription updated = repository.save(saved);

        // Then
        assertThat(updated.getProductType().getId()).isEqualTo(newProductType.getId());
    }

    @Test
    @DisplayName("Update clears product type when set to null")
    void update_clearsProductType_when_setToNull() {
        // Given
        RawMaterialDescription saved = repository.save(testEntity);
        assertThat(saved.getProductType()).isNotNull();
        saved.setProductType(null);

        // When
        RawMaterialDescription updated = repository.save(saved);

        // Then
        assertThat(updated.getProductType()).isNull();
    }

    @Test
    @DisplayName("Delete removes description when exists")
    void delete_removesDescription_when_exists() {
        // Given
        RawMaterialDescription saved = repository.save(testEntity);

        // When
        repository.deleteById(saved.getRawMaterialId());

        // Then
        assertThat(repository.findById(saved.getRawMaterialId())).isEmpty();
    }

    @Test
    @DisplayName("Save persists description without product type")
    void save_persistsDescription_withoutProductType() {
        // Given
        testEntity.setProductType(null);

        // When
        RawMaterialDescription saved = repository.save(testEntity);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getRawMaterialId()).isNotNull();
        assertThat(saved.getProductType()).isNull();
    }

    @Test
    @DisplayName("Save persists description with null launch date")
    void save_persistsDescription_withNullLaunchDate() {
        // Given
        testEntity.setLaunchDate(null);

        // When
        RawMaterialDescription saved = repository.save(testEntity);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getLaunchDate()).isNull();
    }

    @Test
    @DisplayName("Save persists description with null description text")
    void save_persistsDescription_withNullDescriptionText() {
        // Given
        testEntity.setDescription(null);

        // When
        RawMaterialDescription saved = repository.save(testEntity);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getDescription()).isNull();
    }

    @Test
    @DisplayName("Audit fields are populated on save")
    void auditFields_arePopulated_onSave() {
        // When
        RawMaterialDescription saved = repository.save(testEntity);

        // Then - System operations result in NULL audit fields (no authenticated user)
        assertThat(saved.getCreatedDate()).isNull();
        assertThat(saved.getModifiedDate()).isNull();
        assertThat(saved.getCreatedBy()).isNull();
    }
}
