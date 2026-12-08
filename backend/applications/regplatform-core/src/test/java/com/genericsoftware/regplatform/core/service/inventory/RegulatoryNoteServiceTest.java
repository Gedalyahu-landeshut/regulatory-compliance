package com.genericsoftware.regplatform.core.service.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.RegulatoryNote;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.dto.inventory.CreateRegulatoryNoteRequest;
import com.genericsoftware.regplatform.core.dto.inventory.RegulatoryNoteResponse;
import com.genericsoftware.regplatform.core.dto.inventory.UpdateRegulatoryNoteRequest;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.inventory.RegulatoryNoteRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for RegulatoryNoteService.
 *
 * <p>
 * Tests CRUD operations on regulatory notes including creation, retrieval, updates, and deletion. Focuses on business
 * logic and exception handling.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RegulatoryNoteService Unit Tests")
class RegulatoryNoteServiceTest {

    @Mock
    private SubstanceRepository substanceRepository;
    @Mock
    private RegulatoryNoteRepository noteRepository;

    @InjectMocks
    private RegulatoryNoteService service;

    private UUID substanceId = UUID.randomUUID();
    private UUID noteId = UUID.randomUUID();

    private Substance createTestSubstance() {
        return Substance.builder().id(substanceId).build();
    }

    private RegulatoryNote createTestNote(String content) {
        return RegulatoryNote.builder().id(noteId).substance(createTestSubstance()).content(content).build();
    }

    private RegulatoryNoteResponse createTestResponse(String content) {
        return RegulatoryNoteResponse.builder().id(noteId.toString()).substanceId(substanceId.toString())
                .content(content).createdDate(ZonedDateTime.now().toLocalDateTime()).createdBy("testuser").build();
    }

    @Test
    @DisplayName("create saves note when substance exists")
    void create_savesNote_when_substanceExists() {
        // Given
        String content = "Regulatory note content";
        CreateRegulatoryNoteRequest request = new CreateRegulatoryNoteRequest(content);
        Substance substance = createTestSubstance();
        RegulatoryNote note = createTestNote(content);

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(noteRepository.save(any(RegulatoryNote.class))).thenReturn(note);

        // When
        RegulatoryNoteResponse result = service.create(substanceId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).isEqualTo(content);
        assertThat(result.getSubstanceId()).isEqualTo(substanceId.toString());
        verify(substanceRepository).findById(substanceId);
        verify(noteRepository).save(any(RegulatoryNote.class));
    }

    @Test
    @DisplayName("create throws ResourceNotFoundException when substance not found")
    void create_throwsResourceNotFoundException_when_substanceNotFound() {
        // Given
        String content = "Regulatory note content";
        CreateRegulatoryNoteRequest request = new CreateRegulatoryNoteRequest(content);
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.create(substanceId, request)).isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.substance.not.found.by.id");

        verify(noteRepository, never()).save(any());
    }

    @Test
    @DisplayName("getAll returns page of notes when substance exists")
    void getAll_returnsPageOfNotes_when_substanceExists() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        RegulatoryNote note1 = createTestNote("Note 1");
        RegulatoryNote note2 = createTestNote("Note 2");
        List<RegulatoryNote> notes = List.of(note1, note2);
        Page<RegulatoryNote> page = new PageImpl<>(notes, pageable, 2);

        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(noteRepository.findBySubstanceIdOrderByCreatedDateDesc(substanceId, pageable)).thenReturn(page);

        // When
        Page<RegulatoryNoteResponse> result = service.getAll(substanceId, pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
        verify(substanceRepository).existsById(substanceId);
        verify(noteRepository).findBySubstanceIdOrderByCreatedDateDesc(substanceId, pageable);
    }

    @Test
    @DisplayName("getAll throws ResourceNotFoundException when substance not found")
    void getAll_throwsResourceNotFoundException_when_substanceNotFound() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        when(substanceRepository.existsById(substanceId)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> service.getAll(substanceId, pageable)).isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.substance.not.found.by.id");

        verify(noteRepository, never()).findBySubstanceIdOrderByCreatedDateDesc(any(), any());
    }

    @Test
    @DisplayName("getById returns note when note exists")
    void getById_returnsNote_when_noteExists() {
        // Given
        String content = "Test note";
        RegulatoryNote note = createTestNote(content);

        when(noteRepository.findById(noteId)).thenReturn(Optional.of(note));

        // When
        RegulatoryNoteResponse result = service.getById(noteId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(noteId.toString());
        assertThat(result.getContent()).isEqualTo(content);
        verify(noteRepository).findById(noteId);
    }

  @Test
  @DisplayName("getById throws ResourceNotFoundException when note not found")
  void getById_throwsResourceNotFoundException_when_noteNotFound() {
    // Given
    when(noteRepository.findById(noteId)).thenReturn(Optional.empty());

    // When/Then
    assertThatThrownBy(() -> service.getById(noteId))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessageContaining("exception.regulatory.note.not.found.by.id");
  }

    @Test
    @DisplayName("update updates content when note exists")
    void update_updatesContent_when_noteExists() {
        // Given
        String oldContent = "Old content";
        String newContent = "New content";
        UpdateRegulatoryNoteRequest request = new UpdateRegulatoryNoteRequest(newContent);
        RegulatoryNote note = createTestNote(oldContent);
        RegulatoryNote updatedNote = createTestNote(newContent);

        when(noteRepository.findById(noteId)).thenReturn(Optional.of(note));
        when(noteRepository.save(any(RegulatoryNote.class))).thenReturn(updatedNote);

        // When
        RegulatoryNoteResponse result = service.update(noteId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).isEqualTo(newContent);
        verify(noteRepository).findById(noteId);
        verify(noteRepository).save(any(RegulatoryNote.class));
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when note not found")
    void update_throwsResourceNotFoundException_when_noteNotFound() {
        // Given
        UpdateRegulatoryNoteRequest request = new UpdateRegulatoryNoteRequest("New content");
        when(noteRepository.findById(noteId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.update(noteId, request)).isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.regulatory.note.not.found.by.id");

        verify(noteRepository, never()).save(any());
    }

  @Test
  @DisplayName("delete deletes note when note exists")
  void delete_deletesNote_when_noteExists() {
    // Given
    when(noteRepository.existsById(noteId)).thenReturn(true);

    // When
    service.delete(noteId);

    // Then
    verify(noteRepository).existsById(noteId);
    verify(noteRepository).deleteById(noteId);
  }

  @Test
  @DisplayName("delete throws ResourceNotFoundException when note not found")
  void delete_throwsResourceNotFoundException_when_noteNotFound() {
    // Given
    when(noteRepository.existsById(noteId)).thenReturn(false);

    // When/Then
    assertThatThrownBy(() -> service.delete(noteId))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessageContaining("exception.regulatory.note.not.found.by.id");

    verify(noteRepository, never()).deleteById(any());
  }
}
