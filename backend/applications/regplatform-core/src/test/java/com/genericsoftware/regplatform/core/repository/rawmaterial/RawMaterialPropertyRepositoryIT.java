package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialProperty;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialPropertyDefinition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialPropertyId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Base integration test class for RawMaterialPropertyRepository.
 *
 * <p>
 * Tests database operations with real persistence. Subclasses provide different database profiles (H2 and PostgreSQL).
 *
 * @since 1.0
 */
@Transactional
@DisplayName("RawMaterialPropertyRepository Integration Tests")
public abstract class RawMaterialPropertyRepositoryIT {

    @Autowired
    protected RawMaterialPropertyRepository repository;

    @Autowired
    protected RawMaterialRepository rawMaterialRepository;

    @Autowired
    protected RawMaterialPropertyDefinitionRepository propertyDefinitionRepository;

    protected RawMaterial testRawMaterial;
    protected RawMaterialPropertyDefinition testProperty1;
    protected RawMaterialPropertyDefinition testProperty2;

    @BeforeEach
    void setUp() {
        // Create test raw material
        testRawMaterial = RawMaterial.builder().commercialName("Test Raw Material").build();
        testRawMaterial = rawMaterialRepository.save(testRawMaterial);

        // Create test property definitions
        testProperty1 = RawMaterialPropertyDefinition.builder().name("Property 1").build();
        testProperty1 = propertyDefinitionRepository.save(testProperty1);

        testProperty2 = RawMaterialPropertyDefinition.builder().name("Property 2").build();
        testProperty2 = propertyDefinitionRepository.save(testProperty2);
    }

