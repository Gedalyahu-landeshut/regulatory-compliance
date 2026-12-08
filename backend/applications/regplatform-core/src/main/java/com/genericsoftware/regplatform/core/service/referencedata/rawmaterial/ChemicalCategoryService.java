package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ChemicalCategory;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.ChemicalCategoryResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateChemicalCategoryRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateChemicalCategoryRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.ChemicalCategoryMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.ChemicalCategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing chemical categories used in raw material class.
 *
 * <p>
 * Provides business logic for CRUD operations and validation on chemical category reference data. Ensures data
 * integrity and consistency across the system.
 *
 * @since 4.1.1
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ChemicalCategoryService {

    private final ChemicalCategoryRepository repository;

    /**
     * Creates a new chemical category.
     *
     * @param request the creation request containing category details
     * @return the created category
     * @throws DuplicateResourceException if a category with the same name already exists
     */
    public ChemicalCategoryResponse create(CreateChemicalCategoryRequest request) {
        log.debug("Creating new chemical category: {}", request.name());

        if (repository.existsByNameIgnoreCase(request.name())) {
            log.warn("Chemical category creation failed: duplicate name '{}'", request.name());
            throw new DuplicateResourceException("exception.duplicate.chemical.category.name", request.name());
        }

        ChemicalCategory entity = ChemicalCategoryMapper.toEntity(request);
        ChemicalCategory saved = repository.save(entity);

        log.info("Chemical category created with ID: {}", saved.getId());
        return ChemicalCategoryMapper.toResponse(saved);
    }

    /**
     * Retrieves a chemical category by its ID.
     *
     * @param id the category ID
     * @return the category response
     * @throws ResourceNotFoundException if the category is not found
     */
    @Transactional(readOnly = true)
    public ChemicalCategoryResponse findById(UUID id) {
        log.debug("Finding chemical category by ID: {}", id);
        ChemicalCategory entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Chemical category not found with ID: {}", id);
            return new ResourceNotFoundException("exception.chemical.category.not.found.by.id", id);
        });
        return ChemicalCategoryMapper.toResponse(entity);
    }

    /**
     * Retrieves all chemical categories with pagination.
     *
     * @param pageable the pagination information
     * @return a page of category responses
     */
    @Transactional(readOnly = true)
    public Page<ChemicalCategoryResponse> findAll(Pageable pageable) {
        log.debug("Finding all chemical categories with pageable: {}", pageable);
        return repository.findAll(pageable).map(ChemicalCategoryMapper::toResponse);
    }

    /**
     * Updates an existing chemical category.
     *
     * @param id the category ID
     * @param request the update request containing optional fields
     * @return the updated category
     * @throws ResourceNotFoundException if the category is not found
     * @throws DuplicateResourceException if the new name already exists
     */
    public ChemicalCategoryResponse update(UUID id, UpdateChemicalCategoryRequest request) {
        log.debug("Updating chemical category with ID: {}", id);

        ChemicalCategory entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Chemical category not found with ID: {}", id);
            return new ResourceNotFoundException("exception.chemical.category.not.found.by.id", id);
        });

        // Check for duplicate name if updating
        request.name().ifPresent(newName -> {
            if (repository.existsByNameIgnoreCaseAndIdNot(newName, id)) {
                log.warn("Chemical category update failed: duplicate name '{}' (excluding ID: {})", newName, id);
                throw new DuplicateResourceException("exception.duplicate.chemical.category.name", newName);
            }
        });

        ChemicalCategoryMapper.updateEntity(entity, request);
        ChemicalCategory updated = repository.save(entity);

        log.info("Chemical category updated with ID: {}", updated.getId());
        return ChemicalCategoryMapper.toResponse(updated);
    }

    /**
     * Deletes a chemical category.
     *
     * @param id the category ID
     * @throws ResourceNotFoundException if the category is not found
     */
    public void delete(UUID id) {
        log.debug("Deleting chemical category with ID: {}", id);

        ChemicalCategory entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Chemical category not found with ID: {}", id);
            return new ResourceNotFoundException("exception.chemical.category.not.found.by.id", id);
        });

        repository.delete(entity);
        log.info("Chemical category deleted with ID: {}", id);
    }
}
