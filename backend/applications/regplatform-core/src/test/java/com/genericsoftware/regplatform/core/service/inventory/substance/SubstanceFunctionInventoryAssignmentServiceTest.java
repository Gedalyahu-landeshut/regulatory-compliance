package com.genericsoftware.regplatform.core.service.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceFunctionInventoryAssignment;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFunctionInventory;
import com.genericsoftware.regplatform.core.dto.inventory.substance.UpdateSubstanceFunctionInventoryAssignmentRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceFunctionInventoryAssignmentResponse;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceFunctionInventoryAssignmentMapper;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceFunctionInventoryAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceFunctionInventoryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SubstanceFunctionInventoryAssignmentService (many-to-many).
 *
 * <p>
 * Tests CRUD operations on substance-function-inventory assignments (multi-select) including updateAll operations with
 * diff calculation (add/remove/both/none scenarios), retrieval, and removal. Focuses on business logic and exception
 * handling.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SubstanceFunctionInventoryAssignmentService Unit Tests")
class SubstanceFunctionInventoryAssignmentServiceTest {

    @Mock
    private SubstanceRepository substanceRepository;
    @Mock
    private SubstanceFunctionInventoryRepository inventoryRepository;
    @Mock
    private SubstanceFunctionInventoryAssignmentRepository assignmentRepository;
    @Mock
    private SubstanceFunctionInventoryAssignmentMapper mapper;

    @InjectMocks
    private SubstanceFunctionInventoryAssignmentService service;

    private UUID substanceId = UUID.randomUUID();
    private UUID inventoryId1 = UUID.randomUUID();
    private UUID inventoryId2 = UUID.randomUUID();
    private UUID inventoryId3 = UUID.randomUUID();

    private Substance createTestSubstance() {
        return Substance.builder().id(substanceId).build();
    }

    private SubstanceFunctionInventory createTestInventory(UUID id, String name) {
        return SubstanceFunctionInventory.builder().id(id).name(name).build();
    }

    private SubstanceFunctionInventoryAssignment createTestAssignment(UUID invId) {
        return SubstanceFunctionInventoryAssignment.builder().substance(createTestSubstance())
                .substanceFunctionInventory(createTestInventory(invId, "Inventory " + invId)).build();
    }

    private SubstanceFunctionInventoryAssignmentResponse createTestResponse(UUID invId) {
        return SubstanceFunctionInventoryAssignmentResponse.builder().substanceId(substanceId.toString())
                .inventoryId(invId.toString()).build();
    }

    // ========== updateAll() Tests ==========

    @Test
    @DisplayName("updateAll adds new assignments when desired list contains new inventories")
    void updateAll_addsNewAssignments_when_desiredListContainsNewInventories() {
        // Given: Current [A], Desired [A, B, C] => Add [B, C]
        Substance substance = createTestSubstance();
        SubstanceFunctionInventory inv2 = createTestInventory(inventoryId2, "Inventory 2");
        SubstanceFunctionInventory inv3 = createTestInventory(inventoryId3, "Inventory 3");
        UpdateSubstanceFunctionInventoryAssignmentRequest request =
                new UpdateSubstanceFunctionInventoryAssignmentRequest(
                        List.of(inventoryId1, inventoryId2, inventoryId3));

        SubstanceFunctionInventoryAssignment currentAssignment = createTestAssignment(inventoryId1);
        SubstanceFunctionInventoryAssignment newAssignment2 = createTestAssignment(inventoryId2);
        SubstanceFunctionInventoryAssignment newAssignment3 = createTestAssignment(inventoryId3);

        SubstanceFunctionInventoryAssignmentResponse response1 = createTestResponse(inventoryId1);
        SubstanceFunctionInventoryAssignmentResponse response2 = createTestResponse(inventoryId2);
        SubstanceFunctionInventoryAssignmentResponse response3 = createTestResponse(inventoryId3);

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(assignmentRepository.findBySubstanceId(substanceId)).thenReturn(List.of(currentAssignment)) // First call:
                                                                                                         // current
                                                                                                         // state
                .thenReturn(List.of(currentAssignment, newAssignment2, newAssignment3)); // Second call: final state
        when(inventoryRepository.findById(inventoryId2)).thenReturn(Optional.of(inv2));
        when(inventoryRepository.findById(inventoryId3)).thenReturn(Optional.of(inv3));
        when(assignmentRepository.saveAll(any())).thenReturn(List.of(newAssignment2, newAssignment3));
        when(mapper.toResponseList(List.of(currentAssignment, newAssignment2, newAssignment3)))
                .thenReturn(List.of(response1, response2, response3));

        // When
        List<SubstanceFunctionInventoryAssignmentResponse> result = service.updateAll(substanceId, request);

        // Then
        assertThat(result).hasSize(3);
        assertThat(result).extracting(SubstanceFunctionInventoryAssignmentResponse::getInventoryId)
                .contains(inventoryId1.toString(), inventoryId2.toString(), inventoryId3.toString());
        verify(substanceRepository).findById(substanceId);
        verify(assignmentRepository, times(2)).findBySubstanceId(substanceId);
        verify(inventoryRepository, times(2)).findById(any()); // Only for new ones
        verify(assignmentRepository).saveAll(any());
        verify(assignmentRepository, never()).deleteBySubstanceIdAndSubstanceFunctionInventoryId(any(), any());
    }