    @Test
    @DisplayName("Save persists property assignment when valid data")
    void save_persistsAssignment_when_validData() {
        // Given
        RawMaterialPropertyId id = RawMaterialPropertyId.builder().rawMaterialId(testRawMaterial.getId())
                .rawMaterialPropertyDefinitionId(testProperty1.getId()).build();

        RawMaterialProperty entity = RawMaterialProperty.builder().id(id).build();

        // When
        RawMaterialProperty saved = repository.save(entity);

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getId().getRawMaterialId()).isEqualTo(testRawMaterial.getId());
        assertThat(saved.getId().getRawMaterialPropertyDefinitionId()).isEqualTo(testProperty1.getId());
    }

    @Test
    @DisplayName("FindById retrieves assignment when exists")
    void findById_retrievesAssignment_when_exists() {
        // Given
        RawMaterialPropertyId id = RawMaterialPropertyId.builder().rawMaterialId(testRawMaterial.getId())
                .rawMaterialPropertyDefinitionId(testProperty1.getId()).build();

        RawMaterialProperty entity = RawMaterialProperty.builder().id(id).build();
        RawMaterialProperty saved = repository.save(entity);

        // When
        var found = repository.findById(saved.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getId().getRawMaterialId()).isEqualTo(testRawMaterial.getId());
        assertThat(found.get().getId().getRawMaterialPropertyDefinitionId()).isEqualTo(testProperty1.getId());
    }

    @Test
    @DisplayName("FindById returns empty when not found")
    void findById_returnsEmpty_when_notFound() {
        // When
        RawMaterialPropertyId id = RawMaterialPropertyId.builder().rawMaterialId(UUID.randomUUID())
                .rawMaterialPropertyDefinitionId(UUID.randomUUID()).build();
        var found = repository.findById(id);

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("FindByRawMaterialId retrieves all properties for raw material")
    void findByRawMaterialId_retrievesAllProperties_for_rawMaterial() {
        // Given
        RawMaterialPropertyId id1 = RawMaterialPropertyId.builder().rawMaterialId(testRawMaterial.getId())
                .rawMaterialPropertyDefinitionId(testProperty1.getId()).build();
        RawMaterialPropertyId id2 = RawMaterialPropertyId.builder().rawMaterialId(testRawMaterial.getId())
                .rawMaterialPropertyDefinitionId(testProperty2.getId()).build();

        RawMaterialProperty assignment1 = RawMaterialProperty.builder().id(id1).build();
        RawMaterialProperty assignment2 = RawMaterialProperty.builder().id(id2).build();
        repository.save(assignment1);
        repository.save(assignment2);

        // When
        List<RawMaterialProperty> found = repository.findByRawMaterialId(testRawMaterial.getId());

        // Then
        assertThat(found).hasSize(2);
        assertThat(found).allMatch(a -> a.getId().getRawMaterialId().equals(testRawMaterial.getId()));
    }

    @Test
    @DisplayName("FindByRawMaterialId returns empty when no assignments")
    void findByRawMaterialId_returnsEmpty_when_noAssignments() {
        // When
        List<RawMaterialProperty> found = repository.findByRawMaterialId(UUID.randomUUID());

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("FindByPropertyId retrieves all raw materials with property")
    void findByPropertyId_retrievesAllRawMaterials_with_property() {
        // Given
        RawMaterial rawMaterial2 = RawMaterial.builder().commercialName("Test Raw Material 2").build();
        rawMaterial2 = rawMaterialRepository.save(rawMaterial2);

        RawMaterialPropertyId id1 = RawMaterialPropertyId.builder().rawMaterialId(testRawMaterial.getId())
                .rawMaterialPropertyDefinitionId(testProperty1.getId()).build();
        RawMaterialPropertyId id2 = RawMaterialPropertyId.builder().rawMaterialId(rawMaterial2.getId())
                .rawMaterialPropertyDefinitionId(testProperty1.getId()).build();

        RawMaterialProperty assignment1 = RawMaterialProperty.builder().id(id1).build();
        RawMaterialProperty assignment2 = RawMaterialProperty.builder().id(id2).build();
        repository.save(assignment1);
        repository.save(assignment2);

        // When
        List<RawMaterialProperty> found = repository.findByPropertyId(testProperty1.getId());

        // Then
        assertThat(found).hasSize(2);
        assertThat(found).allMatch(a -> a.getId().getRawMaterialPropertyDefinitionId().equals(testProperty1.getId()));
    }

    @Test
    @DisplayName("FindByPropertyId returns empty when no assignments")
    void findByPropertyId_returnsEmpty_when_noAssignments() {
        // When
        List<RawMaterialProperty> found = repository.findByPropertyId(UUID.randomUUID());

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("ExistsByRawMaterialIdAndPropertyId returns true when exists")
    void existsByRawMaterialIdAndPropertyId_returnsTrue_when_exists() {
        // Given
        RawMaterialPropertyId id = RawMaterialPropertyId.builder().rawMaterialId(testRawMaterial.getId())
                .rawMaterialPropertyDefinitionId(testProperty1.getId()).build();

        RawMaterialProperty entity = RawMaterialProperty.builder().id(id).build();
        repository.save(entity);

        // When
        boolean exists = repository.existsByRawMaterialIdAndPropertyId(testRawMaterial.getId(), testProperty1.getId());

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("ExistsByRawMaterialIdAndPropertyId returns false when not exists")
    void existsByRawMaterialIdAndPropertyId_returnsFalse_when_notExists() {
        // When
        boolean exists = repository.existsByRawMaterialIdAndPropertyId(UUID.randomUUID(), UUID.randomUUID());

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("DeleteByRawMaterialId removes all assignments for raw material")
    void deleteByRawMaterialId_removesAllAssignments_for_rawMaterial() {
        // Given
        RawMaterialPropertyId id1 = RawMaterialPropertyId.builder().rawMaterialId(testRawMaterial.getId())
                .rawMaterialPropertyDefinitionId(testProperty1.getId()).build();
        RawMaterialPropertyId id2 = RawMaterialPropertyId.builder().rawMaterialId(testRawMaterial.getId())
                .rawMaterialPropertyDefinitionId(testProperty2.getId()).build();

        RawMaterialProperty assignment1 = RawMaterialProperty.builder().id(id1).build();
        RawMaterialProperty assignment2 = RawMaterialProperty.builder().id(id2).build();
        repository.save(assignment1);
        repository.save(assignment2);

        // When
        repository.deleteByRawMaterialId(testRawMaterial.getId());

        // Then
        List<RawMaterialProperty> found = repository.findByRawMaterialId(testRawMaterial.getId());
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("DeleteByPropertyId removes all assignments for property")
    void deleteByPropertyId_removesAllAssignments_for_property() {
        // Given
        RawMaterial rawMaterial2 = RawMaterial.builder().commercialName("Test Raw Material 2").build();
        rawMaterial2 = rawMaterialRepository.save(rawMaterial2);

        RawMaterialPropertyId id1 = RawMaterialPropertyId.builder().rawMaterialId(testRawMaterial.getId())
                .rawMaterialPropertyDefinitionId(testProperty1.getId()).build();
        RawMaterialPropertyId id2 = RawMaterialPropertyId.builder().rawMaterialId(rawMaterial2.getId())
                .rawMaterialPropertyDefinitionId(testProperty1.getId()).build();

        RawMaterialProperty assignment1 = RawMaterialProperty.builder().id(id1).build();
        RawMaterialProperty assignment2 = RawMaterialProperty.builder().id(id2).build();
        repository.save(assignment1);
        repository.save(assignment2);

        // When
        repository.deleteByPropertyId(testProperty1.getId());

        // Then
        List<RawMaterialProperty> found = repository.findByPropertyId(testProperty1.getId());
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("ExistsByRawMaterialIdAndPropertyId prevents duplicate assignments in service")
    void existsByRawMaterialIdAndPropertyId_preventsCreationOfDuplicates() {
        // Given
        RawMaterialPropertyId id = RawMaterialPropertyId.builder().rawMaterialId(testRawMaterial.getId())
                .rawMaterialPropertyDefinitionId(testProperty1.getId()).build();

        RawMaterialProperty entity = RawMaterialProperty.builder().id(id).build();
        repository.save(entity);

        // When - Check if duplicate would be prevented
        boolean exists = repository.existsByRawMaterialIdAndPropertyId(testRawMaterial.getId(), testProperty1.getId());

        // Then - Should prevent duplicate via business logic check
        assertThat(exists).isTrue();
    }
}
