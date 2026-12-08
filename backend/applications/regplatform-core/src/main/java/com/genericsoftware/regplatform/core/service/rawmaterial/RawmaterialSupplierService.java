package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSupplier;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Supplier;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialSupplierRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSupplierResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialSupplierRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawmaterialSupplierMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSupplierRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SupplierReferenceDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing RawmaterialSupplier associations.
 *
 * <p>
 * Handles CRUD operations for raw material supplier relationships with validation and business logic. Enforces
 * one-to-one relationship: each raw material has at most one supplier.
 * </p>
 *
 * @since 3.1.1
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawmaterialSupplierService {

    private final RawmaterialSupplierRepository repository;
    private final SupplierReferenceDataRepository supplierRepository;

    /**
     * Creates a new raw material supplier association.
     *
     * @param request the create request DTO
     * @return the created raw material supplier response
     * @throws DuplicateResourceException if the raw material already has a supplier
     */
    public RawmaterialSupplierResponse create(CreateRawmaterialSupplierRequest request) {
        log.info("Creating new raw material supplier for rawmaterial ID: {} and supplier ID: {}",
                request.rawmaterialId(), request.supplierId());

        if (repository.existsByRawmaterialId(request.rawmaterialId())) {
            log.warn("Raw material already has a supplier: {}", request.rawmaterialId());
            throw new DuplicateResourceException("exception.rawmaterial.supplier.already.exists",
                    request.rawmaterialId());
        }

        // Fetch the Supplier entity to populate the relationship
        Supplier supplier = supplierRepository.findById(request.supplierId())
                .orElseThrow(() -> new ResourceNotFoundException("exception.supplier.not.found", request.supplierId()));

        RawmaterialSupplier entity = RawmaterialSupplierMapper.toEntity(request);
        entity.setSupplier(supplier);
        RawmaterialSupplier saved = repository.save(entity);

        log.info("Raw material supplier created with ID: {}", saved.getId());
        return RawmaterialSupplierMapper.toResponse(saved);
    }

    /**
     * Retrieves a raw material supplier by ID.
     *
     * @param id the raw material supplier ID
     * @return the raw material supplier response
     * @throws ResourceNotFoundException if the raw material supplier is not found
     */
    @Transactional(readOnly = true)
    public RawmaterialSupplierResponse getById(UUID id) {
        log.debug("Fetching raw material supplier with ID: {}", id);

        RawmaterialSupplier entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Raw material supplier not found with ID: {}", id);
            return new ResourceNotFoundException("exception.rawmaterial.supplier.not.found.by.id", id);
        });

        return RawmaterialSupplierMapper.toResponse(entity);
    }

    /**
     * Retrieves all raw material suppliers with pagination.
     *
     * @param pageable the pagination parameters
     * @return a page of raw material supplier responses
     */
    @Transactional(readOnly = true)
    public Page<RawmaterialSupplierResponse> getAll(Pageable pageable) {
        log.debug("Fetching raw material suppliers with pagination: {}", pageable);
        return repository.findAll(pageable).map(RawmaterialSupplierMapper::toResponse);
    }

    /**
     * Retrieves the supplier for a specific raw material.
     *
     * <p>
     * Since the relationship is one-to-one, this returns a single supplier or throws an exception if none is found.
     * </p>
     *
     * @param rawmaterialId the raw material ID
     * @return the raw material supplier response
     * @throws ResourceNotFoundException if no supplier is found for the raw material
     */
    @Transactional(readOnly = true)
    public RawmaterialSupplierResponse getByRawmaterialId(UUID rawmaterialId) {
        log.debug("Fetching raw material supplier for rawmaterial ID: {}", rawmaterialId);

        RawmaterialSupplier entity = repository.findByRawmaterialId(rawmaterialId).orElseThrow(() -> {
            log.warn("Raw material supplier not found for rawmaterial ID: {}", rawmaterialId);
            return new ResourceNotFoundException("exception.rawmaterial.supplier.not.found.by.rawmaterial.id",
                    rawmaterialId);
        });

        return RawmaterialSupplierMapper.toResponse(entity);
    }

    /**
     * Updates an existing raw material supplier association.
     *
     * @param id the raw material supplier ID
     * @param request the update request DTO
     * @return the updated raw material supplier response
     * @throws ResourceNotFoundException if the raw material supplier is not found
     */
    public RawmaterialSupplierResponse update(UUID id, UpdateRawmaterialSupplierRequest request) {
        log.info("Updating raw material supplier with ID: {}", id);

        RawmaterialSupplier entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Raw material supplier not found with ID: {}", id);
            return new ResourceNotFoundException("exception.rawmaterial.supplier.not.found.by.id", id);
        });

        RawmaterialSupplierMapper.updateEntity(request, entity);
        RawmaterialSupplier updated = repository.save(entity);

        log.info("Raw material supplier updated with ID: {}", id);
        return RawmaterialSupplierMapper.toResponse(updated);
    }

    /**
     * Deletes a raw material supplier association.
     *
     * @param id the raw material supplier ID
     * @throws ResourceNotFoundException if the raw material supplier is not found
     */
    public void delete(UUID id) {
        log.info("Deleting raw material supplier with ID: {}", id);

        if (!repository.existsById(id)) {
            log.warn("Raw material supplier not found with ID: {}", id);
            throw new ResourceNotFoundException("exception.rawmaterial.supplier.not.found.by.id", id);
        }

        repository.deleteById(id);
        log.info("Raw material supplier deleted with ID: {}", id);
    }
}