    @Test
    @DisplayName("updateAll removes assignments when desired list excludes current inventories")
    void updateAll_removesAssignments_when_desiredListExcludesCurrent() {
        // Given: Current [A, B, C], Desired [A] => Remove [B, C]
        Substance substance = createTestSubstance();
        UpdateSubstanceFunctionInventoryAssignmentRequest request =
                new UpdateSubstanceFunctionInventoryAssignmentRequest(List.of(inventoryId1));

        SubstanceFunctionInventoryAssignment assignment1 = createTestAssignment(inventoryId1);
        SubstanceFunctionInventoryAssignment assignment2 = createTestAssignment(inventoryId2);
        SubstanceFunctionInventoryAssignment assignment3 = createTestAssignment(inventoryId3);

        SubstanceFunctionInventoryAssignmentResponse response1 = createTestResponse(inventoryId1);

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(assignmentRepository.findBySubstanceId(substanceId))
                .thenReturn(List.of(assignment1, assignment2, assignment3)) // First call: current state
                .thenReturn(List.of(assignment1)); // Second call: final state
        when(mapper.toResponseList(List.of(assignment1))).thenReturn(List.of(response1));

        // When
        List<SubstanceFunctionInventoryAssignmentResponse> result = service.updateAll(substanceId, request);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getInventoryId()).isEqualTo(inventoryId1.toString());
        verify(substanceRepository).findById(substanceId);
        verify(assignmentRepository, times(2)).findBySubstanceId(substanceId);
        verify(assignmentRepository).deleteBySubstanceIdAndSubstanceFunctionInventoryId(substanceId, inventoryId2);
        verify(assignmentRepository).deleteBySubstanceIdAndSubstanceFunctionInventoryId(substanceId, inventoryId3);
        verify(assignmentRepository, never()).saveAll(any());
    }

    @Test
    @DisplayName("updateAll adds and removes assignments when partial overlap exists")
    void updateAll_addsAndRemoves_when_partialOverlap() {
        // Given: Current [A, B], Desired [B, C] => Add [C], Remove [A]
        Substance substance = createTestSubstance();
        SubstanceFunctionInventory inv3 = createTestInventory(inventoryId3, "Inventory 3");
        UpdateSubstanceFunctionInventoryAssignmentRequest request =
                new UpdateSubstanceFunctionInventoryAssignmentRequest(List.of(inventoryId2, inventoryId3));

        SubstanceFunctionInventoryAssignment assignment1 = createTestAssignment(inventoryId1);
        SubstanceFunctionInventoryAssignment assignment2 = createTestAssignment(inventoryId2);
        SubstanceFunctionInventoryAssignment assignment3 = createTestAssignment(inventoryId3);

        SubstanceFunctionInventoryAssignmentResponse response2 = createTestResponse(inventoryId2);
        SubstanceFunctionInventoryAssignmentResponse response3 = createTestResponse(inventoryId3);

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(assignmentRepository.findBySubstanceId(substanceId)).thenReturn(List.of(assignment1, assignment2)) // First
                                                                                                                // call:
                                                                                                                // current
                                                                                                                // state
                .thenReturn(List.of(assignment2, assignment3)); // Second call: final state
        when(inventoryRepository.findById(inventoryId3)).thenReturn(Optional.of(inv3));
        when(assignmentRepository.saveAll(any())).thenReturn(List.of(assignment3));
        when(mapper.toResponseList(List.of(assignment2, assignment3))).thenReturn(List.of(response2, response3));

        // When
        List<SubstanceFunctionInventoryAssignmentResponse> result = service.updateAll(substanceId, request);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).extracting(SubstanceFunctionInventoryAssignmentResponse::getInventoryId)
                .contains(inventoryId2.toString(), inventoryId3.toString());
        verify(substanceRepository).findById(substanceId);
        verify(assignmentRepository, times(2)).findBySubstanceId(substanceId);
        verify(inventoryRepository).findById(inventoryId3);
        verify(assignmentRepository).deleteBySubstanceIdAndSubstanceFunctionInventoryId(substanceId, inventoryId1);
        verify(assignmentRepository).saveAll(any());
    }

    @Test
    @DisplayName("updateAll performs no changes when desired list matches current state")
    void updateAll_noChanges_when_sameListProvided() {
        // Given: Current [A, B], Desired [A, B] => No changes
        Substance substance = createTestSubstance();
        UpdateSubstanceFunctionInventoryAssignmentRequest request =
                new UpdateSubstanceFunctionInventoryAssignmentRequest(List.of(inventoryId1, inventoryId2));

        SubstanceFunctionInventoryAssignment assignment1 = createTestAssignment(inventoryId1);
        SubstanceFunctionInventoryAssignment assignment2 = createTestAssignment(inventoryId2);

        SubstanceFunctionInventoryAssignmentResponse response1 = createTestResponse(inventoryId1);
        SubstanceFunctionInventoryAssignmentResponse response2 = createTestResponse(inventoryId2);

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(assignmentRepository.findBySubstanceId(substanceId)).thenReturn(List.of(assignment1, assignment2));
        when(assignmentRepository.findBySubstanceId(substanceId)).thenReturn(List.of(assignment1, assignment2));
        when(mapper.toResponseList(List.of(assignment1, assignment2))).thenReturn(List.of(response1, response2));

        // When
        List<SubstanceFunctionInventoryAssignmentResponse> result = service.updateAll(substanceId, request);

        // Then
        assertThat(result).hasSize(2);
        verify(substanceRepository).findById(substanceId);
        verify(assignmentRepository, times(2)).findBySubstanceId(substanceId);
        verify(assignmentRepository, never()).saveAll(any());
        verify(assignmentRepository, never()).deleteBySubstanceIdAndSubstanceFunctionInventoryId(any(), any());
    }

    @Test
    @DisplayName("updateAll removes all assignments when empty list provided")
    void updateAll_removesAll_when_emptyListProvided() {
        // Given: Current [A, B, C], Desired [] => Remove all
        Substance substance = createTestSubstance();
        UpdateSubstanceFunctionInventoryAssignmentRequest request =
                new UpdateSubstanceFunctionInventoryAssignmentRequest(List.of());

        SubstanceFunctionInventoryAssignment assignment1 = createTestAssignment(inventoryId1);
        SubstanceFunctionInventoryAssignment assignment2 = createTestAssignment(inventoryId2);
        SubstanceFunctionInventoryAssignment assignment3 = createTestAssignment(inventoryId3);

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(assignmentRepository.findBySubstanceId(substanceId))
                .thenReturn(List.of(assignment1, assignment2, assignment3)) // First call: current state
                .thenReturn(List.of()); // Second call: final state (empty)
        when(mapper.toResponseList(List.of())).thenReturn(List.of());

        // When
        List<SubstanceFunctionInventoryAssignmentResponse> result = service.updateAll(substanceId, request);

        // Then
        assertThat(result).isEmpty();
        verify(substanceRepository).findById(substanceId);
        verify(assignmentRepository, times(2)).findBySubstanceId(substanceId);
        verify(assignmentRepository).deleteBySubstanceIdAndSubstanceFunctionInventoryId(substanceId, inventoryId1);
        verify(assignmentRepository).deleteBySubstanceIdAndSubstanceFunctionInventoryId(substanceId, inventoryId2);
        verify(assignmentRepository).deleteBySubstanceIdAndSubstanceFunctionInventoryId(substanceId, inventoryId3);
        verify(assignmentRepository, never()).saveAll(any());
    }

    @Test
    @DisplayName("updateAll throws ResourceNotFoundException when substance not found")
    void updateAll_throwsResourceNotFoundException_when_substanceNotFound() {
        // Given
        UpdateSubstanceFunctionInventoryAssignmentRequest request =
                new UpdateSubstanceFunctionInventoryAssignmentRequest(List.of(inventoryId1));

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.updateAll(substanceId, request)).isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.substance.not.found.by.id");

        verify(assignmentRepository, never()).findBySubstanceId(any());
        verify(inventoryRepository, never()).findById(any());
        verify(assignmentRepository, never()).saveAll(any());
        verify(assignmentRepository, never()).deleteBySubstanceIdAndSubstanceFunctionInventoryId(any(), any());
    }

    @Test
    @DisplayName("updateAll throws ResourceNotFoundException when new inventory not found")
    void updateAll_throwsResourceNotFoundException_when_newInventoryNotFound() {
        // Given: Current [A], Desired [A, B] but B doesn't exist
        Substance substance = createTestSubstance();
        UpdateSubstanceFunctionInventoryAssignmentRequest request =
                new UpdateSubstanceFunctionInventoryAssignmentRequest(List.of(inventoryId1, inventoryId2));

        SubstanceFunctionInventoryAssignment assignment1 = createTestAssignment(inventoryId1);

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(assignmentRepository.findBySubstanceId(substanceId)).thenReturn(List.of(assignment1));
        when(inventoryRepository.findById(inventoryId2)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.updateAll(substanceId, request)).isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.function.inventory.not.found.by.id");

        verify(assignmentRepository, never()).saveAll(any());
        verify(assignmentRepository, never()).deleteBySubstanceIdAndSubstanceFunctionInventoryId(any(), any());
    }

    // ========== getAll() Tests ==========

    @Test
    @DisplayName("getAll returns assignments when substance has assigned inventories")
    void getAll_returnsAssignments_when_substanceHasAssignedInventories() {
        // Given
        SubstanceFunctionInventoryAssignment assignment1 = createTestAssignment(inventoryId1);
        SubstanceFunctionInventoryAssignment assignment2 = createTestAssignment(inventoryId2);
        SubstanceFunctionInventoryAssignmentResponse response1 = createTestResponse(inventoryId1);
        SubstanceFunctionInventoryAssignmentResponse response2 = createTestResponse(inventoryId2);

        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(assignmentRepository.findBySubstanceId(substanceId)).thenReturn(List.of(assignment1, assignment2));
        when(mapper.toResponseList(List.of(assignment1, assignment2))).thenReturn(List.of(response1, response2));

        // When
        List<SubstanceFunctionInventoryAssignmentResponse> result = service.getAll(substanceId);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getInventoryId()).isEqualTo(inventoryId1.toString());
        assertThat(result.get(1).getInventoryId()).isEqualTo(inventoryId2.toString());
        verify(substanceRepository).existsById(substanceId);
        verify(assignmentRepository).findBySubstanceId(substanceId);
    }

    @Test
    @DisplayName("getAll throws ResourceNotFoundException when substance not found")
    void getAll_throwsResourceNotFoundException_when_substanceNotFound() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> service.getAll(substanceId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.substance.not.found.by.id");

        verify(assignmentRepository, never()).findBySubstanceId(any());
    }

    @Test
    @DisplayName("getAll returns empty list when no inventories assigned")
    void getAll_returnsEmptyList_when_noInventoriesAssigned() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(assignmentRepository.findBySubstanceId(substanceId)).thenReturn(List.of());

        // When
        List<SubstanceFunctionInventoryAssignmentResponse> result = service.getAll(substanceId);

        // Then
        assertThat(result).isEmpty();
        verify(substanceRepository).existsById(substanceId);
        verify(assignmentRepository).findBySubstanceId(substanceId);
    }

    // ========== delete() Tests ==========

    @Test
    @DisplayName("delete removes assignment when it exists")
    void delete_removesAssignment_when_itExists() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(assignmentRepository.existsBySubstanceIdAndSubstanceFunctionInventoryId(substanceId, inventoryId1))
                .thenReturn(true);

        // When
        service.delete(substanceId, inventoryId1);

        // Then
        verify(substanceRepository).existsById(substanceId);
        verify(assignmentRepository).existsBySubstanceIdAndSubstanceFunctionInventoryId(substanceId, inventoryId1);
        verify(assignmentRepository).deleteBySubstanceIdAndSubstanceFunctionInventoryId(substanceId, inventoryId1);
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when substance not found")
    void delete_throwsResourceNotFoundException_when_substanceNotFound() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> service.delete(substanceId, inventoryId1))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.substance.not.found.by.id");

        verify(assignmentRepository, never()).deleteBySubstanceIdAndSubstanceFunctionInventoryId(any(), any());
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when assignment not found")
    void delete_throwsResourceNotFoundException_when_assignmentNotFound() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(assignmentRepository.existsBySubstanceIdAndSubstanceFunctionInventoryId(substanceId, inventoryId1))
                .thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> service.delete(substanceId, inventoryId1))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.substance.function.inventory.assignment.not.found");

        verify(assignmentRepository, never()).deleteBySubstanceIdAndSubstanceFunctionInventoryId(any(), any());
    }
}
