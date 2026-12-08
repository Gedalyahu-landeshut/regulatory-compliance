package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.SpmStatus;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateSpmStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.SpmStatusResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateSpmStatusRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.SpmStatusRepository;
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

/**
 * Unit tests for SpmStatusService.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SpmStatusService Unit Tests")
class SpmStatusServiceTest {

    @Mock
    private SpmStatusRepository repository;

    @InjectMocks
    private SpmStatusService service;

    private UUID testId;
    private SpmStatus testEntity;
    private CreateSpmStatusRequest validCreateRequest;
    private UpdateSpmStatusRequest validUpdateRequest;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();

        testEntity =
                SpmStatus.builder().id(testId).statusValue("Banned").statusJustification("SPM banned in EU regulations")
                        .assessmentMethod("Laboratory analysis per ISO 21929")
                        .results("No SPM detected in raw material sample").build();
        testEntity.setCreatedDate(ZonedDateTime.now(ZoneId.of("UTC")));
        testEntity.setModifiedDate(ZonedDateTime.now(ZoneId.of("UTC")));
        testEntity.setCreatedBy("sysadmin");
        testEntity.setModifiedBy("sysadmin");

        validCreateRequest = new CreateSpmStatusRequest("Banned", "SPM banned in EU regulations",
                "Laboratory analysis per ISO 21929", "No SPM detected in raw material sample");
        validUpdateRequest =
                new UpdateSpmStatusRequest(null, Optional.of("Derogation 4A"), Optional.of("Updated justification"),
                        Optional.of("Updated method"), Optional.of("Updated results"), Optional.empty());
    }

    // =====================================
    // Create Tests
    // =====================================

    @Test
    @DisplayName("Create saves SPM status when statusValue not exists")
    void create_savesSpmStatus_when_statusValueNotExists() {
        // Given
        when(repository.existsByStatusValue("Banned")).thenReturn(false);
        when(repository.save(any(SpmStatus.class))).thenReturn(testEntity);

        // When
        SpmStatusResponse response = service.create(validCreateRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(testId);
        assertThat(response.statusValue()).isEqualTo("Banned");
        assertThat(response.statusJustification()).isEqualTo("SPM banned in EU regulations");
        verify(repository).existsByStatusValue("Banned");
        verify(repository).save(any(SpmStatus.class));
    }

    @Test
    @DisplayName("Create throws DuplicateResourceException when statusValue exists")
    void create_throwsDuplicateException_when_statusValueExists() {
        // Given
        when(repository.existsByStatusValue("Banned")).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> service.create(validCreateRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("exception.duplicate.spm.status.value");

        verify(repository).existsByStatusValue("Banned");
        verify(repository, never()).save(any());
    }

    // =====================================
    // Find by ID Tests
    // =====================================

    @Test
    @DisplayName("FindById returns SPM status when exists")
    void findById_returnsSpmStatus_when_exists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

        // When
        SpmStatusResponse response = service.findById(testId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(testId);
        assertThat(response.statusValue()).isEqualTo("Banned");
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
                .hasMessageContaining("exception.spm.status.not.found.by.id");

        verify(repository).findById(testId);
    }

    // =====================================
    // Find by Status Value Tests
    // =====================================

    @Test
    @DisplayName("FindByStatusValue returns SPM status when exists")
    void findByStatusValue_returnsSpmStatus_when_exists() {
        // Given
        when(repository.findByStatusValue("Banned")).thenReturn(Optional.of(testEntity));

        // When
        SpmStatusResponse response = service.findByStatusValue("Banned");

        // Then
        assertThat(response).isNotNull();
        assertThat(response.statusValue()).isEqualTo("Banned");
        verify(repository).findByStatusValue("Banned");
    }

    @Test
    @DisplayName("FindByStatusValue throws ResourceNotFoundException when not exists")
    void findByStatusValue_throwsNotFoundException_when_notExists() {
        // Given
        when(repository.findByStatusValue("NonExistent")).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.findByStatusValue("NonExistent"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.spm.status.not.found.by.value");

        verify(repository).findByStatusValue("NonExistent");
    }

    // =====================================
    // Find All Tests
    // =====================================

    @Test
    @DisplayName("FindAll returns paginated SPM statuses")
    void findAll_returnsPaginatedSpmStatuses() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<SpmStatus> entityPage = new PageImpl<>(List.of(testEntity), pageable, 1);
        when(repository.findAll(pageable)).thenReturn(entityPage);

        // When
        Page<SpmStatusResponse> response = service.findAll(pageable);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getTotalElements()).isEqualTo(1);
        assertThat(response.getContent().get(0).statusValue()).isEqualTo("Banned");
        verify(repository).findAll(pageable);
    }

    @Test
    @DisplayName("FindAll returns empty page when no SPM statuses exist")
    void findAll_returnsEmptyPage_when_noSpmStatusesExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<SpmStatus> entityPage = new PageImpl<>(List.of(), pageable, 0);
        when(repository.findAll(pageable)).thenReturn(entityPage);

        // When
        Page<SpmStatusResponse> response = service.findAll(pageable);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getContent()).isEmpty();
        assertThat(response.getTotalElements()).isZero();
        verify(repository).findAll(pageable);
    }

    // =====================================
    // Update Tests
    // =====================================

    @Test
    @DisplayName("Update succeeds when SPM status exists and statusValue is unique")
    void update_succeeds_when_spmStatusExistsAndStatusValueUnique() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByStatusValueAndIdNot("Derogation 4A", testId)).thenReturn(false);

        SpmStatus updatedEntity = SpmStatus.builder()
                .id(testId)
                .statusValue("Derogation 4A")
                .statusJustification("Updated justification")
                .assessmentMethod("Updated method")
                .results("Updated results")
                .build();
        updatedEntity.setCreatedDate(testEntity.getCreatedDate());
        updatedEntity.setModifiedDate(ZonedDateTime.now(ZoneId.of("UTC")));
        updatedEntity.setCreatedBy(testEntity.getCreatedBy());
        updatedEntity.setModifiedBy("regaffairs");

        when(repository.saveAndFlush(any(SpmStatus.class))).thenReturn(updatedEntity);

        // When
        SpmStatusResponse response = service.update(testId, validUpdateRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.statusValue()).isEqualTo("Derogation 4A");
        verify(repository).findById(testId);
        verify(repository).existsByStatusValueAndIdNot("Derogation 4A", testId);
        verify(repository).saveAndFlush(any(SpmStatus.class));
    }

    @Test
    @DisplayName("Update throws ResourceNotFoundException when SPM status not exists")
    void update_throwsNotFoundException_when_spmStatusNotExists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.update(testId, validUpdateRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.spm.status.not.found.by.id");

        verify(repository).findById(testId);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Update throws DuplicateResourceException when statusValue already exists")
    void update_throwsDuplicateException_when_statusValueAlreadyExists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByStatusValueAndIdNot("Derogation 4A", testId)).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> service.update(testId, validUpdateRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("exception.duplicate.spm.status.value");

        verify(repository).findById(testId);
        verify(repository).existsByStatusValueAndIdNot("Derogation 4A", testId);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Update with partial fields succeeds when valid")
    void update_partialFields_succeeds() {
        // Given
        UpdateSpmStatusRequest partialRequest = new UpdateSpmStatusRequest(null, Optional.of("Updated Status"),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByStatusValueAndIdNot("Updated Status", testId)).thenReturn(false);

        SpmStatus updatedEntity = SpmStatus.builder().id(testId).statusValue("Updated Status")
                .statusJustification("SPM banned in EU regulations")
                .assessmentMethod("Laboratory analysis per ISO 21929").results("No SPM detected in raw material sample")
                .build();
        updatedEntity.setCreatedDate(testEntity.getCreatedDate());
        updatedEntity.setModifiedDate(ZonedDateTime.now(ZoneId.of("UTC")));
        updatedEntity.setCreatedBy(testEntity.getCreatedBy());
        updatedEntity.setModifiedBy("regaffairs");

        when(repository.saveAndFlush(any(SpmStatus.class))).thenReturn(updatedEntity);

        // When
        SpmStatusResponse response = service.update(testId, partialRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.statusValue()).isEqualTo("Updated Status");
        verify(repository).findById(testId);
        verify(repository).saveAndFlush(any(SpmStatus.class));
    }

    // =====================================
    // Delete Tests
    // =====================================

    @Test
    @DisplayName("Delete succeeds when SPM status exists")
    void delete_succeeds_when_spmStatusExists() {
        // Given
        when(repository.existsById(testId)).thenReturn(true);

        // When
        service.delete(testId);

        // Then
        verify(repository).existsById(testId);
        verify(repository).deleteById(testId);
    }

    @Test
    @DisplayName("Delete throws ResourceNotFoundException when SPM status not exists")
    void delete_throwsNotFoundException_when_spmStatusNotExists() {
        // Given
        when(repository.existsById(testId)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> service.delete(testId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.spm.status.not.found.by.id");

        verify(repository).existsById(testId);
        verify(repository, never()).deleteById(any());
    }
}
