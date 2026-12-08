package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialProperty;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialPropertyId;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialPropertyRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialPropertyResponse;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialPropertyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for RawMaterialPropertyService.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RawMaterialPropertyService Unit Tests")
class RawMaterialPropertyServiceTest {

    @Mock
    private RawMaterialPropertyRepository repository;

    @Mock
    private RawMaterialService rawMaterialService;

    @Mock
    private RawMaterialPropertyDefinitionService propertyDefinitionService;

    @InjectMocks
    private RawMaterialPropertyService service;

    private UUID rawMaterialId;
    private UUID propertyDefinitionId;
    private RawMaterialProperty testEntity;
    private CreateRawMaterialPropertyRequest validRequest;
    private RawMaterialPropertyId compositeKey;

    @BeforeEach
    void setUp() {
        rawMaterialId = UUID.randomUUID();
        propertyDefinitionId = UUID.randomUUID();

        compositeKey = RawMaterialPropertyId.builder().rawMaterialId(rawMaterialId)
                .rawMaterialPropertyDefinitionId(propertyDefinitionId).build();

        validRequest = new CreateRawMaterialPropertyRequest(rawMaterialId, propertyDefinitionId);

        testEntity = RawMaterialProperty.builder().id(compositeKey).build();
        testEntity.setCreatedDate(ZonedDateTime.now(ZoneId.of("UTC")));
        testEntity.setModifiedDate(ZonedDateTime.now(ZoneId.of("UTC")));
        testEntity.setCreatedBy("test-user");
        testEntity.setModifiedBy("test-user");
    }

    @Test
    @DisplayName("Create saves property assignment when valid request and references exist")
    void create_savesAssignment_when_validRequestAndReferencesExist() {
        // Given
        when(rawMaterialService.findById(rawMaterialId)).thenReturn(null);
        when(propertyDefinitionService.findById(propertyDefinitionId)).thenReturn(null);
        when(repository.existsByRawMaterialIdAndPropertyId(rawMaterialId, propertyDefinitionId)).thenReturn(false);
        when(repository.save(any(RawMaterialProperty.class))).thenReturn(testEntity);

        // When
        RawMaterialPropertyResponse response = service.create(validRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.rawMaterialId()).isEqualTo(rawMaterialId);
        assertThat(response.propertyDefinitionId()).isEqualTo(propertyDefinitionId);
        verify(rawMaterialService).findById(rawMaterialId);
        verify(propertyDefinitionService).findById(propertyDefinitionId);
        verify(repository).existsByRawMaterialIdAndPropertyId(rawMaterialId, propertyDefinitionId);
        verify(repository).save(any(RawMaterialProperty.class));
    }

    @Test
    @DisplayName("Create throws DuplicateResourceException when assignment already exists")
    void create_throwsDuplicateException_when_assignmentExists() {
        // Given
        when(rawMaterialService.findById(rawMaterialId)).thenReturn(null);
        when(propertyDefinitionService.findById(propertyDefinitionId)).thenReturn(null);
        when(repository.existsByRawMaterialIdAndPropertyId(rawMaterialId, propertyDefinitionId)).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> service.create(validRequest))
            .isInstanceOf(DuplicateResourceException.class)
            .hasMessageContaining("exception.property.assignment.duplicate");

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Create throws ResourceNotFoundException when raw material not found")
    void create_throwsNotFoundException_when_rawMaterialNotFound() {
        // Given
        when(rawMaterialService.findById(rawMaterialId))
            .thenThrow(new ResourceNotFoundException(
                "Raw material not found"));

        // When/Then
        assertThatThrownBy(() -> service.create(validRequest))
            .isInstanceOf(ResourceNotFoundException.class);

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Create throws ResourceNotFoundException when property definition not found")
    void create_throwsNotFoundException_when_propertyNotFound() {
        // Given
        when(rawMaterialService.findById(rawMaterialId)).thenReturn(null);
        when(propertyDefinitionService.findById(propertyDefinitionId))
            .thenThrow(new ResourceNotFoundException(
                "Property definition not found"));

        // When/Then
        assertThatThrownBy(() -> service.create(validRequest))
            .isInstanceOf(ResourceNotFoundException.class);

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("FindById returns assignment when exists")
    void findById_returnsAssignment_when_exists() {
        // Given
        when(repository.findById(compositeKey)).thenReturn(Optional.of(testEntity));

        // When
        RawMaterialPropertyResponse response = service.findById(rawMaterialId, propertyDefinitionId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.rawMaterialId()).isEqualTo(rawMaterialId);
        verify(repository).findById(compositeKey);
    }

    @Test
    @DisplayName("FindById throws ResourceNotFoundException when not found")
    void findById_throwsNotFoundException_when_notFound() {
        // Given
        when(repository.findById(compositeKey)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.findById(rawMaterialId, propertyDefinitionId))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("exception.property.assignment.not.found");

        verify(repository).findById(compositeKey);
    }

    @Test
    @DisplayName("FindByRawMaterialId returns assignments when raw material exists")
    void findByRawMaterialId_returnsAssignments_when_rawMaterialExists() {
        // Given
        List<RawMaterialProperty> assignments = List.of(testEntity);
        when(rawMaterialService.findById(rawMaterialId)).thenReturn(null);
        when(repository.findByRawMaterialId(rawMaterialId)).thenReturn(assignments);

        // When
        List<RawMaterialPropertyResponse> responses = service.findByRawMaterialId(rawMaterialId);

        // Then
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).rawMaterialId()).isEqualTo(rawMaterialId);
        verify(rawMaterialService).findById(rawMaterialId);
        verify(repository).findByRawMaterialId(rawMaterialId);
    }

