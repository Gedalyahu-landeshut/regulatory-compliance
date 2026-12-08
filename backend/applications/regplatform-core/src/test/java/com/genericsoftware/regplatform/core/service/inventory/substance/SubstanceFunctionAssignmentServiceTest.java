package com.genericsoftware.regplatform.core.service.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceFunctionAssignment;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFunction;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceFunctionResponse;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceFunctionAssignmentMapper;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceFunctionAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceFunctionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SubstanceFunctionAssignmentService (one-to-one).
 *
 * <p>
 * Tests CRUD operations on substance-function assignments (single-select) including assignment creation, retrieval, and
 * removal. Focuses on business logic and exception handling.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SubstanceFunctionAssignmentService Unit Tests")
class SubstanceFunctionAssignmentServiceTest {

    @Mock
    private SubstanceRepository substanceRepository;
    @Mock
    private SubstanceFunctionRepository functionRepository;
    @Mock
    private SubstanceFunctionAssignmentRepository assignmentRepository;
    @Mock
    private SubstanceFunctionAssignmentMapper mapper;

    @InjectMocks
    private SubstanceFunctionAssignmentService service;

    private UUID substanceId = UUID.randomUUID();
    private UUID functionId = UUID.randomUUID();

    private Substance createTestSubstance() {
        return Substance.builder().id(substanceId).build();
    }

    private SubstanceFunction createTestFunction() {
        return SubstanceFunction.builder().id(functionId).name("Test Function").build();
    }

    private SubstanceFunctionAssignment createTestAssignment() {
        return SubstanceFunctionAssignment.builder().substanceId(substanceId).substance(createTestSubstance())
                .substanceFunction(createTestFunction()).build();
    }

    private SubstanceFunctionResponse createTestResponse() {
        return SubstanceFunctionResponse.builder().substanceId(substanceId.toString()).functionId(functionId.toString())
                .build();
    }

    @Test
    @DisplayName("assignFunction saves new assignment when substance and function exist")
    void assignFunction_savesNewAssignment_when_substanceAndFunctionExist() {
        // Given
        Substance substance = createTestSubstance();
        SubstanceFunction function = createTestFunction();
        SubstanceFunctionAssignment assignment = createTestAssignment();
        SubstanceFunctionResponse response = createTestResponse();

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(functionRepository.findById(functionId)).thenReturn(Optional.of(function));
        when(assignmentRepository.findBySubstanceId(substanceId)).thenReturn(Optional.empty());
        when(assignmentRepository.save(any(SubstanceFunctionAssignment.class))).thenReturn(assignment);
        when(mapper.toResponse(assignment)).thenReturn(response);

        // When
        SubstanceFunctionResponse result = service.assignFunction(substanceId, functionId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getSubstanceId()).isEqualTo(substanceId.toString());
        assertThat(result.getFunctionId()).isEqualTo(functionId.toString());
        verify(substanceRepository).findById(substanceId);
        verify(functionRepository).findById(functionId);
        verify(assignmentRepository).save(any(SubstanceFunctionAssignment.class));
    }

    @Test
    @DisplayName("assignFunction updates existing assignment")
    void assignFunction_updatesExistingAssignment() {
        // Given
        Substance substance = createTestSubstance();
        SubstanceFunction function = createTestFunction();
        UUID oldFunctionId = UUID.randomUUID();
        SubstanceFunctionAssignment existingAssignment = SubstanceFunctionAssignment.builder().substanceId(substanceId)
                .substance(substance).substanceFunction(SubstanceFunction.builder().id(oldFunctionId).build()).build();
        SubstanceFunctionAssignment updatedAssignment = createTestAssignment();
        SubstanceFunctionResponse response = createTestResponse();

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(functionRepository.findById(functionId)).thenReturn(Optional.of(function));
        when(assignmentRepository.findBySubstanceId(substanceId)).thenReturn(Optional.of(existingAssignment));
        when(assignmentRepository.save(any(SubstanceFunctionAssignment.class))).thenReturn(updatedAssignment);
        when(mapper.toResponse(updatedAssignment)).thenReturn(response);

        // When
        SubstanceFunctionResponse result = service.assignFunction(substanceId, functionId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getFunctionId()).isEqualTo(functionId.toString());
        verify(substanceRepository).findById(substanceId);
        verify(functionRepository).findById(functionId);
        verify(assignmentRepository).save(any(SubstanceFunctionAssignment.class));
    }

