package com.genericsoftware.regplatform.core.service.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFamily;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceFamilyRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceFamilyResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceFamilyRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.substance.SubstanceFamilyMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceFamilyRepository;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing SubstanceFamily entities.
 *
 * <p>
 * Provides CRUD operations for substance families with proper validation and exception handling.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SubstanceFamilyService {

    private final SubstanceFamilyRepository repository;

    /**
     * Creates a new substance family.
     *
     * @param request the create request
     * @return the created substance family response
     * @throws DuplicateResourceException if a substance family with the same name already exists
     */
    public SubstanceFamilyResponse create(CreateSubstanceFamilyRequest request) {
        log.info("Creating new substance family with name: {}", request.name());

        if (repository.existsByName(request.name())) {
            log.warn("Substance family with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.substance.family.name.already.exists", request.name());
        }

        SubstanceFamily entity = SubstanceFamilyMapper.toEntity(request);
        SubstanceFamily saved = repository.save(entity);

        log.info("Substance family created with ID: {}", saved.getId());
        return SubstanceFamilyMapper.toResponse(saved);
    }

    /**
     * Retrieves a substance family by ID.
     *
     * @param id the substance family ID
     * @return the substance family response
     * @throws ResourceNotFoundException if the substance family is not found
     */
    @Transactional(readOnly = true)
    public SubstanceFamilyResponse getById(UUID id) {
        log.debug("Fetching substance family with ID: {}", id);

        SubstanceFamily entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Substance family not found with ID: {}", id);
            return new ResourceNotFoundException("exception.substance.family.not.found.by.id", id);
        });

        return SubstanceFamilyMapper.toResponse(entity);
    }

    /**
     * Retrieves all substance families with pagination.
     *
     * @param pageable the pagination information
     * @return a page of substance family responses
     */
    @Transactional(readOnly = true)
    public Page<SubstanceFamilyResponse> getAll(Pageable pageable) {
        log.debug("Fetching substance families with pagination: {}", pageable);
        return repository.findAll(pageable).map(SubstanceFamilyMapper::toResponse);
    }

    /**
     * Retrieves all substance families with optional search filter and pagination.
     *
     * @param search optional search term for filtering families by name (case-insensitive)
     * @param pageable the pagination information
     * @return a page of substance family responses
     */
    @Transactional(readOnly = true)
    public Page<SubstanceFamilyResponse> getAllFiltered(Optional<String> search, Pageable pageable) {
        log.debug("Fetching substance families with search: {} and pagination: {}", search.orElse(null), pageable);
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByNameIgnoreCaseContaining(search.get(), pageable)
                    .map(SubstanceFamilyMapper::toResponse);
        }
        return repository.findAll(pageable).map(SubstanceFamilyMapper::toResponse);
    }

    /**
     * Updates a substance family.
     *
     * @param id the substance family ID
     * @param request the update request
     * @return the updated substance family response
     * @throws ResourceNotFoundException if the substance family is not found
     */
    public SubstanceFamilyResponse update(UUID id, UpdateSubstanceFamilyRequest request) {
        log.info("Updating substance family with ID: {}", id);

        SubstanceFamily entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Substance family not found with ID: {}", id);
            return new ResourceNotFoundException("exception.substance.family.not.found.by.id", id);
        });

        SubstanceFamilyMapper.updateEntity(request, entity);
        SubstanceFamily updated = repository.save(entity);

        log.info("Substance family updated with ID: {}", id);
        return SubstanceFamilyMapper.toResponse(updated);
    }

    /**
     * Deletes a substance family.
     *
     * @param id the substance family ID
     * @throws ResourceNotFoundException if the substance family is not found
     */
    public void delete(UUID id) {
        log.info("Deleting substance family with ID: {}", id);

        if (!repository.existsById(id)) {
            log.warn("Substance family not found with ID: {}", id);
            throw new ResourceNotFoundException("exception.substance.family.not.found.by.id", id);
        }

        repository.deleteById(id);
        log.info("Substance family deleted with ID: {}", id);
    }
}
