package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.SpmStatus;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateSpmStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.SpmStatusResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateSpmStatusRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.SpmStatusMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.SpmStatusRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing SpmStatus (Synthetic Polymer Microparticles) entities.
 *
 * <p>
 * Provides business logic for creating, reading, updating, and deleting SPM status records. Ensures data integrity
 * through validation and handles all domain-specific exceptions.
 * </p>
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
public class SpmStatusService {
    private static final Logger logger = LoggerFactory.getLogger(SpmStatusService.class);

    private final SpmStatusRepository repository;

    /**
     * Creates a new SpmStatus record.
     *
     * <p>
     * Validates that the status value is unique before persisting.
     * </p>
     *
     * @param request the creation request containing SPM status details
     * @return the created SPM status response with audit fields
     * @throws DuplicateResourceException if an SPM status with this value already exists
     */
    public SpmStatusResponse create(CreateSpmStatusRequest request) {
        logger.info("Creating SPM status with value: {}", request.statusValue());

        if (repository.existsByStatusValue(request.statusValue())) {
            logger.warn("Duplicate SPM status value: {}", request.statusValue());
            throw new DuplicateResourceException("exception.duplicate.spm.status.value", request.statusValue());
        }

        SpmStatus entity = SpmStatusMapper.toEntity(request);
        SpmStatus saved = repository.save(entity);

        logger.debug("SPM status created: {}", saved.getId());
        return SpmStatusMapper.toResponse(saved);
    }

    /**
     * Retrieves an SpmStatus by ID.
     *
     * @param id the SPM status ID
     * @return the SPM status response
     * @throws ResourceNotFoundException if the SPM status is not found
     */
    @Transactional(readOnly = true)
    public SpmStatusResponse findById(UUID id) {
        logger.debug("Retrieving SPM status with ID: {}", id);
        return repository.findById(id).map(SpmStatusMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("exception.spm.status.not.found.by.id", id));
    }

    /**
     * Retrieves an SpmStatus by its status value.
     *
     * @param statusValue the SPM status value (e.g., "Banned", "Derogation 4A")
     * @return the SPM status response
     * @throws ResourceNotFoundException if an SPM status with this value is not found
     */
    @Transactional(readOnly = true)
    public SpmStatusResponse findByStatusValue(String statusValue) {
        logger.debug("Retrieving SPM status with value: {}", statusValue);
        return repository.findByStatusValue(statusValue).map(SpmStatusMapper::toResponse).orElseThrow(
                () -> new ResourceNotFoundException("exception.spm.status.not.found.by.value", statusValue));
    }

    /**
     * Retrieves all SpmStatus records with pagination.
     *
     * @param pageable the pagination parameters
     * @return a page of SPM status responses
     */
    @Transactional(readOnly = true)
    public Page<SpmStatusResponse> findAll(Pageable pageable) {
        logger.debug("Retrieving SPM statuses with pagination: {}", pageable);
        return repository.findAll(pageable).map(SpmStatusMapper::toResponse);
    }

    /**
     * Retrieves all SpmStatus records with optional search filter and pagination.
     *
     * @param search optional search term for filtering statuses by statusValue (case-insensitive)
     * @param pageable the pagination parameters
     * @return a page of SPM status responses
     */
    @Transactional(readOnly = true)
    public Page<SpmStatusResponse> findAllFiltered(Optional<String> search, Pageable pageable) {
        logger.debug("Retrieving SPM statuses with search: {} and pagination: {}", search.orElse(null), pageable);
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByStatusValueIgnoreCaseContaining(search.get(), pageable)
                    .map(SpmStatusMapper::toResponse);
        }
        return repository.findAll(pageable).map(SpmStatusMapper::toResponse);
    }

    /**
     * Updates an existing SpmStatus record.
     *
     * <p>
     * Only fields provided in the request are updated. Validates status value uniqueness if a new value is provided.
     * </p>
     *
     * @param id the SPM status ID to update
     * @param request the update request
     * @return the updated SPM status response
     * @throws ResourceNotFoundException if the SPM status is not found
     * @throws DuplicateResourceException if the new status value already exists for another SPM status
     */
    public SpmStatusResponse update(UUID id, UpdateSpmStatusRequest request) {
        logger.info("Updating SPM status with ID: {}", id);

        SpmStatus entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.spm.status.not.found.by.id", id));

        if (request.statusValue().isPresent()) {
            String newStatusValue = request.statusValue().get();
            if (repository.existsByStatusValueAndIdNot(newStatusValue, id)) {
                logger.warn("Duplicate status value for update: {}", newStatusValue);
                throw new DuplicateResourceException("exception.duplicate.spm.status.value", newStatusValue);
            }
        }

        SpmStatusMapper.updateEntity(entity, request);
        SpmStatus saved = repository.saveAndFlush(entity);

        logger.debug("SPM status updated: {}", saved.getId());
        return SpmStatusMapper.toResponse(saved);
    }

    /**
     * Deletes an SpmStatus record by ID.
     *
     * @param id the SPM status ID to delete
     * @throws ResourceNotFoundException if the SPM status is not found
     */
    public void delete(UUID id) {
        logger.info("Deleting SPM status with ID: {}", id);

        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("exception.spm.status.not.found.by.id", id);
        }

        repository.deleteById(id);
        logger.debug("SPM status deleted: {}", id);
    }
}
