package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.PackagingType;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreatePackagingTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.PackagingTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdatePackagingTypeRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.PackagingTypeMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.PackagingTypeRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing {@link PackagingType} reference data.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PackagingTypeService {

    private final PackagingTypeRepository repository;

    /**
     * Creates a new packaging type.
     *
     * @param request the create request
     * @return the created response
     * @throws DuplicateResourceException if the code already exists
     */
    public PackagingTypeResponse create(CreatePackagingTypeRequest request) {
        log.info("Creating packaging type with code: {}", request.code());
        if (repository.existsByCode(request.code())) {
            throw new DuplicateResourceException("exception.packagingtype.duplicate.code", request.code());
        }
        PackagingType saved = repository.save(PackagingTypeMapper.toEntity(request));
        log.info("Packaging type created: {}", saved.getId());
        return PackagingTypeMapper.toResponse(saved);
    }

    /**
     * Retrieves a packaging type by its ID.
     *
     * @param id the packaging type ID
     * @return the response
     * @throws ResourceNotFoundException if not found
     */
    @Transactional(readOnly = true)
    public PackagingTypeResponse findById(UUID id) {
        return PackagingTypeMapper.toResponse(getEntityOrThrow(id));
    }

    /**
     * Retrieves all packaging types with optional search and pagination.
     *
     * @param search optional search term (filters code and label, case-insensitive)
     * @param pageable the pagination parameters
     * @return a page of packaging type responses
     */
    @Transactional(readOnly = true)
    public Page<PackagingTypeResponse> findAll(Optional<String> search, Pageable pageable) {
        if (search.isPresent() && !search.get().isBlank()) {
            String term = search.get();
            return repository.findByCodeContainingIgnoreCaseOrLabelContainingIgnoreCase(term, term, pageable)
                    .map(PackagingTypeMapper::toResponse);
        }
        return repository.findAll(pageable).map(PackagingTypeMapper::toResponse);
    }

    /**
     * Retrieves all active packaging types ordered by label (for dropdowns).
     *
     * @return list of active packaging type responses
     */
    @Transactional(readOnly = true)
    public List<PackagingTypeResponse> findAllActive() {
        return PackagingTypeMapper.toResponseList(repository.findAllByActiveTrueOrderByLabelAsc());
    }

    /**
     * Updates a packaging type.
     *
     * @param id the packaging type ID
     * @param request the update request
     * @return the updated response
     * @throws ResourceNotFoundException if not found
     * @throws DuplicateResourceException if the new code conflicts with another entry
     */
    public PackagingTypeResponse update(UUID id, UpdatePackagingTypeRequest request) {
        log.info("Updating packaging type: {}", id);
        PackagingType entity = getEntityOrThrow(id);

        request.code().ifPresent(code -> {
            if (repository.existsByCodeAndIdNot(code, id)) {
                throw new DuplicateResourceException("exception.packagingtype.duplicate.code", code);
            }
        });

        PackagingTypeMapper.updateEntity(request, entity);
        PackagingType updated = repository.save(entity);
        log.info("Packaging type updated: {}", id);
        return PackagingTypeMapper.toResponse(updated);
    }

    /**
     * Deletes a packaging type by ID.
     *
     * @param id the packaging type ID
     * @throws ResourceNotFoundException if not found
     */
    public void delete(UUID id) {
        log.info("Deleting packaging type: {}", id);
        getEntityOrThrow(id);
        repository.deleteById(id);
        log.info("Packaging type deleted: {}", id);
    }

    // -------------------------------------------------------------------------
    // Package-visible helper used by PriceBracketService
    // -------------------------------------------------------------------------

    /**
     * Loads a {@link PackagingType} entity by ID, throwing if not found or inactive.
     *
     * @param id the packaging type ID
     * @return the entity
     */
    public PackagingType getEntityOrThrow(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.packagingtype.not.found.by.id", id));
    }
}
