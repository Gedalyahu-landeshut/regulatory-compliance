package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ReachStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.CreateReachStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.ReachStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.UpdateReachStatusRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.ReachStatusMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.ReachStatusRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing ReachStatus reference data.
 *
 * <p>
 * Provides CRUD operations for REACH registration statuses.
 *
 * @since 5.1
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ReachStatusService {

    private final ReachStatusRepository repository;

    /**
     * Creates a new REACH status.
     *
     * @param request the create request
     * @return the created REACH status response
     * @throws DuplicateResourceException if a REACH status with the same code already exists
     */
    public ReachStatusResponse create(CreateReachStatusRequest request) {
        log.info("Creating new REACH status with code: {}", request.code());

        if (repository.existsByCode(request.code())) {
            log.warn("REACH status with code already exists: {}", request.code());
            throw new DuplicateResourceException("exception.reach.status.code.already.exists", request.code());
        }

        ReachStatus entity = ReachStatusMapper.toEntity(request);
        ReachStatus saved = repository.save(entity);

        log.info("REACH status created with ID: {}", saved.getId());
        return ReachStatusMapper.toResponse(saved);
    }

    /**
     * Retrieves a REACH status by ID.
     *
     * @param id the REACH status ID
     * @return the REACH status response
     * @throws ResourceNotFoundException if the REACH status is not found
     */
    @Transactional(readOnly = true)
    public ReachStatusResponse getById(UUID id) {
        log.debug("Fetching REACH status with ID: {}", id);

        ReachStatus entity = repository.findById(id).orElseThrow(() -> {
            log.warn("REACH status not found with ID: {}", id);
            return new ResourceNotFoundException("exception.reach.status.not.found.by.id", id);
        });

        return ReachStatusMapper.toResponse(entity);
    }

    /**
     * Retrieves all REACH statuses with pagination, ordered by displayOrder.
     *
     * @param pageable the pagination information
     * @return a page of REACH status responses
     */
    @Transactional(readOnly = true)
    public Page<ReachStatusResponse> getAll(Pageable pageable) {
        log.debug("Fetching REACH statuses with pagination: {}", pageable);
        return repository.findAllByOrderByDisplayOrder(pageable).map(ReachStatusMapper::toResponse);
    }

    /**
     * Retrieves all REACH statuses with optional search filter and pagination.
     *
     * @param search optional search term for filtering statuses by description or code (case-insensitive)
     * @param pageable the pagination information
     * @return a page of REACH status responses
     */
    @Transactional(readOnly = true)
    public Page<ReachStatusResponse> getAllFiltered(Optional<String> search, Pageable pageable) {
        log.debug("Fetching REACH statuses with search: {} and pagination: {}", search.orElse(null), pageable);
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.searchByDescriptionOrCode(search.get(), pageable).map(ReachStatusMapper::toResponse);
        }
        return repository.findAllByOrderByDisplayOrder(pageable).map(ReachStatusMapper::toResponse);
    }

    /**
     * Updates a REACH status.
     *
     * @param id the REACH status ID
     * @param request the update request
     * @return the updated REACH status response
     * @throws ResourceNotFoundException if the REACH status is not found
     * @throws DuplicateResourceException if the new code already exists (other than current entity)
     */
    public ReachStatusResponse update(UUID id, UpdateReachStatusRequest request) {
        log.info("Updating REACH status with ID: {}", id);

        ReachStatus entity = repository.findById(id).orElseThrow(() -> {
            log.warn("REACH status not found with ID: {}", id);
            return new ResourceNotFoundException("exception.reach.status.not.found.by.id", id);
        });

        // Check for duplicate code if it's being updated
        if (request.code().isPresent()) {
            String newCode = request.code().get();
            if (!newCode.equals(entity.getCode()) && repository.existsByCodeAndIdNot(newCode, id)) {
                log.warn("REACH status with code already exists: {}", newCode);
                throw new DuplicateResourceException("exception.reach.status.code.already.exists", newCode);
            }
        }

        ReachStatus updated = ReachStatusMapper.updateEntity(entity, request);
        ReachStatus saved = repository.save(updated);

        log.info("REACH status updated with ID: {}", id);
        return ReachStatusMapper.toResponse(saved);
    }

    /**
     * Deletes a REACH status.
     *
     * @param id the REACH status ID
     * @throws ResourceNotFoundException if the REACH status is not found
     */
    public void delete(UUID id) {
        log.info("Deleting REACH status with ID: {}", id);

        if (!repository.existsById(id)) {
            log.warn("REACH status not found with ID: {}", id);
            throw new ResourceNotFoundException("exception.reach.status.not.found.by.id", id);
        }

        repository.deleteById(id);
        log.info("REACH status deleted with ID: {}", id);
    }
}
