package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.OriginType;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.OriginTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateOriginTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateOriginTypeRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.OriginTypeMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.OriginTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing origin types used in raw material classification.
 *
 * <p>
 * Provides business logic for CRUD operations and validation on origin type reference data. Ensures data integrity and
 * consistency across the system.
 *
 * @since 4.2.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class OriginTypeService {

    private final OriginTypeRepository repository;

    /**
     * Creates a new origin type.
     *
     * @param request the creation request containing origin type details
     * @return the created origin type
     * @throws DuplicateResourceException if an origin type with the same name already exists
     */
    public OriginTypeResponse create(CreateOriginTypeRequest request) {
        log.debug("Creating new origin type: {}", request.name());

        if (repository.existsByNameIgnoreCase(request.name())) {
            log.warn("Origin type creation failed: duplicate name '{}'", request.name());
            throw new DuplicateResourceException("exception.duplicate.origin.type.name", request.name());
        }

        OriginType entity = OriginTypeMapper.toEntity(request);
        OriginType saved = repository.save(entity);

        log.info("Origin type created with ID: {}", saved.getId());
        return OriginTypeMapper.toResponse(saved);
    }

    /**
     * Retrieves an origin type by its ID.
     *
     * @param id the origin type ID
     * @return the origin type response
     * @throws ResourceNotFoundException if the origin type is not found
     */
    @Transactional(readOnly = true)
    public OriginTypeResponse findById(UUID id) {
        log.debug("Finding origin type by ID: {}", id);
        OriginType entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Origin type not found with ID: {}", id);
            return new ResourceNotFoundException("exception.origin.type.not.found.by.id", id);
        });
        return OriginTypeMapper.toResponse(entity);
    }

    /**
     * Retrieves all origin types with pagination.
     *
     * @param pageable the pagination information
     * @return a page of origin type responses
     */
    @Transactional(readOnly = true)
    public Page<OriginTypeResponse> findAll(Pageable pageable) {
        log.debug("Finding all origin types with pageable: {}", pageable);
        return repository.findAll(pageable).map(OriginTypeMapper::toResponse);
    }

    /**
     * Updates an existing origin type.
     *
     * @param id the origin type ID
     * @param request the update request containing optional fields
     * @return the updated origin type
     * @throws ResourceNotFoundException if the origin type is not found
     * @throws DuplicateResourceException if the new name already exists
     */
    public OriginTypeResponse update(UUID id, UpdateOriginTypeRequest request) {
        log.debug("Updating origin type with ID: {}", id);

        OriginType entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Origin type not found with ID: {}", id);
            return new ResourceNotFoundException("exception.origin.type.not.found.by.id", id);
        });

        // Check for duplicate name if updating
        request.name().ifPresent(newName -> {
            if (repository.existsByNameIgnoreCaseAndIdNot(newName, id)) {
                log.warn("Origin type update failed: duplicate name '{}' (excluding ID: {})", newName, id);
                throw new DuplicateResourceException("exception.duplicate.origin.type.name", newName);
            }
        });

        OriginTypeMapper.updateEntity(entity, request);
        OriginType updated = repository.save(entity);

        log.info("Origin type updated with ID: {}", updated.getId());
        return OriginTypeMapper.toResponse(updated);
    }

    /**
     * Deletes an origin type.
     *
     * @param id the origin type ID
     * @throws ResourceNotFoundException if the origin type is not found
     */
    public void delete(UUID id) {
        log.debug("Deleting origin type with ID: {}", id);

        OriginType entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Origin type not found with ID: {}", id);
            return new ResourceNotFoundException("exception.origin.type.not.found.by.id", id);
        });

        repository.delete(entity);
        log.info("Origin type deleted with ID: {}", id);
    }
}
