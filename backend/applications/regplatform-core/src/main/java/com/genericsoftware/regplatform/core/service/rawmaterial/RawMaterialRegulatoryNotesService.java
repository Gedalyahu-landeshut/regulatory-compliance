package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialRegulatoryNotes;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialRegulatoryNotesRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialRegulatoryNotesResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialRegulatoryNotesRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.RawMaterialRegulatoryNotesMapper;
import com.genericsoftware.regplatform.core.repository.RawMaterialRegulatoryNotesRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing raw material regulatory notes.
 *
 * <p>
 * Provides CRUD operations for regulatory notes associated with a raw material.
 *
 * @since 5.1
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawMaterialRegulatoryNotesService {

    private final RawMaterialRegulatoryNotesRepository regulatoryNotesRepository;
    private final RawMaterialRepository rawmaterialRepository;

    /**
     * Creates a new regulatory note.
     *
     * @param request the create request containing rawmaterialId and notes
     * @return the created note response
     * @throws DuplicateResourceException if notes already exist for the raw material
     * @throws ResourceNotFoundException if raw material not found
     */
    public RawMaterialRegulatoryNotesResponse create(CreateRawMaterialRegulatoryNotesRequest request) {
        RawMaterial rawmaterial = rawmaterialRepository.findById(request.rawmaterialId()).orElseThrow(
                () -> new ResourceNotFoundException("exception.rawmaterial.not.found.by.id", request.rawmaterialId()));

        if (regulatoryNotesRepository.existsByRawmaterial(rawmaterial)) {
            throw new DuplicateResourceException("exception.duplicate.rawmaterial.regulatory.notes",
                    request.rawmaterialId());
        }

        RawMaterialRegulatoryNotes entity =
                RawMaterialRegulatoryNotes.builder().rawmaterial(rawmaterial).notes(request.notes()).build();

        RawMaterialRegulatoryNotes saved = regulatoryNotesRepository.save(entity);
        log.info("Created regulatory notes for rawmaterialId={}", request.rawmaterialId());

        return RawMaterialRegulatoryNotesMapper.toResponse(saved);
    }

    /**
     * Retrieves regulatory notes by ID.
     *
     * @param id the notes record ID
     * @return the notes response
     * @throws ResourceNotFoundException if notes not found
     */
    @Transactional(readOnly = true)
    public RawMaterialRegulatoryNotesResponse getById(UUID id) {
        RawMaterialRegulatoryNotes entity = regulatoryNotesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.regulatory.notes.not.found.by.id", id));

        return RawMaterialRegulatoryNotesMapper.toResponse(entity);
    }

    /**
     * Retrieves regulatory notes for a raw material.
     *
     * @param rawmaterialId the raw material ID
     * @return the notes response
     * @throws ResourceNotFoundException if raw material or notes not found
     */
    @Transactional(readOnly = true)
    public RawMaterialRegulatoryNotesResponse getByRawmaterial(UUID rawmaterialId) {
        RawMaterial rawmaterial = rawmaterialRepository.findById(rawmaterialId).orElseThrow(
                () -> new ResourceNotFoundException("exception.rawmaterial.not.found.by.id", rawmaterialId));

        RawMaterialRegulatoryNotes entity = regulatoryNotesRepository.findByRawmaterial(rawmaterial)
                .orElseThrow(() -> new ResourceNotFoundException("exception.regulatory.notes.not.found.by.rawmaterial",
                        rawmaterialId));

        return RawMaterialRegulatoryNotesMapper.toResponse(entity);
    }

    /**
     * Updates regulatory notes by ID.
     *
     * @param id the notes record ID
     * @param request the update request with optional fields
     * @return the updated notes response
     * @throws ResourceNotFoundException if notes not found
     */
    public RawMaterialRegulatoryNotesResponse update(UUID id, UpdateRawMaterialRegulatoryNotesRequest request) {
        RawMaterialRegulatoryNotes entity = regulatoryNotesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.regulatory.notes.not.found.by.id", id));

        RawMaterialRegulatoryNotesMapper.updateEntity(request, entity);
        RawMaterialRegulatoryNotes updated = regulatoryNotesRepository.save(entity);

        log.info("Updated regulatory notes with id={}", id);

        return RawMaterialRegulatoryNotesMapper.toResponse(updated);
    }

    /**
     * Deletes regulatory notes by ID.
     *
     * @param id the notes record ID
     * @throws ResourceNotFoundException if notes not found
     */
    public void deleteById(UUID id) {
        if (!regulatoryNotesRepository.existsById(id)) {
            throw new ResourceNotFoundException("exception.regulatory.notes.not.found.by.id", id);
        }

        regulatoryNotesRepository.deleteById(id);
        log.info("Deleted regulatory notes with id={}", id);
    }

    /**
     * Deletes regulatory notes for a raw material.
     *
     * @param rawmaterialId the raw material ID
     * @throws ResourceNotFoundException if raw material not found
     */
    public void deleteByRawmaterial(UUID rawmaterialId) {
        RawMaterial rawmaterial = rawmaterialRepository.findById(rawmaterialId).orElseThrow(
                () -> new ResourceNotFoundException("exception.rawmaterial.not.found.by.id", rawmaterialId));

        regulatoryNotesRepository.deleteByRawmaterial(rawmaterial);
        log.info("Deleted regulatory notes for rawmaterialId={}", rawmaterialId);
    }
}
