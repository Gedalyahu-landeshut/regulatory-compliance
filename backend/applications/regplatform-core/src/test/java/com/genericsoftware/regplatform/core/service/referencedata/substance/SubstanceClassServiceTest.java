package com.genericsoftware.regplatform.core.service.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceClass;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceClassResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceClassRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceClassRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceClassRepository;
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
 * Unit tests for SubstanceClassService.
 *
 * <p>
 * Tests CRUD operations with proper exception handling for duplicate and not found scenarios.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SubstanceClassService Unit Tests")
class SubstanceClassServiceTest {

    @Mock
    private SubstanceClassRepository repository;

    @InjectMocks
    private SubstanceClassService service;

    private UUID testId;
    private String testName;
    private SubstanceClass testEntity;
    private SubstanceClassResponse testResponse;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        testName = "FRAGRANCE";
        testEntity = SubstanceClass.builder().id(testId).name(testName).build();
    }

    // ==================== Create Tests ====================

    @Test
    @DisplayName("create returns SubstanceClassResponse when class is created successfully")
    void create_returnsResponse_when_successfullyCreated() {
        // Given
        CreateSubstanceClassRequest request = new CreateSubstanceClassRequest(testName);
        when(repository.existsByName(testName)).thenReturn(false);
        when(repository.save(any(SubstanceClass.class))).thenReturn(testEntity);

        // When
        SubstanceClassResponse result = service.create(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo(testName);
        verify(repository).existsByName(testName);
        verify(repository).save(any(SubstanceClass.class));
    }

    @Test
    @DisplayName("create throws DuplicateResourceException when class already exists")
    void create_throwsDuplicateException_when_classExists() {
        // Given
        CreateSubstanceClassRequest request = new CreateSubstanceClassRequest(testName);
        when(repository.existsByName(testName)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository).existsByName(testName);
        verify(repository, never()).save(any());
    }

    // ==================== Get By ID Tests ====================

  @Test
  @DisplayName("getById returns SubstanceClassResponse when class exists")
  void getById_returnsResponse_when_classExists() {
    // Given
    when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

    // When
    SubstanceClassResponse result = service.getById(testId);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(testId);
    assertThat(result.name()).isEqualTo(testName);
    verify(repository).findById(testId);
  }

  @Test
  @DisplayName("getById throws ResourceNotFoundException when class not found")
  void getById_throwsNotFoundException_when_classNotFound() {
    // Given
    when(repository.findById(testId)).thenReturn(Optional.empty());

    // When & Then
    assertThatThrownBy(() -> service.getById(testId))
        .isInstanceOf(ResourceNotFoundException.class);
    verify(repository).findById(testId);
  }

    // ==================== Get All Tests ====================

    @Test
    @DisplayName("getAll returns Page of SubstanceClassResponse when classes exist")
    void getAll_returnsPage_when_classesExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<SubstanceClass> page = new PageImpl<>(List.of(testEntity), pageable, 1);
        when(repository.findAll(pageable)).thenReturn(page);

        // When
        Page<SubstanceClassResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).name()).isEqualTo(testName);
        verify(repository).findAll(pageable);
    }

    @Test
    @DisplayName("getAll returns empty Page when no classes exist")
    void getAll_returnsEmptyPage_when_noClassesExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<SubstanceClass> emptyPage = new PageImpl<>(List.of(), pageable, 0);
        when(repository.findAll(pageable)).thenReturn(emptyPage);

        // When
        Page<SubstanceClassResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isZero();
        assertThat(result.getContent()).isEmpty();
        verify(repository).findAll(pageable);
    }

    // ==================== Update Tests ====================

    @Test
    @DisplayName("update returns SubstanceClassResponse when class is updated successfully")
    void update_returnsResponse_when_successfullyUpdated() {
        // Given
        String updatedName = "UPDATED_CLASSIFICATION";
        UpdateSubstanceClassRequest request = new UpdateSubstanceClassRequest(updatedName, Optional.empty());
        SubstanceClass updatedEntity = SubstanceClass.builder().id(testId).name(updatedName).build();

        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.save(any(SubstanceClass.class))).thenReturn(updatedEntity);

        // When
        SubstanceClassResponse result = service.update(testId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo(updatedName);
        verify(repository).findById(testId);
        verify(repository).save(any(SubstanceClass.class));
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when class not found")
    void update_throwsNotFoundException_when_classNotFound() {
        // Given
        UpdateSubstanceClassRequest request = new UpdateSubstanceClassRequest("UPDATED", Optional.empty());
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(testId, request)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findById(testId);
        verify(repository, never()).save(any());
    }

    // ==================== Delete Tests ====================

  @Test
  @DisplayName("delete succeeds when class exists")
  void delete_succeeds_when_classExists() {
    // Given
    when(repository.existsById(testId)).thenReturn(true);

    // When
    service.delete(testId);

    // Then
    verify(repository).existsById(testId);
    verify(repository).deleteById(testId);
  }

  @Test
  @DisplayName("delete throws ResourceNotFoundException when class not found")
  void delete_throwsNotFoundException_when_classNotFound() {
    // Given
    when(repository.existsById(testId)).thenReturn(false);

    // When & Then
    assertThatThrownBy(() -> service.delete(testId))
        .isInstanceOf(ResourceNotFoundException.class);
    verify(repository).existsById(testId);
    verify(repository, never()).deleteById(any());
  }
}
