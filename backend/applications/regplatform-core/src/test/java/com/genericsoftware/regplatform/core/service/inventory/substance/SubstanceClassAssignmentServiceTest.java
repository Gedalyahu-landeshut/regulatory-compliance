package com.genericsoftware.regplatform.core.service.inventory.substance;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceClassAssignment;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceClass;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceClassAssignmentResponse;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceClassAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceClassRepository;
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
 * Unit tests for SubstanceClassAssignmentService.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SubstanceClassAssignmentService Unit Tests")
class SubstanceClassAssignmentServiceTest {

    @Mock
    private SubstanceClassAssignmentRepository classAssignmentRepository;

    @Mock
    private SubstanceRepository substanceRepository;

    @Mock
    private SubstanceClassRepository classRepository;

    @InjectMocks
    private SubstanceClassAssignmentService service;

    private UUID substanceId;
    private UUID classId;
    private Substance substance;
    private SubstanceClass substanceClass;
    private SubstanceClassAssignment assignment;

    @BeforeEach
    void setUp() {
        substanceId = UUID.randomUUID();
        classId = UUID.randomUUID();

        Inci euInci = Inci.builder().id(UUID.randomUUID()).name("EU Test Substance").build();
        Inci usInci = Inci.builder().id(UUID.randomUUID()).name("US Test Substance").build();
        substance = Substance.builder().id(substanceId).euName(euInci).usName(usInci).build();

        substanceClass = SubstanceClass.builder().id(classId).name("Test Class").build();

        assignment = SubstanceClassAssignment.builder().substance(substance).substanceClass(substanceClass).build();
    }

    @Test
    @DisplayName("Should assign class when substance and class exist (no existing assignment)")
    void testAssignClassSuccess() {
        // Given
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(classRepository.findById(classId)).thenReturn(Optional.of(substanceClass));
        when(classAssignmentRepository.findBySubstanceId(substanceId)).thenReturn(Optional.empty());
        when(classAssignmentRepository.save(any(SubstanceClassAssignment.class)))
                .thenReturn(assignment);

        // When
        SubstanceClassAssignmentResponse response = service.assignClass(substanceId, classId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.substanceId()).isEqualTo(substanceId);
        assertThat(response.substanceClassId()).isEqualTo(classId);
        verify(substanceRepository).findById(substanceId);
        verify(classRepository).findById(classId);
        verify(classAssignmentRepository).findBySubstanceId(substanceId);
        verify(classAssignmentRepository).save(any(SubstanceClassAssignment.class));
    }

    @Test
    @DisplayName("Should replace existing class assignment")
    void testAssignClassReplaceExisting() {
        // Given
        SubstanceClass oldClass = SubstanceClass.builder().id(UUID.randomUUID()).name("Old Class").build();
        SubstanceClassAssignment oldAssignment =
                SubstanceClassAssignment.builder().substance(substance).substanceClass(oldClass).build();

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(classRepository.findById(classId)).thenReturn(Optional.of(substanceClass));
        when(classAssignmentRepository.findBySubstanceId(substanceId)).thenReturn(Optional.of(oldAssignment));
        when(classAssignmentRepository.save(any(SubstanceClassAssignment.class))).thenReturn(assignment);

        // When
        SubstanceClassAssignmentResponse response = service.assignClass(substanceId, classId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.substanceId()).isEqualTo(substanceId);
        assertThat(response.substanceClassId()).isEqualTo(classId);
        verify(classAssignmentRepository).delete(oldAssignment);
        verify(classAssignmentRepository).save(any(SubstanceClassAssignment.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when substance not found during assignment")
    void testAssignClassSubstanceNotFound() {
        // Given
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.assignClass(substanceId, classId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(classAssignmentRepository, never()).save(any(SubstanceClassAssignment.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when class not found during assignment")
    void testAssignClassClassNotFound() {
        // Given
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(classRepository.findById(classId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.assignClass(substanceId, classId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(classAssignmentRepository, never()).save(any(SubstanceClassAssignment.class));
    }

    @Test
    @DisplayName("Should return class assignment for substance")
    void testGetClassBySubstanceSuccess() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(classAssignmentRepository.findBySubstanceId(substanceId)).thenReturn(Optional.of(assignment));

        // When
        SubstanceClassAssignmentResponse response = service.getClassBySubstance(substanceId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.substanceId()).isEqualTo(substanceId);
        assertThat(response.substanceClassId()).isEqualTo(classId);
        verify(substanceRepository).existsById(substanceId);
        verify(classAssignmentRepository).findBySubstanceId(substanceId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when substance not found during get")
    void testGetClassBySubstanceSubstanceNotFound() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.getClassBySubstance(substanceId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(classAssignmentRepository, never()).findBySubstanceId(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when no assignment exists for substance")
    void testGetClassBySubstanceNoAssignment() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(classAssignmentRepository.findBySubstanceId(substanceId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.getClassBySubstance(substanceId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Should update class assignment successfully")
    void testUpdateClassSuccess() {
        // Given
        UUID newClassId = UUID.randomUUID();
        SubstanceClass newClass = SubstanceClass.builder().id(newClassId).name("New Class").build();

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(classRepository.findById(newClassId)).thenReturn(Optional.of(newClass));
        when(classAssignmentRepository.findBySubstanceId(substanceId)).thenReturn(Optional.of(assignment));
        when(classAssignmentRepository.save(any(SubstanceClassAssignment.class))).thenReturn(assignment);

        // When
        SubstanceClassAssignmentResponse response = service.updateClass(substanceId, newClassId);

        // Then
        assertThat(response).isNotNull();
        verify(substanceRepository).findById(substanceId);
        verify(classRepository).findById(newClassId);
        verify(classAssignmentRepository).findBySubstanceId(substanceId);
        verify(classAssignmentRepository).save(any(SubstanceClassAssignment.class));
    }

    @Test
    @DisplayName("Should return existing assignment when updating to same class")
    void testUpdateClassSameClass() {
        // Given
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(classRepository.findById(classId)).thenReturn(Optional.of(substanceClass));
        when(classAssignmentRepository.findBySubstanceId(substanceId)).thenReturn(Optional.of(assignment));

        // When
        SubstanceClassAssignmentResponse response = service.updateClass(substanceId, classId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.substanceClassId()).isEqualTo(classId);
        verify(classAssignmentRepository, never()).save(any(SubstanceClassAssignment.class));
    }

    @Test
    @DisplayName("Should remove class assignment successfully")
    void testRemoveClassSuccess() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(classAssignmentRepository.findBySubstanceId(substanceId)).thenReturn(Optional.of(assignment));

        // When
        service.removeClass(substanceId);

        // Then
        verify(substanceRepository).existsById(substanceId);
        verify(classAssignmentRepository).findBySubstanceId(substanceId);
        verify(classAssignmentRepository).delete(assignment);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when substance not found during removal")
    void testRemoveClassSubstanceNotFound() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.removeClass(substanceId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(classAssignmentRepository, never()).delete(any(SubstanceClassAssignment.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when no assignment exists during removal")
    void testRemoveClassNoAssignment() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(classAssignmentRepository.findBySubstanceId(substanceId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.removeClass(substanceId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(classAssignmentRepository, never()).delete(any(SubstanceClassAssignment.class));
    }
}
