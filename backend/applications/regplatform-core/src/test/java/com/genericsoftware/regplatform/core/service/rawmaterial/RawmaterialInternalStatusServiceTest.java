package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialInternalStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.InternalStatus;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialInternalStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialInternalStatusResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialInternalStatusRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialInternalStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.InternalStatusReferenceDataRepository;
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
 * Unit tests for RawmaterialInternalStatusService.
 *
 * <p>
 * Tests CRUD operations with proper exception handling for duplicate and not found scenarios.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RawmaterialInternalStatusService Unit Tests")
class RawmaterialInternalStatusServiceTest {

    @Mock
    private RawmaterialInternalStatusRepository repository;

    @Mock
    private InternalStatusReferenceDataRepository internalStatusRepository;

    @InjectMocks
    private RawmaterialInternalStatusService service;

    private UUID testId;
    private UUID testRawmaterialId;
    private UUID testInternalStatusId;
    private RawmaterialInternalStatus testEntity;
    private InternalStatus testInternalStatus;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        testRawmaterialId = UUID.randomUUID();
        testInternalStatusId = UUID.randomUUID();

        // Create mock InternalStatus entity
        testInternalStatus =
                InternalStatus.builder().id(testInternalStatusId).code("STATUS001").color("#00FF00").build();

