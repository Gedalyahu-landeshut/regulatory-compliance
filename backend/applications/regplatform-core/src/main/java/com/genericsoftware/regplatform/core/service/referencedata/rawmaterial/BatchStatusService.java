package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.BatchStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateBatchStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateBatchStatusRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.BatchStatusMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.BatchStatusRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing BatchStatus reference data (MP-647).
 *
 * <p>
 * The four standard statuses seeded by migration V027 (Quarantine, Released, Rejected, Expired) are immutable: neither
 * {@link #update(UUID, UpdateBatchStatusRequest)} nor {@link #delete(UUID)} may act on a row whose {@code standard}
 * flag is {@code true}. The {@code EXPIRED} status is additionally {@code system}-flagged, but since it is also
 * {@code standard}, the same immutability check already protects it — the exception message names the status so a
 * caller sees precisely why the standard/system row was refused.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class BatchStatusService {

    private final BatchStatusRepository repository;
    private final RawmaterialBatchRepository batchRepository;

    /**
     * Creates a new custom batch status.
     *
     * @param request the create request
     * @return the created batch status response
     * @throws DuplicateResourceException if a batch status with the same code already exists
     */
    public BatchStatusResponse create(CreateBatchStatusRequest request) {
        log.info("Creating new batch status with code: {}", request.code());

        if (repository.existsByCode(request.code())) {
            log.warn("Batch status with code already exists: {}", request.code());
            throw new DuplicateResourceException("exception.batch.status.code.already.exists", request.code());
        }

        BatchStatus saved = repository.save(BatchStatusMapper.toEntity(request));
        log.info("Batch status created with ID: {}", saved.getId());
        return BatchStatusMapper.toResponse(saved);
    }

    /**
     * Retrieves a batch status by ID.
     *
     * @param id the batch status ID
     * @return the batch status response
     * @throws ResourceNotFoundException if the batch status is not found
     */
    @Transactional(readOnly = true)
    public BatchStatusResponse getById(UUID id) {
        log.debug("Fetching batch status with ID: {}", id);
        return BatchStatusMapper.toResponse(getEntityById(id));
    }

    /**
     * Retrieves all batch statuses with pagination.
     *
     * @param pageable the pagination parameters
     * @return a page of batch status responses
     */
    @Transactional(readOnly = true)
    public Page<BatchStatusResponse> getAll(Pageable pageable) {
        log.debug("Fetching batch statuses with pagination: {}", pageable);
        return repository.findAll(pageable).map(BatchStatusMapper::toResponse);
    }

    /**
     * Updates an existing custom batch status.
     *
     * @param id the batch status ID
     * @param request the update request
     * @return the updated batch status response
     * @throws ResourceNotFoundException if the batch status is not found
     * @throws DuplicateResourceException if the new code already exists for a different batch status
     * @throws BusinessRuleException if the batch status is a standard (or system) row
     */
    public BatchStatusResponse update(UUID id, UpdateBatchStatusRequest request) {
        log.info("Updating batch status with ID: {}", id);

        BatchStatus entity = getEntityById(id);
        rejectIfStandard(entity);

        request.code().ifPresent(newCode -> {
            if (repository.existsByCodeAndIdNot(newCode, id)) {
                log.warn("Batch status with code already exists: {}", newCode);
                throw new DuplicateResourceException("exception.batch.status.code.already.exists", newCode);
            }
        });

        BatchStatusMapper.updateEntity(request, entity);
        BatchStatus updated = repository.save(entity);

        log.info("Batch status updated with ID: {}", id);
        return BatchStatusMapper.toResponse(updated);
    }

    /**
     * Deletes a custom batch status not currently referenced by any batch.
     *
     * @param id the batch status ID
     * @throws ResourceNotFoundException if the batch status is not found
     * @throws BusinessRuleException if the batch status is a standard (or system) row
     * @throws ResourceInUseException if one or more batches currently reference this status
     */
    public void delete(UUID id) {
        log.info("Deleting batch status with ID: {}", id);

        BatchStatus entity = getEntityById(id);
        rejectIfStandard(entity);

        if (batchRepository.countByBatchStatusId(id) > 0) {
            log.warn("Batch status '{}' is in use and cannot be deleted", entity.getCode());
            throw new ResourceInUseException("exception.batch.status.in.use", entity.getLabel());
        }

        repository.deleteById(id);
        log.info("Batch status deleted with ID: {}", id);
    }

    private void rejectIfStandard(BatchStatus entity) {
        if (Boolean.TRUE.equals(entity.getStandard())) {
            log.warn("Batch status '{}' is standard/system-managed and cannot be modified", entity.getCode());
            throw new BusinessRuleException("exception.batch.status.standard.immutable", entity.getLabel());
        }
    }

    private BatchStatus getEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Batch status not found with ID: {}", id);
            return new ResourceNotFoundException("exception.batch.status.not.found.by.id", id);
        });
    }
}
