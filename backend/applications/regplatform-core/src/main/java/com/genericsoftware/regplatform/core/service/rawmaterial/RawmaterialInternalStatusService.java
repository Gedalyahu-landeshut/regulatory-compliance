package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialInternalStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.InternalStatus;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialInternalStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialInternalStatusResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialInternalStatusRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawmaterialInternalStatusMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialInternalStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.InternalStatusReferenceDataRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing RawmaterialInternalStatus entities.
 *
 * <p>
 * Provides CRUD operations for raw material and internal status associations.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawmaterialInternalStatusService {

    private final RawmaterialInternalStatusRepository repository;
    private final InternalStatusReferenceDataRepository internalStatusRepository;

    /**
     * Creates a new raw material internal status association.
     *
     * @param request the create request
     * @return the created raw material internal status response
     * @throws DuplicateResourceException if the raw material already has an internal status
     */
    public RawmaterialInternalStatusResponse create(CreateRawmaterialInternalStatusRequest request) {
        log.info("Creating new raw material internal status for rawmaterial ID: {} and internal status ID: {}",
                request.rawmaterialId(), request.internalStatusId());

        if (repository.existsByRawmaterialId(request.rawmaterialId())) {
            log.warn("Raw material already has an internal status: {}", request.rawmaterialId());
            throw new DuplicateResourceException("exception.rawmaterial.internal.status.already.exists",
                    request.rawmaterialId());
        }

        // Fetch the InternalStatus entity to populate the relationship
        InternalStatus internalStatus = internalStatusRepository.findById(request.internalStatusId())
                .orElseThrow(() -> new ResourceNotFoundException("exception.internal.status.not.found.by.id",
                        request.internalStatusId()));
        if (!internalStatus.getActive()) {
            throw new BusinessRuleException("exception.reference.data.inactive", internalStatus.getCode());
        }

        RawmaterialInternalStatus entity = RawmaterialInternalStatusMapper.toEntity(request);
        entity.setInternalStatus(internalStatus);
        RawmaterialInternalStatus saved = repository.save(entity);

        log.info("Raw material internal status created with ID: {}", saved.getId());
        return RawmaterialInternalStatusMapper.toResponse(saved);
    }

    /**
     * Retrieves a raw material internal status by ID.
     *
     * @param id the raw material internal status ID
     * @return the raw material internal status response
     * @throws ResourceNotFoundException if the raw material internal status is not found
     */
    @Transactional(readOnly = true)
    public RawmaterialInternalStatusResponse getById(UUID id) {
        log.debug("Fetching raw material internal status with ID: {}", id);

        RawmaterialInternalStatus entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Raw material internal status not found with ID: {}", id);
            return new ResourceNotFoundException("exception.rawmaterial.internal.status.not.found.by.id", id);
        });

        return RawmaterialInternalStatusMapper.toResponse(entity);
    }

    /**
     * Retrieves all raw material internal statuses with pagination.
     *
     * @param pageable the pagination information
     * @return a page of raw material internal status responses
     */
    @Transactional(readOnly = true)
    public Page<RawmaterialInternalStatusResponse> getAll(Pageable pageable) {
        log.debug("Fetching raw material internal statuses with pagination: {}", pageable);
        return repository.findAll(pageable).map(RawmaterialInternalStatusMapper::toResponse);
    }

    /**
     * Updates a raw material internal status.
     *
     * @param id the raw material internal status ID
     * @param request the update request
     * @return the updated raw material internal status response
     * @throws ResourceNotFoundException if the raw material internal status is not found
     */
    public RawmaterialInternalStatusResponse update(UUID id, UpdateRawmaterialInternalStatusRequest request) {
        log.info("Updating raw material internal status with ID: {}", id);

        RawmaterialInternalStatus entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Raw material internal status not found with ID: {}", id);
            return new ResourceNotFoundException("exception.rawmaterial.internal.status.not.found.by.id", id);
        });

        RawmaterialInternalStatusMapper.updateEntity(request, entity);
        RawmaterialInternalStatus updated = repository.save(entity);

        log.info("Raw material internal status updated with ID: {}", id);
        return RawmaterialInternalStatusMapper.toResponse(updated);
    }

    /**
     * Retrieves the raw material internal status for a given raw material ID.
     *
     * @param rawmaterialId the raw material ID
     * @return the raw material internal status response
     * @throws ResourceNotFoundException if no internal status is found for the raw material
     */
    @Transactional(readOnly = true)
    public RawmaterialInternalStatusResponse getByRawmaterialId(UUID rawmaterialId) {
        log.debug("Fetching raw material internal status for rawmaterial ID: {}", rawmaterialId);

        RawmaterialInternalStatus entity = repository.findByRawmaterialId(rawmaterialId).orElseThrow(() -> {
            log.warn("Raw material internal status not found for rawmaterial ID: {}", rawmaterialId);
            return new ResourceNotFoundException("exception.rawmaterial.internal.status.not.found.by.rawmaterial.id",
                    rawmaterialId);
        });

        return RawmaterialInternalStatusMapper.toResponse(entity);
    }

    /**
     * Deletes a raw material internal status by ID.
     *
     * @param id the raw material internal status ID
     * @throws ResourceNotFoundException if the raw material internal status is not found
     */
    public void delete(UUID id) {
        log.info("Deleting raw material internal status with ID: {}", id);

        if (!repository.existsById(id)) {
            log.warn("Raw material internal status not found with ID: {}", id);
            throw new ResourceNotFoundException("exception.rawmaterial.internal.status.not.found.by.id", id);
        }

        repository.deleteById(id);
        log.info("Raw material internal status deleted with ID: {}", id);
    }
}
