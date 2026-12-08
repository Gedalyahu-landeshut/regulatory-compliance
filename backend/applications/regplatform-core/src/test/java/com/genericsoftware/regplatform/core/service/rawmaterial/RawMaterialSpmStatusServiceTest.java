package com.genericsoftware.regplatform.core.service.rawmaterial;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpmStatus;
import com.genericsoftware.regplatform.core.domain.rawmaterial.SpmStatus;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialSpmStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialSpmStatusResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialSpmStatusRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSpmStatusRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.SpmStatusRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for RawMaterialSpmStatusService.
 *
 * <p>
 * Tests cover CRUD operations, validations, and error handling for SPM status assessment linking entities.
 * </p>
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RawMaterialSpmStatusService")
class RawMaterialSpmStatusServiceTest {

    @Mock
    private RawMaterialSpmStatusRepository repository;

    @Mock
    private RawMaterialRepository rawMaterialRepository;

    @Mock
    private SpmStatusRepository spmStatusRepository;

    @InjectMocks
    private RawMaterialSpmStatusService service;

    private static final UUID RAW_MATERIAL_ID = UUID.randomUUID();
    private static final UUID SPM_STATUS_ID = UUID.randomUUID();
    private static final UUID ASSESSMENT_ID = UUID.randomUUID();

