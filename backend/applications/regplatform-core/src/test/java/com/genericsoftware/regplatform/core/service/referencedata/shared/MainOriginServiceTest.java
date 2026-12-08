package com.genericsoftware.regplatform.core.service.referencedata.shared;

import com.genericsoftware.regplatform.core.domain.referencedata.shared.MainOrigin;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.CreateMainOriginRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.MainOriginResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.UpdateMainOriginRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.MainOriginRepository;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for MainOriginService.
 *
 * <p>
 * Tests CRUD operations with proper exception handling for duplicate and not found scenarios.
 *
 * @since 4.1.1
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MainOriginService Unit Tests")
class MainOriginServiceTest {

    @Mock
    private MainOriginRepository repository;

    @InjectMocks
    private MainOriginService service;

    private UUID testId;
    private String testName;
    private MainOrigin testEntity;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        testName = "Natural";
        testEntity = MainOrigin.builder().id(testId).name(testName).build();
    }

    @Test
    @DisplayName("create returns MainOriginResponse when main origin is created successfully")
    void create_returnsResponse_when_successfullyCreated() {
        // Given
        CreateMainOriginRequest request = new CreateMainOriginRequest(testName);
        when(repository.existsByName(testName)).thenReturn(false);
        when(repository.save(any(MainOrigin.class))).thenReturn(testEntity);

        // When
        MainOriginResponse result = service.create(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo(testName);
        assertThat(result.id()).isEqualTo(testId);
        verify(repository).existsByName(testName);
        verify(repository).save(any(MainOrigin.class));
    }

    @Test
    @DisplayName("create throws DuplicateResourceException when main origin already exists")
    void create_throwsDuplicateException_when_mainOriginExists() {
        // Given
        CreateMainOriginRequest request = new CreateMainOriginRequest(testName);
        when(repository.existsByName(testName)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository).existsByName(testName);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("getById returns MainOriginResponse when main origin exists")
    void getById_returnsResponse_when_mainOriginExists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

        // When
        MainOriginResponse result = service.getById(testId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(testId);
        assertThat(result.name()).isEqualTo(testName);
        verify(repository).findById(testId);
    }

    @Test
    @DisplayName("getById throws ResourceNotFoundException when main origin not found")
    void getById_throwsNotFoundException_when_mainOriginNotFound() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.getById(testId)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findById(testId);
    }

    @Test
    @DisplayName("getAll returns Page of MainOriginResponse when main origins exist")
    void getAll_returnsPage_when_mainOriginsExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<MainOrigin> page = new PageImpl<>(List.of(testEntity), pageable, 1);
        when(repository.findAll(pageable)).thenReturn(page);

        // When
        Page<MainOriginResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        verify(repository).findAll(pageable);
    }

    @Test
    @DisplayName("getAll returns empty Page when no main origins exist")
    void getAll_returnsEmptyPage_when_noMainOriginsExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<MainOrigin> emptyPage = new PageImpl<>(List.of(), pageable, 0);
        when(repository.findAll(pageable)).thenReturn(emptyPage);

        // When
        Page<MainOriginResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(0);
        assertThat(result.getContent()).isEmpty();
        verify(repository).findAll(pageable);
    }

    @Test
    @DisplayName("update returns MainOriginResponse when main origin is updated successfully")
    void update_returnsResponse_when_successfullyUpdated() {
        // Given
        String newName = "Synthetic";
        UpdateMainOriginRequest request = new UpdateMainOriginRequest(Optional.of(newName), Optional.empty());
        MainOrigin updatedEntity = MainOrigin.builder().id(testId).name(newName).build();

        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByNameAndIdNot(newName, testId)).thenReturn(false);
        when(repository.save(any(MainOrigin.class))).thenReturn(updatedEntity);

        // When
        MainOriginResponse result = service.update(testId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo(newName);
        verify(repository).findById(testId);
        verify(repository).existsByNameAndIdNot(newName, testId);
        verify(repository).save(any(MainOrigin.class));
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when main origin not found")
    void update_throwsNotFoundException_when_mainOriginNotFound() {
        // Given
        UpdateMainOriginRequest request = new UpdateMainOriginRequest(Optional.of("NewName"), Optional.empty());
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(testId, request)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findById(testId);
    }

    @Test
    @DisplayName("update throws DuplicateResourceException when new name already exists")
    void update_throwsDuplicateException_when_newNameExists() {
        // Given
        String newName = "Synthetic";
        UpdateMainOriginRequest request = new UpdateMainOriginRequest(Optional.of(newName), Optional.empty());
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByNameAndIdNot(newName, testId)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.update(testId, request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository).findById(testId);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("delete removes main origin when it exists")
    void delete_removesMainOrigin_when_exists() {
        // Given
        when(repository.existsById(testId)).thenReturn(true);

        // When
        service.delete(testId);

        // Then
        verify(repository).existsById(testId);
        verify(repository).deleteById(testId);
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when main origin not found")
    void delete_throwsNotFoundException_when_mainOriginNotFound() {
        // Given
        when(repository.existsById(testId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.delete(testId)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).existsById(testId);
        verify(repository, never()).deleteById(any());
    }
}
