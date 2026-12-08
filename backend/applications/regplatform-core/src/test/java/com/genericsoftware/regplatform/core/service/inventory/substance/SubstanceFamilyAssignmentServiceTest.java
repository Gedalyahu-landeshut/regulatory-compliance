package com.genericsoftware.regplatform.core.service.inventory.substance;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceFamilyAssignment;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFamily;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceFamilyAssignmentResponse;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceFamilyAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceFamilyRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for SubstanceFamilyAssignmentService.
 *
 * <p>
 * Tests the many-to-many family assignment API with diff logic for updates.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SubstanceFamilyAssignmentService Unit Tests")
class SubstanceFamilyAssignmentServiceTest {

    private SubstanceFamilyAssignmentRepository substanceFamilyAssignmentRepository;
    private SubstanceRepository substanceRepository;
    private SubstanceFamilyRepository substanceFamilyRepository;

    @InjectMocks
    private SubstanceFamilyAssignmentService service;

    private UUID substanceId;
    private UUID family1Id;
    private UUID family2Id;
    private UUID family3Id;
    private Substance substance;
    private SubstanceFamily family1;
    private SubstanceFamily family2;
    private SubstanceFamily family3;
    private SubstanceFamilyAssignment assignment1;
    private SubstanceFamilyAssignment assignment2;
    private SubstanceFamilyAssignment assignment3;

    @BeforeEach
    void setUp() {
        // Initialize mocks using Mockito 5.x best practices
        substanceFamilyAssignmentRepository = mock(SubstanceFamilyAssignmentRepository.class);
        substanceRepository = mock(SubstanceRepository.class);
        substanceFamilyRepository = mock(SubstanceFamilyRepository.class);

        // Reinitialize service with mocked dependencies
        service = new SubstanceFamilyAssignmentService(substanceFamilyAssignmentRepository, substanceRepository,
                substanceFamilyRepository);

        // Test data setup
        substanceId = UUID.randomUUID();
        family1Id = UUID.randomUUID();
        family2Id = UUID.randomUUID();
        family3Id = UUID.randomUUID();

        Inci euInci = Inci.builder().id(UUID.randomUUID()).name("EU Test Substance").build();
        Inci usInci = Inci.builder().id(UUID.randomUUID()).name("US Test Substance").build();
        substance = Substance.builder().id(substanceId).euName(euInci).usName(usInci).build();

        family1 = SubstanceFamily.builder().id(family1Id).name("Emollients").build();
        family2 = SubstanceFamily.builder().id(family2Id).name("Humectants").build();
        family3 = SubstanceFamily.builder().id(family3Id).name("Preservatives").build();

        assignment1 = SubstanceFamilyAssignment.builder().id(UUID.randomUUID()).substance(substance)
                .substanceFamily(family1).build();
        assignment2 = SubstanceFamilyAssignment.builder().id(UUID.randomUUID()).substance(substance)
                .substanceFamily(family2).build();
        assignment3 = SubstanceFamilyAssignment.builder().id(UUID.randomUUID()).substance(substance)
                .substanceFamily(family3).build();
    }

