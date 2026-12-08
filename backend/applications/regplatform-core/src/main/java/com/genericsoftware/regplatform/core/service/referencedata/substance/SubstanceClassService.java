package com.genericsoftware.regplatform.core.service.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceClass;

import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceClassResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceClassRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceClassRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.substance.SubstanceClassMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceClassRepository;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing SubstanceClass entities.
 *
 * <p>
 * Provides CRUD operations for classes with proper validation and exception handling.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SubstanceClassService {

    private final SubstanceClassRepository repository;

    /**
     * Creates a new class.
     *
     * @param request the create request
     * @return the created class response
     * @throws DuplicateResourceException if a class with the same name already exists
     */
    public SubstanceClassResponse create(CreateSubstanceClassRequest request) {
        log.info("Creating new class with name: {}", request.name());

        if (repository.existsByName(request.name())) {
            log.warn("Class with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.class.name.already.exists", request.name());
        }

        SubstanceClass entity = SubstanceClassMapper.toEntity(request);
        SubstanceClass saved = repository.save(entity);

        log.info("Class created with ID: {}", saved.getId());
        return SubstanceClassMapper.toResponse(saved);
    }

    /**
     * Retrieves a class by ID.
     *
     * @param id the class ID
     * @return the class response
     * @throws ResourceNotFoundException if the class is not found
     */
    @Transactional(readOnly = true)
    public SubstanceClassResponse getById(UUID id) {
        log.debug("Fetching class with ID: {}", id);

        SubstanceClass entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Class not found with ID: {}", id);
            return new ResourceNotFoundException("exception.class.not.found.by.id", id);
        });

        return SubstanceClassMapper.toResponse(entity);
    }

    /**
     * Retrieves all classes with pagination.
     *
     * @param pageable the pagination information
     * @return a page of class responses
     */
    @Transactional(readOnly = true)
    public Page<SubstanceClassResponse> getAll(Pageable pageable) {
        log.debug("Fetching classes with pagination: {}", pageable);
        return repository.findAll(pageable).map(SubstanceClassMapper::toResponse);
    }

    /**
     * Retrieves all classes with optional search filter and pagination.
     *
     * @param search optional search term for filtering classes by name (case-insensitive)
     * @param pageable the pagination information
     * @return a page of class responses
     */
    @Transactional(readOnly = true)
    public Page<SubstanceClassResponse> getAllFiltered(Optional<String> search, Pageable pageable) {
        log.debug("Fetching classes with search: {} and pagination: {}", search.orElse(null), pageable);
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByNameIgnoreCaseContaining(search.get(), pageable)
                    .map(SubstanceClassMapper::toResponse);
        }
        return repository.findAll(pageable).map(SubstanceClassMapper::toResponse);
    }

    /**
     * Updates a class.
     *
     * @param id the class ID
     * @param request the update request
     * @return the updated class response
     * @throws ResourceNotFoundException if the class is not found
     */
    public SubstanceClassResponse update(UUID id, UpdateSubstanceClassRequest request) {
        log.info("Updating class with ID: {}", id);

        SubstanceClass entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Class not found with ID: {}", id);
            return new ResourceNotFoundException("exception.class.not.found.by.id", id);
        });

        SubstanceClassMapper.updateEntity(request, entity);
        SubstanceClass updated = repository.save(entity);

        log.info("Class updated with ID: {}", id);
        return SubstanceClassMapper.toResponse(updated);
    }

    /**
     * Deletes a class.
     *
     * @param id the class ID
     * @throws ResourceNotFoundException if the class is not found
     */
    public void delete(UUID id) {
        log.info("Deleting class with ID: {}", id);

        if (!repository.existsById(id)) {
            log.warn("Class not found with ID: {}", id);
            throw new ResourceNotFoundException("exception.class.not.found.by.id", id);
        }

        repository.deleteById(id);
        log.info("Class deleted with ID: {}", id);
    }
}