    @Test
    @DisplayName("create should assign SPM status to raw material when both exist")
    void testCreate_Success() {
        // Given
        var request = new CreateRawMaterialSpmStatusRequest(SPM_STATUS_ID, "SPM banned in EU", "Laboratory analysis",
                "No SPM detected");

        var rawMaterial = RawMaterial.builder().id(RAW_MATERIAL_ID).commercialName("Test Material").build();

        var spmStatus = SpmStatus.builder().id(SPM_STATUS_ID).statusValue("Banned").build();

        var savedAssessment = RawMaterialSpmStatus.builder().id(ASSESSMENT_ID).rawMaterial(rawMaterial)
                .spmStatus(spmStatus).statusJustification("SPM banned in EU").assessmentMethod("Laboratory analysis")
                .results("No SPM detected").build();

        when(rawMaterialRepository.findById(RAW_MATERIAL_ID)).thenReturn(Optional.of(rawMaterial));
        when(repository.existsByRawMaterialId(RAW_MATERIAL_ID)).thenReturn(false);
        when(spmStatusRepository.findById(SPM_STATUS_ID)).thenReturn(Optional.of(spmStatus));
        when(repository.save(any(RawMaterialSpmStatus.class))).thenReturn(savedAssessment);

        // When
        RawMaterialSpmStatusResponse response = service.create(RAW_MATERIAL_ID, request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(ASSESSMENT_ID);
        assertThat(response.statusJustification()).isEqualTo("SPM banned in EU");
        verify(rawMaterialRepository).findById(RAW_MATERIAL_ID);
        verify(spmStatusRepository).findById(SPM_STATUS_ID);
        verify(repository).save(any(RawMaterialSpmStatus.class));
    }

    @Test
    @DisplayName("create should throw when raw material not found")
    void testCreate_RawMaterialNotFound() {
        // Given
        var request = new CreateRawMaterialSpmStatusRequest(SPM_STATUS_ID, "SPM banned in EU", "Laboratory analysis",
                "No SPM detected");

        when(rawMaterialRepository.findById(RAW_MATERIAL_ID)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.create(RAW_MATERIAL_ID, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(spmStatusRepository, never()).findById(any());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create should throw when raw material already has SPM status assessment")
    void testCreate_DuplicateAssessment() {
        // Given
        var request = new CreateRawMaterialSpmStatusRequest(SPM_STATUS_ID, "SPM banned in EU", "Laboratory analysis",
                "No SPM detected");

        var rawMaterial = RawMaterial.builder().id(RAW_MATERIAL_ID).commercialName("Test Material").build();

        when(rawMaterialRepository.findById(RAW_MATERIAL_ID)).thenReturn(Optional.of(rawMaterial));
        when(repository.existsByRawMaterialId(RAW_MATERIAL_ID)).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> service.create(RAW_MATERIAL_ID, request))
                .isInstanceOf(DuplicateResourceException.class);
        verify(spmStatusRepository, never()).findById(any());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create should throw when SPM status not found")
    void testCreate_SpmStatusNotFound() {
        // Given
        var request = new CreateRawMaterialSpmStatusRequest(SPM_STATUS_ID, "SPM banned in EU", "Laboratory analysis",
                "No SPM detected");

        var rawMaterial = RawMaterial.builder().id(RAW_MATERIAL_ID).commercialName("Test Material").build();

        when(rawMaterialRepository.findById(RAW_MATERIAL_ID)).thenReturn(Optional.of(rawMaterial));
        when(repository.existsByRawMaterialId(RAW_MATERIAL_ID)).thenReturn(false);
        when(spmStatusRepository.findById(SPM_STATUS_ID)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.create(RAW_MATERIAL_ID, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("findByRawMaterialId should return assessment when found")
    void testFindByRawMaterialId_Success() {
        // Given
        var rawMaterial = RawMaterial.builder().id(RAW_MATERIAL_ID).commercialName("Test Material").build();

        var spmStatus = SpmStatus.builder().id(SPM_STATUS_ID).statusValue("Banned").build();

        var assessment = RawMaterialSpmStatus.builder().id(ASSESSMENT_ID).rawMaterial(rawMaterial).spmStatus(spmStatus)
                .statusJustification("SPM banned in EU").assessmentMethod("Laboratory analysis")
                .results("No SPM detected").build();

        when(repository.findByRawMaterialId(RAW_MATERIAL_ID)).thenReturn(Optional.of(assessment));

        // When
        RawMaterialSpmStatusResponse response = service.findByRawMaterialId(RAW_MATERIAL_ID);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(ASSESSMENT_ID);
        verify(repository).findByRawMaterialId(RAW_MATERIAL_ID);
    }

    @Test
    @DisplayName("findByRawMaterialId should throw when assessment not found")
    void testFindByRawMaterialId_NotFound() {
        // Given
        when(repository.findByRawMaterialId(RAW_MATERIAL_ID)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.findByRawMaterialId(RAW_MATERIAL_ID))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("findById should return assessment when found")
    void testFindById_Success() {
        // Given
        var rawMaterial = RawMaterial.builder().id(RAW_MATERIAL_ID).commercialName("Test Material").build();

        var spmStatus = SpmStatus.builder().id(SPM_STATUS_ID).statusValue("Banned").build();

        var assessment = RawMaterialSpmStatus.builder().id(ASSESSMENT_ID).rawMaterial(rawMaterial).spmStatus(spmStatus)
                .statusJustification("SPM banned in EU").assessmentMethod("Laboratory analysis")
                .results("No SPM detected").build();

        when(repository.findById(ASSESSMENT_ID)).thenReturn(Optional.of(assessment));

        // When
        RawMaterialSpmStatusResponse response = service.findById(ASSESSMENT_ID);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(ASSESSMENT_ID);
        verify(repository).findById(ASSESSMENT_ID);
    }

    @Test
    @DisplayName("findById should throw when assessment not found")
    void testFindById_NotFound() {
        // Given
        when(repository.findById(ASSESSMENT_ID)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.findById(ASSESSMENT_ID))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("update should modify assessment fields when found")
    void testUpdate_Success() {
        // Given
        var updateRequest = new UpdateRawMaterialSpmStatusRequest(Optional.of("Updated justification"),
                Optional.empty(), Optional.of("Updated results"));

        var rawMaterial = RawMaterial.builder().id(RAW_MATERIAL_ID).commercialName("Test Material").build();

        var spmStatus = SpmStatus.builder().id(SPM_STATUS_ID).statusValue("Banned").build();

        var assessment = RawMaterialSpmStatus.builder().id(ASSESSMENT_ID).rawMaterial(rawMaterial).spmStatus(spmStatus)
                .statusJustification("Original justification").assessmentMethod("Original method")
                .results("Original results").build();

        var updatedAssessment = RawMaterialSpmStatus.builder().id(ASSESSMENT_ID).rawMaterial(rawMaterial)
                .spmStatus(spmStatus).statusJustification("Updated justification").assessmentMethod("Original method")
                .results("Updated results").build();

        when(rawMaterialRepository.existsById(RAW_MATERIAL_ID)).thenReturn(true);
        when(repository.findByRawMaterialId(RAW_MATERIAL_ID)).thenReturn(Optional.of(assessment));
        when(repository.saveAndFlush(any(RawMaterialSpmStatus.class))).thenReturn(updatedAssessment);

        // When
        RawMaterialSpmStatusResponse response = service.update(RAW_MATERIAL_ID, updateRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.statusJustification()).isEqualTo("Updated justification");
        assertThat(response.results()).isEqualTo("Updated results");
        verify(repository).saveAndFlush(any(RawMaterialSpmStatus.class));
    }

    @Test
    @DisplayName("update should throw when raw material not found")
    void testUpdate_RawMaterialNotFound() {
        // Given
        var updateRequest = new UpdateRawMaterialSpmStatusRequest(Optional.of("Updated justification"),
                Optional.empty(), Optional.empty());

        when(rawMaterialRepository.existsById(RAW_MATERIAL_ID)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> service.update(RAW_MATERIAL_ID, updateRequest))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("update should throw when assessment not found for raw material")
    void testUpdate_AssessmentNotFound() {
        // Given
        var updateRequest = new UpdateRawMaterialSpmStatusRequest(Optional.of("Updated justification"),
                Optional.empty(), Optional.empty());

        when(rawMaterialRepository.existsById(RAW_MATERIAL_ID)).thenReturn(true);
        when(repository.findByRawMaterialId(RAW_MATERIAL_ID)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.update(RAW_MATERIAL_ID, updateRequest))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("delete should remove assessment when it exists")
    void testDelete_Success() {
        // Given
        when(rawMaterialRepository.existsById(RAW_MATERIAL_ID)).thenReturn(true);
        when(repository.existsByRawMaterialId(RAW_MATERIAL_ID)).thenReturn(true);

        // When
        service.delete(RAW_MATERIAL_ID);

        // Then
        verify(repository).deleteByRawMaterialId(RAW_MATERIAL_ID);
    }

    @Test
    @DisplayName("delete should throw when raw material not found")
    void testDelete_RawMaterialNotFound() {
        // Given
        when(rawMaterialRepository.existsById(RAW_MATERIAL_ID)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> service.delete(RAW_MATERIAL_ID))
            .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).deleteByRawMaterialId(any());
    }

    @Test
    @DisplayName("delete should throw when assessment not found for raw material")
    void testDelete_AssessmentNotFound() {
        // Given
        when(rawMaterialRepository.existsById(RAW_MATERIAL_ID)).thenReturn(true);
        when(repository.existsByRawMaterialId(RAW_MATERIAL_ID)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> service.delete(RAW_MATERIAL_ID))
            .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).deleteByRawMaterialId(any());
    }
}