    @Test
    @DisplayName("FindByRawMaterialId throws ResourceNotFoundException when raw material not found")
    void findByRawMaterialId_throwsNotFoundException_when_rawMaterialNotFound() {
        // Given
        when(rawMaterialService.findById(rawMaterialId))
            .thenThrow(new ResourceNotFoundException(
                "Raw material not found"));

        // When/Then
        assertThatThrownBy(() -> service.findByRawMaterialId(rawMaterialId))
            .isInstanceOf(ResourceNotFoundException.class);

        verify(repository, never()).findByRawMaterialId(rawMaterialId);
    }

    @Test
    @DisplayName("FindByPropertyId returns assignments when property exists")
    void findByPropertyId_returnsAssignments_when_propertyExists() {
        // Given
        List<RawMaterialProperty> assignments = List.of(testEntity);
        when(propertyDefinitionService.findById(propertyDefinitionId)).thenReturn(null);
        when(repository.findByPropertyId(propertyDefinitionId)).thenReturn(assignments);

        // When
        List<RawMaterialPropertyResponse> responses = service.findByPropertyId(propertyDefinitionId);

        // Then
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).propertyDefinitionId()).isEqualTo(propertyDefinitionId);
        verify(propertyDefinitionService).findById(propertyDefinitionId);
        verify(repository).findByPropertyId(propertyDefinitionId);
    }

    @Test
    @DisplayName("FindByPropertyId throws ResourceNotFoundException when property not found")
    void findByPropertyId_throwsNotFoundException_when_propertyNotFound() {
        // Given
        when(propertyDefinitionService.findById(propertyDefinitionId))
            .thenThrow(new ResourceNotFoundException(
                "Property definition not found"));

        // When/Then
        assertThatThrownBy(() -> service.findByPropertyId(propertyDefinitionId))
            .isInstanceOf(ResourceNotFoundException.class);

        verify(repository, never()).findByPropertyId(propertyDefinitionId);
    }

    @Test
    @DisplayName("Delete removes assignment when exists")
    void delete_removesAssignment_when_exists() {
        // Given
        when(repository.existsById(compositeKey)).thenReturn(true);

        // When
        service.delete(rawMaterialId, propertyDefinitionId);

        // Then
        verify(repository).existsById(compositeKey);
        verify(repository).deleteById(compositeKey);
    }

    @Test
    @DisplayName("Delete throws ResourceNotFoundException when not found")
    void delete_throwsNotFoundException_when_notFound() {
        // Given
        when(repository.existsById(compositeKey)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> service.delete(rawMaterialId, propertyDefinitionId))
            .isInstanceOf(ResourceNotFoundException.class);

        verify(repository, never()).deleteById(compositeKey);
    }

    @Test
    @DisplayName("DeleteByRawMaterialId removes all assignments for raw material")
    void deleteByRawMaterialId_removesAllAssignments_for_rawMaterial() {
        // When
        service.deleteByRawMaterialId(rawMaterialId);

        // Then
        verify(repository).deleteByRawMaterialId(rawMaterialId);
    }

    @Test
    @DisplayName("DeleteByPropertyId removes all assignments for property")
    void deleteByPropertyId_removesAllAssignments_for_property() {
        // When
        service.deleteByPropertyId(propertyDefinitionId);

        // Then
        verify(repository).deleteByPropertyId(propertyDefinitionId);
    }
}