        testEntity = RawmaterialInternalStatus.builder().id(testId).rawmaterialId(testRawmaterialId)
                .internalStatusId(testInternalStatusId).internalStatus(testInternalStatus).build();
    }

    // ==================== Create Tests ====================

    @Test
    @DisplayName("create returns RawmaterialInternalStatusResponse when association is created successfully")
    void create_returnsResponse_when_successfullyCreated() {
        // Given
        CreateRawmaterialInternalStatusRequest request =
                new CreateRawmaterialInternalStatusRequest(testRawmaterialId, testInternalStatusId);
        when(repository.existsByRawmaterialId(testRawmaterialId)).thenReturn(false);
        when(internalStatusRepository.findById(testInternalStatusId)).thenReturn(Optional.of(testInternalStatus));
        when(repository.save(any(RawmaterialInternalStatus.class))).thenReturn(testEntity);

        // When
        RawmaterialInternalStatusResponse result = service.create(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.rawmaterialId()).isEqualTo(testRawmaterialId);
        assertThat(result.internalStatusId()).isEqualTo(testInternalStatusId);
        verify(repository).existsByRawmaterialId(testRawmaterialId);
        verify(internalStatusRepository).findById(testInternalStatusId);
        verify(repository).save(any(RawmaterialInternalStatus.class));
    }

    @Test
    @DisplayName("create throws DuplicateResourceException when rawmaterial already has an internal status")
    void create_throwsDuplicateException_when_rawmaterialAlreadyHasInternalStatus() {
        // Given
        CreateRawmaterialInternalStatusRequest request =
                new CreateRawmaterialInternalStatusRequest(testRawmaterialId, testInternalStatusId);
        when(repository.existsByRawmaterialId(testRawmaterialId)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository).existsByRawmaterialId(testRawmaterialId);
        verify(repository, never()).save(any());
    }

    // ==================== Get By ID Tests ====================

    @Test
    @DisplayName("getById returns RawmaterialInternalStatusResponse when association exists")
    void getById_returnsResponse_when_associationExists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

        // When
        RawmaterialInternalStatusResponse result = service.getById(testId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(testId);
        assertThat(result.rawmaterialId()).isEqualTo(testRawmaterialId);
        assertThat(result.internalStatusId()).isEqualTo(testInternalStatusId);
        verify(repository).findById(testId);
    }

    @Test
    @DisplayName("getById throws ResourceNotFoundException when association not found")
    void getById_throwsNotFoundException_when_associationNotFound() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.getById(testId)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findById(testId);
    }

    // ==================== Get All Tests ====================

    @Test
    @DisplayName("getAll returns Page of RawmaterialInternalStatusResponse when associations exist")
    void getAll_returnsPage_when_associationsExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<RawmaterialInternalStatus> page = new PageImpl<>(List.of(testEntity), pageable, 1);
        when(repository.findAll(pageable)).thenReturn(page);

        // When
        Page<RawmaterialInternalStatusResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        verify(repository).findAll(pageable);
    }

    @Test
    @DisplayName("getAll returns empty Page when no associations exist")
    void getAll_returnsEmptyPage_when_noAssociationsExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<RawmaterialInternalStatus> emptyPage = new PageImpl<>(List.of(), pageable, 0);
        when(repository.findAll(pageable)).thenReturn(emptyPage);

        // When
        Page<RawmaterialInternalStatusResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isZero();
        assertThat(result.getContent()).isEmpty();
        verify(repository).findAll(pageable);
    }

    // ==================== Update Tests ====================

    @Test
    @DisplayName("update returns RawmaterialInternalStatusResponse when association is updated successfully")
    void update_returnsResponse_when_successfullyUpdated() {
        // Given
        UUID newInternalStatusId = UUID.randomUUID();
        UpdateRawmaterialInternalStatusRequest request =
                new UpdateRawmaterialInternalStatusRequest(Optional.of(newInternalStatusId));

        InternalStatus newInternalStatus =
                InternalStatus.builder().id(newInternalStatusId).code("STATUS002").color("#FF0000").build();
        RawmaterialInternalStatus updatedEntity =
                RawmaterialInternalStatus.builder().id(testId).rawmaterialId(testRawmaterialId)
                        .internalStatusId(newInternalStatusId).internalStatus(newInternalStatus).build();

        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.save(any(RawmaterialInternalStatus.class))).thenReturn(updatedEntity);

        // When
        RawmaterialInternalStatusResponse result = service.update(testId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.internalStatusId()).isEqualTo(newInternalStatusId);
        verify(repository).findById(testId);
        verify(repository).save(any(RawmaterialInternalStatus.class));
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when association not found")
    void update_throwsNotFoundException_when_associationNotFound() {
        // Given
        UpdateRawmaterialInternalStatusRequest request =
                new UpdateRawmaterialInternalStatusRequest(Optional.of(UUID.randomUUID()));
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(testId, request)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findById(testId);
        verify(repository, never()).save(any());
    }

    // ==================== Get By RawmaterialId Tests ====================

    @Test
    @DisplayName("getByRawmaterialId returns RawmaterialInternalStatusResponse when internal status exists for rawmaterial")
    void getByRawmaterialId_returnsResponse_when_internalStatusExists() {
        // Given
        when(repository.findByRawmaterialId(testRawmaterialId)).thenReturn(Optional.of(testEntity));

        // When
        RawmaterialInternalStatusResponse result = service.getByRawmaterialId(testRawmaterialId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.rawmaterialId()).isEqualTo(testRawmaterialId);
        assertThat(result.internalStatusId()).isEqualTo(testInternalStatusId);
        verify(repository).findByRawmaterialId(testRawmaterialId);
    }

    @Test
    @DisplayName("getByRawmaterialId throws ResourceNotFoundException when internal status not found for rawmaterial")
    void getByRawmaterialId_throwsNotFoundException_when_internalStatusNotFound() {
        // Given
        when(repository.findByRawmaterialId(testRawmaterialId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.getByRawmaterialId(testRawmaterialId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findByRawmaterialId(testRawmaterialId);
    }

    // ==================== Delete Tests ====================

    @Test
    @DisplayName("delete succeeds when association exists")
    void delete_succeeds_when_associationExists() {
        // Given
        when(repository.existsById(testId)).thenReturn(true);

        // When
        service.delete(testId);

        // Then
        verify(repository).existsById(testId);
        verify(repository).deleteById(testId);
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when association not found")
    void delete_throwsNotFoundException_when_associationNotFound() {
        // Given
        when(repository.existsById(testId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.delete(testId)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).existsById(testId);
        verify(repository, never()).deleteById(any());
    }
}