    @Test
    @DisplayName("Should update family assignments successfully with multiple families")
    void updateFamilyAssignments_success_when_multipleValidFamilies() {
        // Given
        List<UUID> familyIds = List.of(family1Id, family2Id);

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(substanceFamilyRepository.findAllById(familyIds)).thenReturn(List.of(family1, family2));
        when(substanceFamilyAssignmentRepository.findBySubstanceId(substanceId)).thenReturn(List.of())
                .thenReturn(List.of(assignment1, assignment2));
        when(substanceFamilyAssignmentRepository.save(any(SubstanceFamilyAssignment.class))).thenReturn(assignment1)
                .thenReturn(assignment2);

        // When
        List<SubstanceFamilyAssignmentResponse> responses = service.updateFamilyAssignments(substanceId, familyIds);

        // Then
        assertThat(responses).hasSize(2);
        assertThat(responses).extracting("substanceId").containsOnly(substanceId);
        assertThat(responses).extracting("familyId").containsExactlyInAnyOrder(family1Id, family2Id);
        verify(substanceRepository).findById(substanceId);
        verify(substanceFamilyRepository).findAllById(familyIds);
        verify(substanceFamilyAssignmentRepository, times(2)).save(any(SubstanceFamilyAssignment.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when substance not found during update")
    void updateFamilyAssignments_throwsResourceNotFoundException_when_substanceNotFound() {
        // Given
        List<UUID> familyIds = List.of(family1Id);
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.updateFamilyAssignments(substanceId, familyIds))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.substance.not.found.by.id");
        verify(substanceFamilyAssignmentRepository, never()).save(any(SubstanceFamilyAssignment.class));
        verify(substanceFamilyAssignmentRepository, never()).deleteBySubstanceIdAndSubstanceFamilyId(any(), any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when family not found during update")
    void updateFamilyAssignments_throwsResourceNotFoundException_when_familyNotFound() {
        // Given
        List<UUID> familyIds = List.of(family1Id, family2Id);
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(substanceFamilyRepository.findAllById(familyIds)).thenReturn(List.of(family1));

        // When & Then
        assertThatThrownBy(() -> service.updateFamilyAssignments(substanceId, familyIds))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.substance.family.not.found.by.id");
        verify(substanceFamilyAssignmentRepository, never()).save(any(SubstanceFamilyAssignment.class));
    }

    @Test
    @DisplayName("Should add new family assignments when none exist")
    void updateFamilyAssignments_addsNewAssignments_when_noneExist() {
        // Given
        List<UUID> familyIds = List.of(family1Id, family2Id);

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(substanceFamilyRepository.findAllById(familyIds)).thenReturn(List.of(family1, family2));
        when(substanceFamilyAssignmentRepository.findBySubstanceId(substanceId)).thenReturn(List.of())
                .thenReturn(List.of(assignment1, assignment2));

        // When
        List<SubstanceFamilyAssignmentResponse> responses = service.updateFamilyAssignments(substanceId, familyIds);

        // Then
        assertThat(responses).hasSize(2);
        verify(substanceFamilyAssignmentRepository, times(2)).save(any(SubstanceFamilyAssignment.class));
        verify(substanceFamilyAssignmentRepository, never()).deleteBySubstanceIdAndSubstanceFamilyId(any(), any());
    }

    @Test
    @DisplayName("Should remove all family assignments when empty list provided")
    void updateFamilyAssignments_removesAllAssignments_when_emptyListProvided() {
        // Given
        List<UUID> familyIds = List.of();

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(substanceFamilyRepository.findAllById(familyIds)).thenReturn(List.of());
        when(substanceFamilyAssignmentRepository.findBySubstanceId(substanceId))
                .thenReturn(List.of(assignment1, assignment2)).thenReturn(List.of());

        // When
        List<SubstanceFamilyAssignmentResponse> responses = service.updateFamilyAssignments(substanceId, familyIds);

        // Then
        assertThat(responses).isEmpty();
        verify(substanceFamilyAssignmentRepository).deleteBySubstanceIdAndSubstanceFamilyId(substanceId, family1Id);
        verify(substanceFamilyAssignmentRepository).deleteBySubstanceIdAndSubstanceFamilyId(substanceId, family2Id);
        verify(substanceFamilyAssignmentRepository, never()).save(any(SubstanceFamilyAssignment.class));
    }

    @Test
    @DisplayName("Should handle mixed add and remove operations using diff logic")
    void updateFamilyAssignments_handlesMixedOperations_when_diffApplied() {
        // Given - existing: [family1, family2], new: [family2, family3]
        // Should: delete family1, keep family2, add family3
        List<UUID> familyIds = List.of(family2Id, family3Id);

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(substanceFamilyRepository.findAllById(familyIds)).thenReturn(List.of(family2, family3));
        when(substanceFamilyAssignmentRepository.findBySubstanceId(substanceId))
                .thenReturn(List.of(assignment1, assignment2)).thenReturn(List.of(assignment2, assignment3));

        // When
        List<SubstanceFamilyAssignmentResponse> responses = service.updateFamilyAssignments(substanceId, familyIds);

        // Then
        assertThat(responses).hasSize(2);
        assertThat(responses).extracting("familyId").containsExactlyInAnyOrder(family2Id, family3Id);
        verify(substanceFamilyAssignmentRepository).deleteBySubstanceIdAndSubstanceFamilyId(substanceId, family1Id);
        verify(substanceFamilyAssignmentRepository).save(any(SubstanceFamilyAssignment.class));
    }

    @Test
    @DisplayName("Should retrieve all family assignments for substance")
    void getFamiliesBySubstance_returnsAssignments_when_substanceExists() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(substanceFamilyAssignmentRepository.findBySubstanceId(substanceId))
                .thenReturn(List.of(assignment1, assignment2));

        // When
        List<SubstanceFamilyAssignmentResponse> responses = service.getFamiliesBySubstance(substanceId);

        // Then
        assertThat(responses).hasSize(2);
        assertThat(responses).extracting("substanceId").containsOnly(substanceId);
        assertThat(responses).extracting("familyId").containsExactlyInAnyOrder(family1Id, family2Id);
        verify(substanceRepository).existsById(substanceId);
        verify(substanceFamilyAssignmentRepository).findBySubstanceId(substanceId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when substance not found during retrieval")
    void getFamiliesBySubstance_throwsResourceNotFoundException_when_substanceNotFound() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.getFamiliesBySubstance(substanceId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.substance.not.found.by.id");
        verify(substanceFamilyAssignmentRepository, never()).findBySubstanceId(any());
    }

    @Test
    @DisplayName("Should return empty list when no family assignments exist")
    void getFamiliesBySubstance_returnsEmptyList_when_noAssignments() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(substanceFamilyAssignmentRepository.findBySubstanceId(substanceId)).thenReturn(List.of());

        // When
        List<SubstanceFamilyAssignmentResponse> responses = service.getFamiliesBySubstance(substanceId);

        // Then
        assertThat(responses).isEmpty();
        verify(substanceRepository).existsById(substanceId);
        verify(substanceFamilyAssignmentRepository).findBySubstanceId(substanceId);
    }

    @Test
    @DisplayName("Should remove all family assignments successfully")
    void removeFamilies_success_when_substanceExists() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(true);

        // When
        service.removeFamilies(substanceId);

        // Then
        verify(substanceRepository).existsById(substanceId);
        verify(substanceFamilyAssignmentRepository).deleteBySubstanceId(substanceId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when substance not found during removal")
    void removeFamilies_throwsResourceNotFoundException_when_substanceNotFound() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.removeFamilies(substanceId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.substance.not.found.by.id");
        verify(substanceFamilyAssignmentRepository, never()).deleteBySubstanceId(any());
    }
}
