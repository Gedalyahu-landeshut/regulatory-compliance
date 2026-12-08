package com.genericsoftware.regplatform.core.service.referencedata.shared;

import com.genericsoftware.regplatform.core.domain.referencedata.shared.MainOrigin;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.CreateMainOriginRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.MainOriginResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.UpdateMainOriginRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.shared.MainOriginMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.MainOriginRepository;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing MainOrigin entities.
 *
 * <p>
 * Provides CRUD operations for main origins with proper validation and exception handling.
 *
 * @since 4.1.1
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class MainOriginService {

    private final MainOriginRepository repository;

    /**
     * Creates a new main origin.
     *
     * @param request the create request
     * @return the created main origin response
     * @throws DuplicateResourceException if a main origin with the same name already exists
     */
    public MainOriginResponse create(CreateMainOriginRequest request) {
        log.info("Creating new main origin with name: {}", request.name());

        if (repository.existsByName(request.name())) {
            log.warn("Main origin with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.main.origin.name.already.exists", request.name());
        }

        MainOrigin entity = MainOriginMapper.toEntity(request);
        MainOrigin saved = repository.save(entity);

        log.info("Main origin created with ID: {}", saved.getId());
        return MainOriginMapper.toResponse(saved);
    }

    /**
     * Retrieves a main origin by ID.
     *
     * @param id the main origin ID
     * @return the main origin response
     * @throws ResourceNotFoundException if the main origin is not found
     */
    @Transactional(readOnly = true)
    public MainOriginResponse getById(UUID id) {
        log.debug("Fetching main origin with ID: {}", id);

        MainOrigin entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Main origin not found with ID: {}", id);
            return new ResourceNotFoundException("exception.main.origin.not.found.by.id", id);
        });

        return MainOriginMapper.toResponse(entity);
    }

    /**
     * Retrieves all main origins with pagination.
     *
     * @param pageable the pagination information
     * @return a page of main origin responses
     */
    @Transactional(readOnly = true)
    public Page<MainOriginResponse> getAll(Pageable pageable) {
        log.debug("Fetching main origins with pagination: {}", pageable);
        return repository.findAll(pageable).map(MainOriginMapper::toResponse);
    }

    /**
     * Retrieves all main origins with optional search filter and pagination.
     *
     * @param search optional search term for filtering origins by name (case-insensitive)
     * @param pageable the pagination information
     * @return a page of main origin responses
     */
    @Transactional(readOnly = true)
    public Page<MainOriginResponse> getAllFiltered(Optional<String> search, Pageable pageable) {
        log.debug("Fetching main origins with search: {} and pagination: {}", search.orElse(null), pageable);
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByNameIgnoreCaseContaining(search.get(), pageable).map(MainOriginMapper::toResponse);
        }
        return repository.findAll(pageable).map(MainOriginMapper::toResponse);
    }

    /**
     * Updates a main origin.
     *
     * @param id the main origin ID
     * @param request the update request
     * @return the updated main origin response
     * @throws ResourceNotFoundException if the main origin is not found
     * @throws DuplicateResourceException if the new name already exists (other than current entity)
     */
    public MainOriginResponse update(UUID id, UpdateMainOriginRequest request) {
        log.info("Updating main origin with ID: {}", id);

        MainOrigin entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Main origin not found with ID: {}", id);
            return new ResourceNotFoundException("exception.main.origin.not.found.by.id", id);
        });

        // Check for name uniqueness if updating the name
        if (request.name().isPresent()) {
            String newName = request.name().get();
            if (repository.existsByNameAndIdNot(newName, id)) {
                log.warn("Main origin with name already exists (excluding current): {}", newName);
                throw new DuplicateResourceException("exception.main.origin.name.already.exists", newName);
            }
        }

        MainOriginMapper.updateEntity(request, entity);
        MainOrigin updated = repository.save(entity);

        log.info("Main origin updated with ID: {}", id);
        return MainOriginMapper.toResponse(updated);
    }

    /**
     * Deletes a main origin by ID.
     *
     * @param id the main origin ID
     * @throws ResourceNotFoundException if the main origin is not found
     */
    public void delete(UUID id) {
        log.info("Deleting main origin with ID: {}", id);

        if (!repository.existsById(id)) {
            log.warn("Main origin not found with ID: {}", id);
            throw new ResourceNotFoundException("exception.main.origin.not.found.by.id", id);
        }

        repository.deleteById(id);
        log.info("Main origin deleted with ID: {}", id);
    }
}
