package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialPropertyDefinition;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialPropertyDefinitionRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialPropertyDefinitionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialPropertyDefinitionRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialPropertyDefinitionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RawMaterialPropertyDefinitionService Unit Tests")
class RawMaterialPropertyDefinitionServiceTest {

    @Mock
    private RawMaterialPropertyDefinitionRepository repository;

    @InjectMocks
    private RawMaterialPropertyDefinitionService service;

    private UUID testId;
    private RawMaterialPropertyDefinition testEntity;
    private CreateRawMaterialPropertyDefinitionRequest validCreateRequest;
    private UpdateRawMaterialPropertyDefinitionRequest validUpdateRequest;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();

        testEntity = RawMaterialPropertyDefinition.builder().id(testId).name("Weight").build();
        testEntity.setCreatedDate(ZonedDateTime.now(ZoneId.of("UTC")));
        testEntity.setModifiedDate(ZonedDateTime.now(ZoneId.of("UTC")));
        testEntity.setCreatedBy("sysadmin");
        testEntity.setModifiedBy("sysadmin");

        validCreateRequest = new CreateRawMaterialPropertyDefinitionRequest("Weight");
        validUpdateRequest =
                new UpdateRawMaterialPropertyDefinitionRequest(Optional.of("Updated Weight"), Optional.empty());
    }

    // Create tests
    @Test
    @DisplayName("Create saves property definition when name not exists")
    void create_savesPropertyDefinition_when_nameNotExists() {
        // Given
        when(repository.existsByName("Weight")).thenReturn(false);
        when(repository.save(any(RawMaterialPropertyDefinition.class))).thenReturn(testEntity);

        // When
        RawMaterialPropertyDefinitionResponse response = service.create(validCreateRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(testId);
        assertThat(response.name()).isEqualTo("Weight");
        verify(repository).existsByName("Weight");
        verify(repository).save(any(RawMaterialPropertyDefinition.class));
    }

    @Test
    @DisplayName("Create throws DuplicateResourceException when name exists")
    void create_throwsDuplicateException_when_nameExists() {
        // Given
        when(repository.existsByName("Weight")).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> service.create(validCreateRequest))
            .isInstanceOf(DuplicateResourceException.class)
            .hasMessageContaining("exception.property.definition.duplicate.name");

        verify(repository).existsByName("Weight");
        verify(repository, never()).save(any());
    }

    // Find by ID tests
    @Test
    @DisplayName("FindById returns property definition when exists")
    void findById_returnsPropertyDefinition_when_exists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

        // When
        RawMaterialPropertyDefinitionResponse response = service.findById(testId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(testId);
        assertThat(response.name()).isEqualTo("Weight");
        verify(repository).findById(testId);
    }

    @Test
    @DisplayName("FindById throws ResourceNotFoundException when not exists")
    void findById_throwsNotFoundException_when_notExists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.findById(testId))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("exception.property.definition.not.found");

        verify(repository).findById(testId);
    }

    // Find all tests
    @Test
    @DisplayName("FindAll returns paginated property definitions")
    void findAll_returnsPaginatedPropertyDefinitions() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<RawMaterialPropertyDefinition> entityPage = new PageImpl<>(List.of(testEntity), pageable, 1);
        when(repository.findAll(pageable)).thenReturn(entityPage);

        // When
        Page<RawMaterialPropertyDefinitionResponse> response = service.findAll(pageable);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getTotalElements()).isEqualTo(1);
        assertThat(response.getContent().get(0).name()).isEqualTo("Weight");
        verify(repository).findAll(pageable);
    }

    @Test
    @DisplayName("FindAll returns empty page when no property definitions exist")
    void findAll_returnsEmptyPage_when_noPropertyDefinitionsExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<RawMaterialPropertyDefinition> entityPage = new PageImpl<>(List.of(), pageable, 0);
        when(repository.findAll(pageable)).thenReturn(entityPage);

        // When
        Page<RawMaterialPropertyDefinitionResponse> response = service.findAll(pageable);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getContent()).isEmpty();
        assertThat(response.getTotalElements()).isZero();
        verify(repository).findAll(pageable);
    }

    // Update tests
    @Test
    @DisplayName("Update succeeds when property definition exists and name is unique")
    void update_succeeds_when_propertyDefinitionExistsAndNameUnique() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByNameAndIdNot("Updated Weight", testId)).thenReturn(false);

        RawMaterialPropertyDefinition updatedEntity = RawMaterialPropertyDefinition.builder()
            .id(testId)
            .name("Updated Weight")
            .build();
        updatedEntity.setCreatedDate(testEntity.getCreatedDate());
        updatedEntity.setModifiedDate(ZonedDateTime.now(ZoneId.of("UTC")));
        updatedEntity.setCreatedBy(testEntity.getCreatedBy());
        updatedEntity.setModifiedBy("regaffairs");

        when(repository.saveAndFlush(any(RawMaterialPropertyDefinition.class))).thenReturn(updatedEntity);

        // When
        RawMaterialPropertyDefinitionResponse response = service.update(testId, validUpdateRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("Updated Weight");
        verify(repository).findById(testId);
        verify(repository).existsByNameAndIdNot("Updated Weight", testId);
        verify(repository).saveAndFlush(any(RawMaterialPropertyDefinition.class));
    }

    @Test
    @DisplayName("Update throws ResourceNotFoundException when property definition not exists")
    void update_throwsNotFoundException_when_propertyDefinitionNotExists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.update(testId, validUpdateRequest))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("exception.property.definition.not.found");

        verify(repository).findById(testId);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Update throws DuplicateResourceException when name already exists")
    void update_throwsDuplicateException_when_nameAlreadyExists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByNameAndIdNot("Updated Weight", testId)).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> service.update(testId, validUpdateRequest))
            .isInstanceOf(DuplicateResourceException.class)
            .hasMessageContaining("exception.property.definition.duplicate.name");

        verify(repository).findById(testId);
        verify(repository).existsByNameAndIdNot("Updated Weight", testId);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Update succeeds with empty optional fields")
    void update_succeeds_with_emptyOptionalFields() {
        // Given
        UpdateRawMaterialPropertyDefinitionRequest emptyUpdateRequest =
                new UpdateRawMaterialPropertyDefinitionRequest(Optional.empty(), Optional.empty());
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.saveAndFlush(any(RawMaterialPropertyDefinition.class))).thenReturn(testEntity);

        // When
        RawMaterialPropertyDefinitionResponse response = service.update(testId, emptyUpdateRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("Weight");
        verify(repository).findById(testId);
        verify(repository).saveAndFlush(any(RawMaterialPropertyDefinition.class));
    }

    // Delete tests
    @Test
    @DisplayName("Delete succeeds when property definition exists")
    void delete_succeeds_when_propertyDefinitionExists() {
        // Given
        when(repository.existsById(testId)).thenReturn(true);

        // When
        service.delete(testId);

        // Then
        verify(repository).existsById(testId);
        verify(repository).deleteById(testId);
    }

    @Test
    @DisplayName("Delete throws ResourceNotFoundException when property definition not exists")
    void delete_throwsNotFoundException_when_propertyDefinitionNotExists() {
        // Given
        when(repository.existsById(testId)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> service.delete(testId))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("exception.property.definition.not.found");

        verify(repository).existsById(testId);
        verify(repository, never()).deleteById(any());
    }
}
