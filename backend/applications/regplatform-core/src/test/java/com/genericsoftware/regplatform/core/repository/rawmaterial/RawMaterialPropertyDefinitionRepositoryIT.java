package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialPropertyDefinition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@Transactional
@DisplayName("RawMaterialPropertyDefinitionRepository Integration Tests")
public abstract class RawMaterialPropertyDefinitionRepositoryIT {

    @Autowired
    protected RawMaterialPropertyDefinitionRepository repository;

    protected RawMaterialPropertyDefinition testEntity;
    protected UUID testId;

    @BeforeEach
    void setUp() {
        repository.deleteAll();

        testEntity = RawMaterialPropertyDefinition.builder().name("Weight").build();
    }

    @Test
    @DisplayName("Save persists property definition when valid data")
    void save_persistsPropertyDefinition_when_validData() {
        // When
        RawMaterialPropertyDefinition saved = repository.save(testEntity);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Weight");
    }

    @Test
    @DisplayName("FindById returns property definition when exists")
    void findById_returnsPropertyDefinition_when_exists() {
        // Given
        RawMaterialPropertyDefinition saved = repository.save(testEntity);

        // When
        Optional<RawMaterialPropertyDefinition> found = repository.findById(saved.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Weight");
    }

    @Test
    @DisplayName("FindById returns empty when not exists")
    void findById_returnsEmpty_when_notExists() {
        // When
        Optional<RawMaterialPropertyDefinition> found = repository.findById(UUID.randomUUID());

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("FindByName returns property definition when exists")
    void findByName_returnsPropertyDefinition_when_exists() {
        // Given
        repository.save(testEntity);

        // When
        Optional<RawMaterialPropertyDefinition> found = repository.findByName("Weight");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Weight");
    }

    @Test
    @DisplayName("FindByName returns empty when not exists")
    void findByName_returnsEmpty_when_notExists() {
        // When
        Optional<RawMaterialPropertyDefinition> found = repository.findByName("NonExistent");

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("ExistsByName returns true when exists")
    void existsByName_returnsTrue_when_exists() {
        // Given
        repository.save(testEntity);

        // When
        boolean exists = repository.existsByName("Weight");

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
        RawMaterialPropertyDefinition saved = repository.save(testEntity);
        UUID differentId = UUID.randomUUID();

        // When
        boolean exists = repository.existsByNameAndIdNot("Weight", differentId);

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("ExistsByNameAndIdNot returns false when same entity")
    void existsByNameAndIdNot_returnsFalse_when_sameEntity() {
        // Given
        RawMaterialPropertyDefinition saved = repository.save(testEntity);

        // When
        boolean exists = repository.existsByNameAndIdNot("Weight", saved.getId());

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
    @DisplayName("Update modifies property definition when exists")
    void update_modifiesPropertyDefinition_when_exists() {
        // Given
        RawMaterialPropertyDefinition saved = repository.save(testEntity);
        saved.setName("Updated Weight");

        // When
        RawMaterialPropertyDefinition updated = repository.save(saved);

        // Then
        assertThat(updated.getName()).isEqualTo("Updated Weight");
    }

    @Test
    @DisplayName("Delete removes property definition when exists")
    void delete_removesPropertyDefinition_when_exists() {
        // Given
        RawMaterialPropertyDefinition saved = repository.save(testEntity);

        // When
        repository.deleteById(saved.getId());

        // Then
        assertThat(repository.findById(saved.getId())).isEmpty();
    }

    @Test
    @DisplayName("DeleteAll removes all property definitions")
    void deleteAll_removesAllPropertyDefinitions() {
        // Given
        repository.save(testEntity);
        repository.save(RawMaterialPropertyDefinition.builder().name("Height").build());

        // When
        repository.deleteAll();

        // Then
        assertThat(repository.findAll()).isEmpty();
    }
}
