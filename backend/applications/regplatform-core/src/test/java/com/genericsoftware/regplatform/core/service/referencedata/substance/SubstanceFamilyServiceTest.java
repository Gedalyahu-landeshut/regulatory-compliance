package com.genericsoftware.regplatform.core.service.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFamily;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceFamilyResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceFamilyRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceFamilyRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceFamilyRepository;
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

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

/**
 * Unit tests for SubstanceFamilyService.
 *
 * <p>
 * Tests CRUD operations with proper exception handling for duplicate and not found scenarios.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SubstanceFamilyService Unit Tests")
class SubstanceFamilyServiceTest {

    @Mock
    private SubstanceFamilyRepository repository;

    @InjectMocks
    private SubstanceFamilyService service;

    private UUID testId;
    private String testName;
    private SubstanceFamily testEntity;
    private SubstanceFamilyResponse testResponse;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        testName = "PRESERVATIVES";
        testEntity = SubstanceFamily.builder().id(testId).name(testName).build();
    }

    @Test
    @DisplayName("create returns SubstanceFamilyResponse when substance family is created successfully")
    void create_returnsResponse_when_successfullyCreated() {
        // Given
        CreateSubstanceFamilyRequest request = new CreateSubstanceFamilyRequest(testName);
        when(repository.existsByName(testName)).thenReturn(false);
        when(repository.save(any(SubstanceFamily.class))).thenReturn(testEntity);

        // When
        SubstanceFamilyResponse result = service.create(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo(testName);
        verify(repository).existsByName(testName);
        verify(repository).save(any(SubstanceFamily.class));
    }

    @Test
    @DisplayName("create throws DuplicateResourceException when substance family already exists")
    void create_throwsDuplicateException_when_substanceFamilyExists() {
        // Given
        CreateSubstanceFamilyRequest request = new CreateSubstanceFamilyRequest(testName);
        when(repository.existsByName(testName)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository).existsByName(testName);
        verify(repository, never()).save(any());
    }

  @Test
  @DisplayName("getById returns SubstanceFamilyResponse when substance family exists")
  void getById_returnsResponse_when_substanceFamilyExists() {
    // Given
    when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

    // When
    SubstanceFamilyResponse result = service.getById(testId);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(testId);
    assertThat(result.name()).isEqualTo(testName);
    verify(repository).findById(testId);
  }

  @Test
  @DisplayName("getById throws ResourceNotFoundException when substance family not found")
  void getById_throwsNotFoundException_when_substanceFamilyNotFound() {
    // Given
    when(repository.findById(testId)).thenReturn(Optional.empty());

    // When & Then
    assertThatThrownBy(() -> service.getById(testId))
        .isInstanceOf(ResourceNotFoundException.class);
    verify(repository).findById(testId);
  }

    @Test
    @DisplayName("getAll returns Page of SubstanceFamilyResponse when substance families exist")
    void getAll_returnsPage_when_substanceFamiliesExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<SubstanceFamily> page = new PageImpl<>(List.of(testEntity), pageable, 1);
        when(repository.findAll(pageable)).thenReturn(page);

        // When
        Page<SubstanceFamilyResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        verify(repository).findAll(pageable);
    }

    @Test
    @DisplayName("getAll returns empty Page when no substance families exist")
    void getAll_returnsEmptyPage_when_noSubstanceFamiliesExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<SubstanceFamily> emptyPage = new PageImpl<>(List.of(), pageable, 0);
        when(repository.findAll(pageable)).thenReturn(emptyPage);

        // When
        Page<SubstanceFamilyResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isZero();
        assertThat(result.getContent()).isEmpty();
        verify(repository).findAll(pageable);
    }

    @Test
    @DisplayName("update returns SubstanceFamilyResponse when substance family is updated successfully")
    void update_returnsResponse_when_successfullyUpdated() {
        // Given
        String updatedName = "EMULSIFIERS";
        UpdateSubstanceFamilyRequest request = new UpdateSubstanceFamilyRequest(updatedName, Optional.empty());
        SubstanceFamily updatedEntity = SubstanceFamily.builder().id(testId).name(updatedName).build();

        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.save(any(SubstanceFamily.class))).thenReturn(updatedEntity);

        // When
        SubstanceFamilyResponse result = service.update(testId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo(updatedName);
        verify(repository).findById(testId);
        verify(repository).save(any(SubstanceFamily.class));
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when substance family not found")
    void update_throwsNotFoundException_when_substanceFamilyNotFound() {
        // Given
        UpdateSubstanceFamilyRequest request = new UpdateSubstanceFamilyRequest("UPDATED", Optional.empty());
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(testId, request)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findById(testId);
        verify(repository, never()).save(any());
    }

  @Test
  @DisplayName("delete succeeds when substance family exists")
  void delete_succeeds_when_substanceFamilyExists() {
    // Given
    when(repository.existsById(testId)).thenReturn(true);

    // When
    service.delete(testId);

    // Then
    verify(repository).existsById(testId);
    verify(repository).deleteById(testId);
  }

  @Test
  @DisplayName("delete throws ResourceNotFoundException when substance family not found")
  void delete_throwsNotFoundException_when_substanceFamilyNotFound() {
    // Given
    when(repository.existsById(testId)).thenReturn(false);

    // When & Then
    assertThatThrownBy(() -> service.delete(testId))
        .isInstanceOf(ResourceNotFoundException.class);
    verify(repository).existsById(testId);
    verify(repository, never()).deleteById(any());
  }
}
