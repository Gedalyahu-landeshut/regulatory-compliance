package com.genericsoftware.regplatform.core.service.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFunction;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceFunctionRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceFunctionReferenceResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceFunctionRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.substance.SubstanceFunctionReferenceMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceFunctionRepository;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing SubstanceFunction entities.
 *
 * <p>
 * Provides CRUD operations for substance functions with proper validation and exception handling.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SubstanceFunctionService {

    private final SubstanceFunctionRepository repository;

    /**
     * Creates a new substance function.
     *
     * @param request the create request
     * @return the created substance function response
     * @throws DuplicateResourceException if a substance function with the same name already exists
     */
    public SubstanceFunctionReferenceResponse create(CreateSubstanceFunctionRequest request) {
        log.info("Creating new substance function with name: {}", request.name());

        if (repository.existsByName(request.name())) {
            log.warn("Substance function with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.substance.function.name.already.exists", request.name());
        }

        SubstanceFunction entity = SubstanceFunctionReferenceMapper.toEntity(request);
        SubstanceFunction saved = repository.save(entity);

        log.info("Substance function created with ID: {}", saved.getId());
        return SubstanceFunctionReferenceMapper.toResponse(saved);
    }

    /**
     * Retrieves a substance function by ID.
     *
     * @param id the substance function ID
     * @return the substance function response
     * @throws ResourceNotFoundException if the substance function is not found
     */
    @Transactional(readOnly = true)
    public SubstanceFunctionReferenceResponse getById(UUID id) {
        log.debug("Fetching substance function with ID: {}", id);

        SubstanceFunction entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Substance function not found with ID: {}", id);
            return new ResourceNotFoundException("exception.substance.function.not.found.by.id", id);
        });

        return SubstanceFunctionReferenceMapper.toResponse(entity);
    }

    /**
     * Retrieves all substance functions with pagination.
     *
     * @param pageable the pagination information
     * @return a page of substance function responses
     */
    @Transactional(readOnly = true)
    public Page<SubstanceFunctionReferenceResponse> getAll(Pageable pageable) {
        log.debug("Fetching substance functions with pagination: {}", pageable);
        return repository.findAll(pageable).map(SubstanceFunctionReferenceMapper::toResponse);
    }

    /**
     * Retrieves all substance functions with optional search filter and pagination.
     *
     * @param search optional search term for filtering functions by name (case-insensitive)
     * @param pageable the pagination information
     * @return a page of substance function responses
     */
    @Transactional(readOnly = true)
    public Page<SubstanceFunctionReferenceResponse> getAllFiltered(Optional<String> search, Pageable pageable) {
        log.debug("Fetching substance functions with search: {} and pagination: {}", search.orElse(null), pageable);
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByNameIgnoreCaseContaining(search.get(), pageable)
                    .map(SubstanceFunctionReferenceMapper::toResponse);
        }
        return repository.findAll(pageable).map(SubstanceFunctionReferenceMapper::toResponse);
    }

    /**
     * Updates a substance function.
     *
     * @param id the substance function ID
     * @param request the update request
     * @return the updated substance function response
     * @throws ResourceNotFoundException if the substance function is not found
     */
    public SubstanceFunctionReferenceResponse update(UUID id, UpdateSubstanceFunctionRequest request) {
        log.info("Updating substance function with ID: {}", id);

        SubstanceFunction entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Substance function not found with ID: {}", id);
            return new ResourceNotFoundException("exception.substance.function.not.found.by.id", id);
        });

        SubstanceFunctionReferenceMapper.updateEntity(request, entity);
        SubstanceFunction updated = repository.save(entity);

        log.info("Substance function updated with ID: {}", id);
        return SubstanceFunctionReferenceMapper.toResponse(updated);
    }

    /**
     * Deletes a substance function.
     *
     * @param id the substance function ID
     * @throws ResourceNotFoundException if the substance function is not found
     */
    public void delete(UUID id) {
        log.info("Deleting substance function with ID: {}", id);

        if (!repository.existsById(id)) {
            log.warn("Substance function not found with ID: {}", id);
            throw new ResourceNotFoundException("exception.substance.function.not.found.by.id", id);
        }

        repository.deleteById(id);
        log.info("Substance function deleted with ID: {}", id);
    }
}
