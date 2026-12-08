package com.genericsoftware.regplatform.core.service.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceAliasType;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceAliasTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceAliasTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceAliasTypeRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceAliasTypeRepository;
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
 * Unit tests for SubstanceAliasTypeService.
 *
 * <p>
 * Tests CRUD operations with proper exception handling for duplicate and not found scenarios.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SubstanceAliasTypeService Unit Tests")
class SubstanceAliasTypeServiceTest {

    @Mock
    private SubstanceAliasTypeRepository repository;

    @InjectMocks
    private SubstanceAliasTypeService service;

    private UUID testId;
    private String testName;
    private SubstanceAliasType testEntity;
    private SubstanceAliasTypeResponse testResponse;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        testName = "COMMON_NAME";
        testEntity = SubstanceAliasType.builder().id(testId).name(testName).build();
    }

    @Test
    @DisplayName("create returns SubstanceAliasTypeResponse when alias type is created successfully")
    void create_returnsResponse_when_successfullyCreated() {
        // Given
        CreateSubstanceAliasTypeRequest request = new CreateSubstanceAliasTypeRequest(testName, "Test description");
        when(repository.existsByName(testName)).thenReturn(false);
        when(repository.save(any(SubstanceAliasType.class))).thenReturn(testEntity);

        // When
        SubstanceAliasTypeResponse result = service.create(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo(testName);
        verify(repository).existsByName(testName);
        verify(repository).save(any(SubstanceAliasType.class));
    }

    @Test
    @DisplayName("create throws DuplicateResourceException when alias type already exists")
    void create_throwsDuplicateException_when_aliasTypeExists() {
        // Given
        CreateSubstanceAliasTypeRequest request = new CreateSubstanceAliasTypeRequest(testName, "Test description");
        when(repository.existsByName(testName)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository).existsByName(testName);
        verify(repository, never()).save(any());
    }

  @Test
  @DisplayName("getById returns SubstanceAliasTypeResponse when alias type exists")
  void getById_returnsResponse_when_aliasTypeExists() {
    // Given
    when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

    // When
    SubstanceAliasTypeResponse result = service.getById(testId);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(testId);
    assertThat(result.name()).isEqualTo(testName);
    verify(repository).findById(testId);
  }

  @Test
  @DisplayName("getById throws ResourceNotFoundException when alias type not found")
  void getById_throwsNotFoundException_when_aliasTypeNotFound() {
    // Given
    when(repository.findById(testId)).thenReturn(Optional.empty());

    // When & Then
    assertThatThrownBy(() -> service.getById(testId))
        .isInstanceOf(ResourceNotFoundException.class);
    verify(repository).findById(testId);
  }

    @Test
    @DisplayName("getAll returns Page of SubstanceAliasTypeResponse when alias types exist")
    void getAll_returnsPage_when_aliasTypesExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<SubstanceAliasType> page = new PageImpl<>(List.of(testEntity), pageable, 1);
        when(repository.findAll(pageable)).thenReturn(page);

        // When
        Page<SubstanceAliasTypeResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        verify(repository).findAll(pageable);
    }

    @Test
    @DisplayName("getAll returns empty Page when no alias types exist")
    void getAll_returnsEmptyPage_when_noSubstanceAliasTypesExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<SubstanceAliasType> emptyPage = new PageImpl<>(List.of(), pageable, 0);
        when(repository.findAll(pageable)).thenReturn(emptyPage);

        // When
        Page<SubstanceAliasTypeResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isZero();
        assertThat(result.getContent()).isEmpty();
        verify(repository).findAll(pageable);
    }

    @Test
    @DisplayName("update returns SubstanceAliasTypeResponse when alias type is updated successfully")
    void update_returnsResponse_when_successfullyUpdated() {
        // Given
        String updatedName = "SCIENTIFIC_NAME";
        UpdateSubstanceAliasTypeRequest request =
                new UpdateSubstanceAliasTypeRequest(Optional.of(updatedName), Optional.empty(), Optional.empty());
        SubstanceAliasType updatedEntity = SubstanceAliasType.builder().id(testId).name(updatedName).build();

        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.save(any(SubstanceAliasType.class))).thenReturn(updatedEntity);

        // When
        SubstanceAliasTypeResponse result = service.update(testId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo(updatedName);
        verify(repository).findById(testId);
        verify(repository).save(any(SubstanceAliasType.class));
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when alias type not found")
    void update_throwsNotFoundException_when_aliasTypeNotFound() {
        // Given
        UpdateSubstanceAliasTypeRequest request =
                new UpdateSubstanceAliasTypeRequest(Optional.of("UPDATED"), Optional.empty(), Optional.empty());
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(testId, request)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findById(testId);
        verify(repository, never()).save(any());
    }

  @Test
  @DisplayName("delete succeeds when alias type exists")
  void delete_succeeds_when_aliasTypeExists() {
    // Given
    when(repository.existsById(testId)).thenReturn(true);

    // When
    service.delete(testId);

    // Then
    verify(repository).existsById(testId);
    verify(repository).deleteById(testId);
  }

  @Test
  @DisplayName("delete throws ResourceNotFoundException when alias type not found")
  void delete_throwsNotFoundException_when_aliasTypeNotFound() {
    // Given
    when(repository.existsById(testId)).thenReturn(false);

    // When & Then
    assertThatThrownBy(() -> service.delete(testId))
        .isInstanceOf(ResourceNotFoundException.class);
    verify(repository).existsById(testId);
    verify(repository, never()).deleteById(any());
  }
}
