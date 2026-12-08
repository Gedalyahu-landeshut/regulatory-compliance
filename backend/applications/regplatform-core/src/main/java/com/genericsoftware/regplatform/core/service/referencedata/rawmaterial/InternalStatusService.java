package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.InternalStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateInternalStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.InternalStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateInternalStatusRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.InternalStatusMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.InternalStatusReferenceDataRepository;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing InternalStatus reference data.
 *
 * <p>
 * Provides CRUD operations for internal statuses.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class InternalStatusService {

    private final InternalStatusReferenceDataRepository repository;

    /**
     * Creates a new internal status.
     *
     * @param request the create request
     * @return the created internal status response
     * @throws DuplicateResourceException if an internal status with the same code already exists
     */
    public InternalStatusResponse create(CreateInternalStatusRequest request) {
        log.info("Creating new internal status with code: {}", request.code());

        if (repository.existsByCode(request.code())) {
            log.warn("Internal status with code already exists: {}", request.code());
            throw new DuplicateResourceException("exception.internal.status.code.already.exists", request.code());
        }

        InternalStatus entity = InternalStatusMapper.toEntity(request);
        InternalStatus saved = repository.save(entity);

        log.info("Internal status created with ID: {}", saved.getId());
        return InternalStatusMapper.toResponse(saved);
    }

    /**
     * Retrieves an internal status by ID.
     *
     * @param id the internal status ID
     * @return the internal status response
     * @throws ResourceNotFoundException if the internal status is not found
     */
    @Transactional(readOnly = true)
    public InternalStatusResponse getById(UUID id) {
        log.debug("Fetching internal status with ID: {}", id);

        InternalStatus entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Internal status not found with ID: {}", id);
            return new ResourceNotFoundException("exception.internal.status.not.found.by.id", id);
        });

        return InternalStatusMapper.toResponse(entity);
    }

    /**
     * Retrieves all internal statuses with pagination.
     *
     * @param pageable the pagination information
     * @return a page of internal status responses
     */
    @Transactional(readOnly = true)
    public Page<InternalStatusResponse> getAll(Pageable pageable) {
        log.debug("Fetching internal statuses with pagination: {}", pageable);
        return repository.findAll(pageable).map(InternalStatusMapper::toResponse);
    }

    /**
     * Retrieves all internal statuses with optional search filter and pagination.
     *
     * @param search optional search term for filtering statuses by code (case-insensitive)
     * @param pageable the pagination information
     * @return a page of internal status responses
     */
    @Transactional(readOnly = true)
    public Page<InternalStatusResponse> getAllFiltered(Optional<String> search, Pageable pageable) {
        log.debug("Fetching internal statuses with search: {} and pagination: {}", search.orElse(null), pageable);
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByCodeIgnoreCaseContaining(search.get(), pageable)
                    .map(InternalStatusMapper::toResponse);
        }
        return repository.findAll(pageable).map(InternalStatusMapper::toResponse);
    }

    /**
     * Updates an internal status.
     *
     * <p>
     * The default status for new raw materials (MP-706) behaves like a radio button: making this status the default
     * removes the flag from the previous default in the same transaction. The default must stay active, so making an
     * inactive status the default, or deactivating the default, is refused. Removing the flag ({@code false}) is
     * allowed; raw material creation is then refused until an administrator chooses another default.
     *
     * @param id the internal status ID
     * @param request the update request
     * @return the updated internal status response
     * @throws ResourceNotFoundException if the internal status is not found
     * @throws DuplicateResourceException if the new code already exists (other than current entity)
     * @throws BusinessRuleException if the result would be an inactive default status
     */
    public InternalStatusResponse update(UUID id, UpdateInternalStatusRequest request) {
        log.info("Updating internal status with ID: {}", id);

        InternalStatus entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Internal status not found with ID: {}", id);
            return new ResourceNotFoundException("exception.internal.status.not.found.by.id", id);
        });

        if (request.code().isPresent()) {
            String newCode = request.code().get();
            if (repository.existsByCodeAndIdNot(newCode, id)) {
                log.warn("Internal status with code already exists: {}", newCode);
                throw new DuplicateResourceException("exception.internal.status.code.already.exists", newCode);
            }
        }

        refuseInactiveDefault(entity, request);
        if (becomesDefault(entity, request)) {
            clearPreviousDefault(id);
        }

        InternalStatusMapper.updateEntity(request, entity);
        InternalStatus updated = repository.save(entity);

        log.info("Internal status updated with ID: {}", id);
        return InternalStatusMapper.toResponse(updated);
    }

    /**
     * Refuses an update whose result is an inactive default status, so the database CHECK
     * {@code internal_status_default_for_new_raw_material_check} never surfaces as a server error. Deactivating the
     * current default gets its own message, because the remedy differs: choose another default first.
     */
    private void refuseInactiveDefault(InternalStatus entity, UpdateInternalStatusRequest request) {
        boolean willBeActive = request.active().orElse(entity.getActive());
        boolean willBeDefault = request.defaultForNewRawMaterial().orElse(entity.getDefaultForNewRawMaterial());
        if (willBeActive || !willBeDefault) {
            return;
        }
        String code = request.code().orElse(entity.getCode());
        if (Boolean.TRUE.equals(entity.getDefaultForNewRawMaterial())) {
            log.warn("Refusing to deactivate internal status {}, the default for new raw materials", entity.getId());
            throw new BusinessRuleException("exception.internal.status.default.cannot.be.deactivated", code);
        }
        log.warn("Refusing to make inactive internal status {} the default for new raw materials", entity.getId());
        throw new BusinessRuleException("exception.internal.status.default.must.be.active", code);
    }

    private static boolean becomesDefault(InternalStatus entity, UpdateInternalStatusRequest request) {
        return request.defaultForNewRawMaterial().orElse(false)
                && !Boolean.TRUE.equals(entity.getDefaultForNewRawMaterial());
    }

    /**
     * Removes the default flag from the previous default status and FLUSHES before the new default is set. The partial
     * unique index {@code uq_internal_status_single_default} is checked row by row, so the old row must be cleared in
     * the database before the new row is written - a single flush could order the two updates either way.
     */
    private void clearPreviousDefault(UUID newDefaultId) {
        repository.findByDefaultForNewRawMaterialTrue().filter(previous -> !previous.getId().equals(newDefaultId))
                .ifPresent(previous -> {
                    log.info("Internal status {} is no longer the default for new raw materials", previous.getId());
                    previous.setDefaultForNewRawMaterial(false);
                    repository.saveAndFlush(previous);
                });
    }

    /**
     * Deletes an internal status by ID.
     *
     * @param id the internal status ID
     * @throws ResourceNotFoundException if the internal status is not found
     */
    public void delete(UUID id) {
        log.info("Deleting internal status with ID: {}", id);

        if (!repository.existsById(id)) {
            log.warn("Internal status not found with ID: {}", id);
            throw new ResourceNotFoundException("exception.internal.status.not.found.by.id", id);
        }

        repository.deleteById(id);
        log.info("Internal status deleted with ID: {}", id);
    }
}
