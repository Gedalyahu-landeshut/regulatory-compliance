package com.genericsoftware.regplatform.core.service.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFunctionInventory;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceFunctionInventoryRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceFunctionInventoryResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceFunctionInventoryRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.substance.SubstanceFunctionInventoryMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceFunctionInventoryRepository;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing SubstanceFunctionInventory entities.
 *
 * <p>
 * Provides CRUD operations for substance function inventories (official regulatory inventories) with proper validation
 * and exception handling.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SubstanceFunctionInventoryService {

    private final SubstanceFunctionInventoryRepository repository;

    /**
     * Creates a new substance function inventory.
     *
     * @param request the create request
     * @return the created substance function inventory response
     * @throws DuplicateResourceException if a substance function inventory with the same name already exists
     */
    public SubstanceFunctionInventoryResponse create(CreateSubstanceFunctionInventoryRequest request) {
        log.info("Creating new substance function inventory with name: {}", request.name());

        if (repository.existsByName(request.name())) {
            log.warn("Substance function inventory with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.substance.function.inventory.name.already.exists",
                    request.name());
        }

        SubstanceFunctionInventory entity = SubstanceFunctionInventoryMapper.toEntity(request);
        SubstanceFunctionInventory saved = repository.save(entity);

        log.info("Substance function inventory created with ID: {}", saved.getId());
        return SubstanceFunctionInventoryMapper.toResponse(saved);
    }

    /**
     * Retrieves a substance function inventory by ID.
     *
     * @param id the substance function inventory ID
     * @return the substance function inventory response
     * @throws ResourceNotFoundException if the substance function inventory is not found
     */
    @Transactional(readOnly = true)
    public SubstanceFunctionInventoryResponse getById(UUID id) {
        log.debug("Fetching substance function inventory with ID: {}", id);

        SubstanceFunctionInventory entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Substance function inventory not found with ID: {}", id);
            return new ResourceNotFoundException("exception.substance.function.inventory.not.found.by.id", id);
        });

        return SubstanceFunctionInventoryMapper.toResponse(entity);
    }

    /**
     * Retrieves all substance function inventories with pagination.
     *
     * @param pageable the pagination information
     * @return a page of substance function inventory responses
     */
    @Transactional(readOnly = true)
    public Page<SubstanceFunctionInventoryResponse> getAll(Pageable pageable) {
        log.debug("Fetching substance function inventories with pagination: {}", pageable);
        return repository.findAll(pageable).map(SubstanceFunctionInventoryMapper::toResponse);
    }

    /**
     * Retrieves all substance function inventories with optional search filter and pagination.
     *
     * @param search optional search term for filtering inventories by name (case-insensitive)
     * @param pageable the pagination information
     * @return a page of substance function inventory responses
     */
    @Transactional(readOnly = true)
    public Page<SubstanceFunctionInventoryResponse> getAllFiltered(Optional<String> search, Pageable pageable) {
        log.debug("Fetching substance function inventories with search: {} and pagination: {}", search.orElse(null),
                pageable);
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByNameIgnoreCaseContaining(search.get(), pageable)
                    .map(SubstanceFunctionInventoryMapper::toResponse);
        }
        return repository.findAll(pageable).map(SubstanceFunctionInventoryMapper::toResponse);
    }

    /**
     * Updates a substance function inventory.
     *
     * @param id the substance function inventory ID
     * @param request the update request
     * @return the updated substance function inventory response
     * @throws ResourceNotFoundException if the substance function inventory is not found
     */
    public SubstanceFunctionInventoryResponse update(UUID id, UpdateSubstanceFunctionInventoryRequest request) {
        log.info("Updating substance function inventory with ID: {}", id);

        SubstanceFunctionInventory entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Substance function inventory not found with ID: {}", id);
            return new ResourceNotFoundException("exception.substance.function.inventory.not.found.by.id", id);
        });

        SubstanceFunctionInventoryMapper.updateEntity(request, entity);
        SubstanceFunctionInventory updated = repository.save(entity);

        log.info("Substance function inventory updated with ID: {}", id);
        return SubstanceFunctionInventoryMapper.toResponse(updated);
    }

    /**
     * Deletes a substance function inventory.
     *
     * @param id the substance function inventory ID
     * @throws ResourceNotFoundException if the substance function inventory is not found
     */
    public void delete(UUID id) {
        log.info("Deleting substance function inventory with ID: {}", id);

        if (!repository.existsById(id)) {
            log.warn("Substance function inventory not found with ID: {}", id);
            throw new ResourceNotFoundException("exception.substance.function.inventory.not.found.by.id", id);
        }

        repository.deleteById(id);
        log.info("Substance function inventory deleted with ID: {}", id);
    }
}
