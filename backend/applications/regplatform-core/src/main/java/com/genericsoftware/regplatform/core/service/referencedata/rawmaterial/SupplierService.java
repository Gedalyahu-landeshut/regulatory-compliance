package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Supplier;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateSupplierRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.SupplierResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateSupplierRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.SupplierMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SupplierReferenceDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing Supplier reference data.
 *
 * <p>
 * Handles CRUD operations for suppliers with validation and business logic.
 * </p>
 *
 * @since 3.1.1
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SupplierService {

    private final SupplierReferenceDataRepository repository;

    /**
     * Creates a new supplier.
     *
     * @param request the create request DTO
     * @return the created supplier response
     * @throws DuplicateResourceException if a supplier with the same code already exists
     */
    public SupplierResponse create(CreateSupplierRequest request) {
        log.info("Creating new supplier with code: {}", request.code());

        if (repository.existsByCode(request.code())) {
            log.warn("Supplier with code already exists: {}", request.code());
            throw new DuplicateResourceException("exception.supplier.code.already.exists", request.code());
        }

        Supplier entity = SupplierMapper.toEntity(request);
        Supplier saved = repository.save(entity);

        log.info("Supplier created with ID: {}", saved.getId());
        return SupplierMapper.toResponse(saved);
    }

    /**
     * Retrieves a supplier by ID.
     *
     * @param id the supplier ID
     * @return the supplier response
     * @throws ResourceNotFoundException if the supplier is not found
     */
    @Transactional(readOnly = true)
    public SupplierResponse getById(UUID id) {
        log.debug("Fetching supplier with ID: {}", id);

        Supplier entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Supplier not found with ID: {}", id);
            return new ResourceNotFoundException("exception.supplier.not.found.by.id", id);
        });

        return SupplierMapper.toResponse(entity);
    }

    /**
     * Retrieves all suppliers with pagination.
     *
     * @param pageable the pagination parameters
     * @return a page of supplier responses
     */
    @Transactional(readOnly = true)
    public Page<SupplierResponse> getAll(Pageable pageable) {
        log.debug("Fetching suppliers with pagination: {}", pageable);
        return repository.findAll(pageable).map(SupplierMapper::toResponse);
    }

    /**
     * Updates an existing supplier.
     *
     * @param id the supplier ID
     * @param request the update request DTO
     * @return the updated supplier response
     * @throws ResourceNotFoundException if the supplier is not found
     * @throws DuplicateResourceException if the new code already exists for a different supplier
     */
    public SupplierResponse update(UUID id, UpdateSupplierRequest request) {
        log.info("Updating supplier with ID: {}", id);

        Supplier entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Supplier not found with ID: {}", id);
            return new ResourceNotFoundException("exception.supplier.not.found.by.id", id);
        });

        if (request.code().isPresent()) {
            String newCode = request.code().get();
            if (repository.existsByCodeAndIdNot(newCode, id)) {
                log.warn("Supplier with code already exists: {}", newCode);
                throw new DuplicateResourceException("exception.supplier.code.already.exists", newCode);
            }
        }

        SupplierMapper.updateEntity(request, entity);
        Supplier updated = repository.save(entity);

        log.info("Supplier updated with ID: {}", id);
        return SupplierMapper.toResponse(updated);
    }

    /**
     * Deletes a supplier by ID.
     *
     * @param id the supplier ID
     * @throws ResourceNotFoundException if the supplier is not found
     */
    public void delete(UUID id) {
        log.info("Deleting supplier with ID: {}", id);

        if (!repository.existsById(id)) {
            log.warn("Supplier not found with ID: {}", id);
            throw new ResourceNotFoundException("exception.supplier.not.found.by.id", id);
        }

        repository.deleteById(id);
        log.info("Supplier deleted with ID: {}", id);
    }
}
