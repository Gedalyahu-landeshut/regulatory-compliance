package com.genericsoftware.regplatform.core.service.inventory.substance;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceAllergenGroupAssignment;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceAllergenGroup;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceAllergenGroupAssignmentResponse;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAllergenGroupAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceAllergenGroupRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for SubstanceAllergenGroupAssignmentService.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SubstanceAllergenGroupAssignmentService Unit Tests")
class SubstanceAllergenGroupAssignmentServiceTest {

    @Mock
    private SubstanceAllergenGroupAssignmentRepository substanceAllergenGroupAssignmentRepository;

    @Mock
    private SubstanceRepository substanceRepository;

    @Mock
    private SubstanceAllergenGroupRepository allergenGroupRepository;

    @InjectMocks
    private SubstanceAllergenGroupAssignmentService service;

    private UUID substanceId;
    private UUID groupId;
    private Substance substance;
    private SubstanceAllergenGroup allergenGroup;
    private SubstanceAllergenGroupAssignment assignment;

    @BeforeEach
    void setUp() {
        substanceId = UUID.randomUUID();
        groupId = UUID.randomUUID();

        Inci euInci = Inci.builder().id(UUID.randomUUID()).name("EU Test Substance").build();
        Inci usInci = Inci.builder().id(UUID.randomUUID()).name("US Test Substance").build();
        substance = Substance.builder().id(substanceId).euName(euInci).usName(usInci).build();

        allergenGroup = SubstanceAllergenGroup.builder().id(groupId).name("Citral").build();

        assignment =
                SubstanceAllergenGroupAssignment.builder().substance(substance).allergenGroup(allergenGroup).build();
    }

    @Test
    @DisplayName("Should assign allergen group when substance and group exist (no existing assignment)")
    void testAssignAllergenGroupSuccess() {
        // Given
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(allergenGroupRepository.findById(groupId)).thenReturn(Optional.of(allergenGroup));
        when(substanceAllergenGroupAssignmentRepository.findBySubstanceId(substanceId)).thenReturn(Optional.empty());
        when(substanceAllergenGroupAssignmentRepository.save(any(SubstanceAllergenGroupAssignment.class)))
                .thenReturn(assignment);

        // When
        SubstanceAllergenGroupAssignmentResponse response = service.assignAllergenGroup(substanceId, groupId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.substanceId()).isEqualTo(substanceId);
        assertThat(response.groupId()).isEqualTo(groupId);
        verify(substanceRepository).findById(substanceId);
        verify(allergenGroupRepository).findById(groupId);
        verify(substanceAllergenGroupAssignmentRepository).findBySubstanceId(substanceId);
        verify(substanceAllergenGroupAssignmentRepository).save(any(SubstanceAllergenGroupAssignment.class));
    }

    @Test
    @DisplayName("Should replace existing allergen group assignment")
    void testAssignAllergenGroupReplaceExisting() {
        // Given
        SubstanceAllergenGroup oldGroup =
                SubstanceAllergenGroup.builder().id(UUID.randomUUID()).name("Old Group").build();
        SubstanceAllergenGroupAssignment oldAssignment =
                SubstanceAllergenGroupAssignment.builder().substance(substance).allergenGroup(oldGroup).build();

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(allergenGroupRepository.findById(groupId)).thenReturn(Optional.of(allergenGroup));
        when(substanceAllergenGroupAssignmentRepository.findBySubstanceId(substanceId))
                .thenReturn(Optional.of(oldAssignment));
        when(substanceAllergenGroupAssignmentRepository.save(any(SubstanceAllergenGroupAssignment.class)))
                .thenReturn(assignment);

        // When
        SubstanceAllergenGroupAssignmentResponse response = service.assignAllergenGroup(substanceId, groupId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.substanceId()).isEqualTo(substanceId);
        assertThat(response.groupId()).isEqualTo(groupId);
        verify(substanceAllergenGroupAssignmentRepository).delete(oldAssignment);
        verify(substanceAllergenGroupAssignmentRepository).save(any(SubstanceAllergenGroupAssignment.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when substance not found during assignment")
    void testAssignAllergenGroupSubstanceNotFound() {
        // Given
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.assignAllergenGroup(substanceId, groupId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(substanceAllergenGroupAssignmentRepository, never()).save(any(SubstanceAllergenGroupAssignment.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when allergen group not found during assignment")
    void testAssignAllergenGroupAllergenGroupNotFound() {
        // Given
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(allergenGroupRepository.findById(groupId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.assignAllergenGroup(substanceId, groupId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(substanceAllergenGroupAssignmentRepository, never()).save(any(SubstanceAllergenGroupAssignment.class));
    }

    @Test
    @DisplayName("Should return allergen group assignment for substance")
    void testGetAllergenGroupBySubstanceSuccess() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(substanceAllergenGroupAssignmentRepository.findBySubstanceId(substanceId))
                .thenReturn(Optional.of(assignment));

        // When
        SubstanceAllergenGroupAssignmentResponse response = service.getAllergenGroupBySubstance(substanceId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.substanceId()).isEqualTo(substanceId);
        assertThat(response.groupId()).isEqualTo(groupId);
        verify(substanceRepository).existsById(substanceId);
        verify(substanceAllergenGroupAssignmentRepository).findBySubstanceId(substanceId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when substance not found during get")
    void testGetAllergenGroupBySubstanceSubstanceNotFound() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.getAllergenGroupBySubstance(substanceId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(substanceAllergenGroupAssignmentRepository, never()).findBySubstanceId(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when no assignment exists for substance")
    void testGetAllergenGroupBySubstanceNoAssignment() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(substanceAllergenGroupAssignmentRepository.findBySubstanceId(substanceId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.getAllergenGroupBySubstance(substanceId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Should remove allergen group assignment successfully")
    void testRemoveAllergenGroupSuccess() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(substanceAllergenGroupAssignmentRepository.findBySubstanceId(substanceId))
                .thenReturn(Optional.of(assignment));

        // When
        service.removeAllergenGroup(substanceId);

        // Then
        verify(substanceRepository).existsById(substanceId);
        verify(substanceAllergenGroupAssignmentRepository).findBySubstanceId(substanceId);
        verify(substanceAllergenGroupAssignmentRepository).delete(assignment);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when substance not found during removal")
    void testRemoveAllergenGroupSubstanceNotFound() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.removeAllergenGroup(substanceId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(substanceAllergenGroupAssignmentRepository, never()).delete(any(SubstanceAllergenGroupAssignment.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when no assignment exists during removal")
    void testRemoveAllergenGroupNoAssignment() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(substanceAllergenGroupAssignmentRepository.findBySubstanceId(substanceId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.removeAllergenGroup(substanceId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(substanceAllergenGroupAssignmentRepository, never()).delete(any(SubstanceAllergenGroupAssignment.class));
    }
}
