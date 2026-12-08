package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialPropertyDefinition;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialPropertyDefinitionRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialPropertyDefinitionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialPropertyDefinitionRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawMaterialPropertyDefinitionMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialPropertyDefinitionRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing RawMaterialPropertyDefinition entities.
 *
 * <p>
 * Provides business logic for creating, reading, updating, and deleting property definitions. Ensures data integrity
 * through validation and handles all domain-specific exceptions.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
public class RawMaterialPropertyDefinitionService {
    private static final Logger logger = LoggerFactory.getLogger(RawMaterialPropertyDefinitionService.class);

    private final RawMaterialPropertyDefinitionRepository repository;

    /**
     * Creates a new RawMaterialPropertyDefinition.
     *
     * <p>
     * Validates that the name is unique before persisting.
     *
     * @param request the creation request containing the property definition name
     * @return the created property definition response with audit fields
     * @throws DuplicateResourceException if a property definition with this name already exists
     */
    public RawMaterialPropertyDefinitionResponse create(CreateRawMaterialPropertyDefinitionRequest request) {
        logger.info("Creating property definition with name: {}", request.name());

        if (repository.existsByName(request.name())) {
            logger.warn("Duplicate property definition name: {}", request.name());
            throw new DuplicateResourceException("exception.property.definition.duplicate.name", request.name());
        }

        RawMaterialPropertyDefinition entity = RawMaterialPropertyDefinitionMapper.toEntity(request);
        RawMaterialPropertyDefinition saved = repository.save(entity);

        logger.debug("Property definition created: {}", saved.getId());
        return RawMaterialPropertyDefinitionMapper.toResponse(saved);
    }

    /**
     * Retrieves a RawMaterialPropertyDefinition by ID.
     *
     * @param id the property definition ID
     * @return the property definition response
     * @throws ResourceNotFoundException if the property definition is not found
     */
    @Transactional(readOnly = true)
    public RawMaterialPropertyDefinitionResponse findById(UUID id) {
        logger.debug("Retrieving property definition with ID: {}", id);
        return repository.findById(id).map(RawMaterialPropertyDefinitionMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("exception.property.definition.not.found", id));
    }

    /**
     * Retrieves all RawMaterialPropertyDefinitions with pagination.
     *
     * @param pageable the pagination parameters
     * @return a page of property definition responses
     */
    @Transactional(readOnly = true)
    public Page<RawMaterialPropertyDefinitionResponse> findAll(Pageable pageable) {
        logger.debug("Retrieving property definitions with pagination: {}", pageable);
        return repository.findAll(pageable).map(RawMaterialPropertyDefinitionMapper::toResponse);
    }

    /**
     * Retrieves all property definitions with optional search filter and pagination.
     *
     * @param search optional search term for filtering definitions by name (case-insensitive)
     * @param pageable the pagination information
     * @return a page of property definition responses
     */
    @Transactional(readOnly = true)
    public Page<RawMaterialPropertyDefinitionResponse> findAllPropertyDefinitionsFiltered(Optional<String> search,
            Pageable pageable) {
        logger.debug("Retrieving property definitions with search: {} and pagination: {}", search.orElse(null),
                pageable);
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByNameIgnoreCaseContaining(search.get(), pageable)
                    .map(RawMaterialPropertyDefinitionMapper::toResponse);
        }
        return repository.findAll(pageable).map(RawMaterialPropertyDefinitionMapper::toResponse);
    }

    /**
     * Updates an existing RawMaterialPropertyDefinition.
     *
     * <p>
     * Only fields provided in the request are updated. Validates name uniqueness if a new name is provided.
     *
     * @param id the property definition ID to update
     * @param request the update request
     * @return the updated property definition response
     * @throws ResourceNotFoundException if the property definition is not found
     * @throws DuplicateResourceException if the new name already exists for another property definition
     */
    public RawMaterialPropertyDefinitionResponse update(UUID id, UpdateRawMaterialPropertyDefinitionRequest request) {
        logger.info("Updating property definition with ID: {}", id);

        RawMaterialPropertyDefinition entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.property.definition.not.found", id));

        if (request.name().isPresent()) {
            String newName = request.name().get();
            if (repository.existsByNameAndIdNot(newName, id)) {
                logger.warn("Duplicate name for update: {}", newName);
                throw new DuplicateResourceException("exception.property.definition.duplicate.name", newName);
            }
        }

        RawMaterialPropertyDefinition updated = RawMaterialPropertyDefinitionMapper.updateEntity(entity, request);
        RawMaterialPropertyDefinition saved = repository.saveAndFlush(updated);

        logger.debug("Property definition updated: {}", saved.getId());
        return RawMaterialPropertyDefinitionMapper.toResponse(saved);
    }

    /**
     * Deletes a RawMaterialPropertyDefinition by ID.
     *
     * @param id the property definition ID to delete
     * @throws ResourceNotFoundException if the property definition is not found
     */
    public void delete(UUID id) {
        logger.info("Deleting property definition with ID: {}", id);

        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("exception.property.definition.not.found", id);
        }

        repository.deleteById(id);
        logger.debug("Property definition deleted: {}", id);
    }
}
