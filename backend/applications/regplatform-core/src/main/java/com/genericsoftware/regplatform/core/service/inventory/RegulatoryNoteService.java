package com.genericsoftware.regplatform.core.service.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.RegulatoryNote;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.dto.inventory.CreateRegulatoryNoteRequest;
import com.genericsoftware.regplatform.core.dto.inventory.RegulatoryNoteResponse;
import com.genericsoftware.regplatform.core.dto.inventory.UpdateRegulatoryNoteRequest;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.inventory.RegulatoryNoteMapper;
import com.genericsoftware.regplatform.core.repository.inventory.RegulatoryNoteRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing regulatory notes on substances.
 *
 * <p>
 * Handles CRUD operations for notes including pagination support.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RegulatoryNoteService {

    private final RegulatoryNoteRepository noteRepository;
    private final SubstanceRepository substanceRepository;

    /**
     * Create a new regulatory note for a substance.
     *
     * @param substanceId the substance ID
     * @param request the create request
     * @return the created note response
     * @throws ResourceNotFoundException if substance not found
     */
    public RegulatoryNoteResponse create(UUID substanceId, CreateRegulatoryNoteRequest request) {
        log.info("Creating regulatory note for substance {}", substanceId);

        // Verify substance exists
        Substance substance = substanceRepository.findById(substanceId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId));

        // Create note
        RegulatoryNote note = RegulatoryNote.builder().substance(substance).content(request.content()).build();

        RegulatoryNote saved = noteRepository.save(note);
        log.debug("Created regulatory note {} for substance {}", saved.getId(), substanceId);

        return RegulatoryNoteMapper.toResponse(saved);
    }

    /**
     * Get all notes for a substance with pagination.
     *
     * @param substanceId the substance ID
     * @param pageable the pagination information
     * @return page of note responses
     * @throws ResourceNotFoundException if substance not found
     */
    @Transactional(readOnly = true)
    public Page<RegulatoryNoteResponse> getAll(UUID substanceId, Pageable pageable) {
        log.debug("Getting notes for substance {}", substanceId);

        // Verify substance exists
        if (!substanceRepository.existsById(substanceId)) {
            throw new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId);
        }

        Page<RegulatoryNote> notes = noteRepository.findBySubstanceIdOrderByCreatedDateDesc(substanceId, pageable);
        return notes.map(RegulatoryNoteMapper::toResponse);
    }

    /**
     * Get a single note by ID.
     *
     * @param noteId the note ID
     * @return the note response
     * @throws ResourceNotFoundException if note not found
     */
    @Transactional(readOnly = true)
    public RegulatoryNoteResponse getById(UUID noteId) {
        log.debug("Getting note {}", noteId);

        RegulatoryNote note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.regulatory.note.not.found.by.id", noteId));

        return RegulatoryNoteMapper.toResponse(note);
    }

    /**
     * Update a regulatory note.
     *
     * @param noteId the note ID
     * @param request the update request
     * @return the updated note response
     * @throws ResourceNotFoundException if note not found
     */
    public RegulatoryNoteResponse update(UUID noteId, UpdateRegulatoryNoteRequest request) {
        log.info("Updating regulatory note {}", noteId);

        RegulatoryNote note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.regulatory.note.not.found.by.id", noteId));

        note.setContent(request.content());
        RegulatoryNote updated = noteRepository.save(note);
        log.debug("Updated regulatory note {}", noteId);

        return RegulatoryNoteMapper.toResponse(updated);
    }

    /**
     * Delete a regulatory note.
     *
     * @param noteId the note ID
     * @throws ResourceNotFoundException if note not found
     */
    public void delete(UUID noteId) {
        log.info("Deleting regulatory note {}", noteId);

        if (!noteRepository.existsById(noteId)) {
            throw new ResourceNotFoundException("exception.regulatory.note.not.found.by.id", noteId);
        }

        noteRepository.deleteById(noteId);
        log.debug("Deleted regulatory note {}", noteId);
    }
}
