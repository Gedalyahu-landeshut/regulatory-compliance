package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchAnalysisType;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.BatchAnalysisTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateBatchAnalysisTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateBatchAnalysisTypeRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchAnalysisRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.BatchAnalysisTypeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link BatchAnalysisTypeService} (MP-689).
 *
 * @since 4.5
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BatchAnalysisTypeService Unit Tests")
class BatchAnalysisTypeServiceTest {

    private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    @Mock
    private BatchAnalysisTypeRepository repository;

    @Mock
    private RawmaterialBatchAnalysisRepository analysisRepository;

    @InjectMocks
    private BatchAnalysisTypeService service;

    private UUID id;
    private BatchAnalysisType entity;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        entity = BatchAnalysisType.builder().id(id).code("RETEST").label("Retest").active(true).build();
    }

    @Test
    @DisplayName("create returns the new type when the code is free")
    void create_returnsResponse_when_codeIsUnique() {
        // Given
        when(repository.existsByCode("STABILITY")).thenReturn(false);
        when(repository.saveAndFlush(any(BatchAnalysisType.class))).thenAnswer(call -> call.getArgument(0));

        // When
        BatchAnalysisTypeResponse response =
                service.create(new CreateBatchAnalysisTypeRequest("STABILITY", "Stability study"));

        // Then - active defaults to true, per the reference-data convention
        assertThat(response.code()).isEqualTo("STABILITY");
        assertThat(response.active()).isTrue();
    }

    @Test
    @DisplayName("create throws DuplicateResource when the code already exists")
    void create_throwsDuplicateResource_when_codeAlreadyExists() {
        // Given
        when(repository.existsByCode("RETEST")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.create(new CreateBatchAnalysisTypeRequest("RETEST", "Retest")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).saveAndFlush(any(BatchAnalysisType.class));
    }

    @Test
    @DisplayName("create translates the unique-code constraint into the same 409 when the check-then-act races")
    void create_throwsDuplicateResource_when_uniqueConstraintRejectsTheWrite() {
        // Given - nothing serialises existsByCode + save, so two concurrent creates both pass the check and the
        // database constraint is what actually stops the second one
        when(repository.existsByCode("STABILITY")).thenReturn(false);
        when(repository.saveAndFlush(any(BatchAnalysisType.class)))
                .thenThrow(new DataIntegrityViolationException("uq_batch_analysis_type_code"));

        // When & Then - the caller sees the precise conflict, not an opaque 500
        assertThatThrownBy(() -> service.create(new CreateBatchAnalysisTypeRequest("STABILITY", "Stability study")))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    @DisplayName("getById throws ResourceNotFound when the type does not exist")
    void getById_throwsResourceNotFound_when_typeDoesNotExist() {
        // Given
        when(repository.findById(MISSING_ID)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.getById(MISSING_ID)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("update throws DuplicateResource when the new code belongs to another type")
    void update_throwsDuplicateResource_when_newCodeBelongsToAnotherType() {
        // Given
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.existsByCodeAndIdNot("INCOMING_CONTROL", id)).thenReturn(true);

        UpdateBatchAnalysisTypeRequest request =
                new UpdateBatchAnalysisTypeRequest(Optional.of("INCOMING_CONTROL"), Optional.empty(),
                        Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(id, request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).saveAndFlush(any(BatchAnalysisType.class));
    }

    @Test
    @DisplayName("update deactivates the type when only active is supplied")
    void update_deactivatesType_when_onlyActiveIsSupplied() {
        // Given
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.saveAndFlush(any(BatchAnalysisType.class))).thenAnswer(call -> call.getArgument(0));

        UpdateBatchAnalysisTypeRequest request =
                new UpdateBatchAnalysisTypeRequest(Optional.empty(), Optional.empty(), Optional.of(false));

        // When
        BatchAnalysisTypeResponse response = service.update(id, request);

        // Then
        assertThat(response.active()).isFalse();
        assertThat(response.code()).isEqualTo("RETEST");
    }

    @Test
    @DisplayName("delete throws ResourceInUse when a recorded analysis references the type")
    void delete_throwsResourceInUse_when_anAnalysisReferencesTheType() {
        // Given - fk_rm_batch_analysis_type is ON DELETE RESTRICT, so this pre-check is what turns the integrity
        // violation into a 409 naming the type
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(analysisRepository.existsByAnalysisTypeId(id)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(ResourceInUseException.class);
        verify(repository, never()).deleteById(any(UUID.class));
    }

    @Test
    @DisplayName("delete removes the type when nothing references it")
    void delete_removesType_when_notReferenced() {
        // Given
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(analysisRepository.existsByAnalysisTypeId(id)).thenReturn(false);

        // When
        service.delete(id);

        // Then
        verify(repository).deleteById(id);
    }
}
