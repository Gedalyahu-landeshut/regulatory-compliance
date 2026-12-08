package com.genericsoftware.regplatform.core.service.warning;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.warning.RawMaterialNote;
import com.genericsoftware.regplatform.core.dto.warning.NoteResponse;
import com.genericsoftware.regplatform.core.dto.warning.CreateNoteRequest;
import com.genericsoftware.regplatform.core.dto.warning.UpdateNoteRequest;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.warning.NoteMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.warning.RawMaterialNoteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing notes associated with raw materials.
 *
 * <p>
 * Provides business logic for creating, updating, retrieving, and deleting notes. Supports an upsert pattern where
 * creating a note for a raw material that already has one will update it instead.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawMaterialNoteService {

    private final RawMaterialNoteRepository repository;
    private final RawMaterialRepository rawMaterialRepository;

    /**
     * Creates or updates a note for a raw material (upsert pattern).
     *
     * @param rawMaterialId the raw material ID
     * @param request the creation request containing note details
     * @return the created or updated note response
     * @throws ResourceNotFoundException if the raw material is not found
     */
    public NoteResponse createOrUpdate(UUID rawMaterialId, CreateNoteRequest request) {
        log.debug("Creating or updating note for raw material ID: {}", rawMaterialId);

        // Validate raw material exists
        RawMaterial rawMaterial = rawMaterialRepository.findById(rawMaterialId).orElseThrow(() -> {
            log.warn("Raw material not found with ID: {}", rawMaterialId);
            return new ResourceNotFoundException("exception.raw.material.not.found.by.id", rawMaterialId);
        });

        // Find existing note or create new one
        RawMaterialNote entity = repository.findByRawMaterialId(rawMaterialId)
                .orElse(RawMaterialNote.builder().rawMaterial(rawMaterial).build());

        entity.setNoteText(request.noteText());
        RawMaterialNote saved = repository.save(entity);

        log.info("Note created or updated for raw material ID: {}", rawMaterialId);
        return NoteMapper.toResponse(saved);
    }

    /**
     * Retrieves a note for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return the note response
     * @throws ResourceNotFoundException if the note is not found
     */
    @Transactional(readOnly = true)
    public NoteResponse getByRawMaterial(UUID rawMaterialId) {
        log.debug("Finding note for raw material ID: {}", rawMaterialId);
        RawMaterialNote entity = repository.findByRawMaterialId(rawMaterialId).orElseThrow(() -> {
            log.warn("Note not found for raw material ID: {}", rawMaterialId);
            return new ResourceNotFoundException("exception.note.not.found.for.raw.material", rawMaterialId);
        });
        return NoteMapper.toResponse(entity);
    }

    /**
     * Updates an existing note.
     *
     * @param rawMaterialId the raw material ID
     * @param request the update request containing optional fields
     * @return the updated note response
     * @throws ResourceNotFoundException if the note is not found
     */
    public NoteResponse update(UUID rawMaterialId, UpdateNoteRequest request) {
        log.debug("Updating note for raw material ID: {}", rawMaterialId);

        RawMaterialNote entity = repository.findByRawMaterialId(rawMaterialId).orElseThrow(() -> {
            log.warn("Note not found for raw material ID: {}", rawMaterialId);
            return new ResourceNotFoundException("exception.note.not.found.for.raw.material", rawMaterialId);
        });

        NoteMapper.updateEntity(entity, request);
        RawMaterialNote updated = repository.save(entity);

        log.info("Note updated for raw material ID: {}", rawMaterialId);
        return NoteMapper.toResponse(updated);
    }

    /**
     * Deletes a note for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @throws ResourceNotFoundException if the note is not found
     */
    public void delete(UUID rawMaterialId) {
        log.debug("Deleting note for raw material ID: {}", rawMaterialId);

        RawMaterialNote entity = repository.findByRawMaterialId(rawMaterialId).orElseThrow(() -> {
            log.warn("Note not found for raw material ID: {}", rawMaterialId);
            return new ResourceNotFoundException("exception.note.not.found.for.raw.material", rawMaterialId);
        });

        repository.delete(entity);
        log.info("Note deleted for raw material ID: {}", rawMaterialId);
    }
}