    @Test
    @DisplayName("assignFunction throws ResourceNotFoundException when substance not found")
    void assignFunction_throwsResourceNotFoundException_when_substanceNotFound() {
        // Given
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.assignFunction(substanceId, functionId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.substance.not.found.by.id");

        verify(functionRepository, never()).findById(any());
        verify(assignmentRepository, never()).save(any());
    }

    @Test
    @DisplayName("assignFunction throws ResourceNotFoundException when function not found")
    void assignFunction_throwsResourceNotFoundException_when_functionNotFound() {
        // Given
        Substance substance = createTestSubstance();

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(functionRepository.findById(functionId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.assignFunction(substanceId, functionId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.function.not.found.by.id");

        verify(assignmentRepository, never()).save(any());
    }

    @Test
    @DisplayName("getFunction returns assignment when function assigned")
    void getFunction_returnsAssignment_when_functionAssigned() {
        // Given
        SubstanceFunctionAssignment assignment = createTestAssignment();
        SubstanceFunctionResponse response = createTestResponse();

        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(assignmentRepository.findBySubstanceId(substanceId)).thenReturn(Optional.of(assignment));
        when(mapper.toResponse(assignment)).thenReturn(response);

        // When
        SubstanceFunctionResponse result = service.getFunction(substanceId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getSubstanceId()).isEqualTo(substanceId.toString());
        assertThat(result.getFunctionId()).isEqualTo(functionId.toString());
        verify(substanceRepository).existsById(substanceId);
        verify(assignmentRepository).findBySubstanceId(substanceId);
    }

    @Test
    @DisplayName("getFunction throws ResourceNotFoundException when substance not found")
    void getFunction_throwsResourceNotFoundException_when_substanceNotFound() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> service.getFunction(substanceId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.substance.not.found.by.id");

        verify(assignmentRepository, never()).findBySubstanceId(any());
    }

    @Test
    @DisplayName("getFunction throws ResourceNotFoundException when no function assigned")
    void getFunction_throwsResourceNotFoundException_when_noFunctionAssigned() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(assignmentRepository.findBySubstanceId(substanceId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.getFunction(substanceId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.substance.function.not.assigned");
    }

    @Test
    @DisplayName("deleteFunction removes assignment when assignment exists")
    void deleteFunction_removesAssignment_when_assignmentExists() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(assignmentRepository.existsBySubstanceId(substanceId)).thenReturn(true);

        // When
        service.deleteFunction(substanceId);

        // Then
        verify(substanceRepository).existsById(substanceId);
        verify(assignmentRepository).existsBySubstanceId(substanceId);
        verify(assignmentRepository).deleteBySubstanceId(substanceId);
    }

    @Test
    @DisplayName("deleteFunction throws ResourceNotFoundException when substance not found")
    void deleteFunction_throwsResourceNotFoundException_when_substanceNotFound() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> service.deleteFunction(substanceId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.substance.not.found.by.id");

        verify(assignmentRepository, never()).deleteBySubstanceId(any());
    }

    @Test
    @DisplayName("deleteFunction throws ResourceNotFoundException when no function assigned")
    void deleteFunction_throwsResourceNotFoundException_when_noFunctionAssigned() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(assignmentRepository.existsBySubstanceId(substanceId)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> service.deleteFunction(substanceId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.substance.function.not.assigned");

        verify(assignmentRepository, never()).deleteBySubstanceId(any());
    }
}
