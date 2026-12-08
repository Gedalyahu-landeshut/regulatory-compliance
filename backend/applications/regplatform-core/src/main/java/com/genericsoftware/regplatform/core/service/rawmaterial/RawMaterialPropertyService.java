package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialProperty;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialPropertyId;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialPropertyRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialPropertyResponse;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawMaterialPropertyMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialPropertyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for managing raw material property assignments.
 *
 * <p>
 * Handles CRUD operations for raw material properties, including validation of raw material and property definition
 * references.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawMaterialPropertyService {

    private final RawMaterialPropertyRepository repository;
    private final RawMaterialService rawMaterialService;
    private final RawMaterialPropertyDefinitionService propertyDefinitionService;

    /**
     * Creates a new property assignment for a raw material.
     *
     * <p>
     * Validates that both the raw material and property definition exist, and ensures the assignment is unique. The
     * assignment is identified by the composite key (rawMaterialId, propertyDefinitionId).
     *
     * <p>
     * Example:
     * 
     * <pre>
     * var request = new CreateRawMaterialPropertyRequest(UUID.fromString("550e8400-e29b-41d4-a716-446655440000"),
     *         UUID.fromString("550e8400-e29b-41d4-a716-446655440001"));
     * RawMaterialPropertyResponse response = service.create(request);
     * </pre>
     *
     * @param request the creation request
     * @return the created property assignment response
     * @throws ResourceNotFoundException if raw material or property definition not found
     * @throws DuplicateResourceException if the assignment already exists
     * @since 1.0
     */
    public RawMaterialPropertyResponse create(CreateRawMaterialPropertyRequest request) {
        log.info("Creating property assignment for raw material: {}, property definition: {}", request.rawMaterialId(),
                request.propertyDefinitionId());

        // Validate that raw material exists
        rawMaterialService.findById(request.rawMaterialId());

        // Validate that property definition exists
        propertyDefinitionService.findById(request.propertyDefinitionId());

        // Check for duplicate assignment
        if (repository.existsByRawMaterialIdAndPropertyId(request.rawMaterialId(), request.propertyDefinitionId())) {
            log.warn("Duplicate property assignment: raw material={}, property definition={}", request.rawMaterialId(),
                    request.propertyDefinitionId());
            throw new DuplicateResourceException("exception.property.assignment.duplicate", request.rawMaterialId(),
                    request.propertyDefinitionId());
        }

        RawMaterialProperty entity = RawMaterialPropertyMapper.toEntity(request);
        RawMaterialProperty saved = repository.save(entity);

        log.debug("Property assignment created: {}", saved.getId());
        return RawMaterialPropertyMapper.toResponse(saved);
    }

    /**
     * Retrieves a property assignment by its composite key.
     *
     * @param rawMaterialId the raw material ID (part of composite key)
     * @param propertyDefinitionId the property definition ID (part of composite key)
     * @return the property assignment response
     * @throws ResourceNotFoundException if not found
     * @since 1.0
     */
    @Transactional(readOnly = true)
    public RawMaterialPropertyResponse findById(UUID rawMaterialId, UUID propertyDefinitionId) {
        RawMaterialPropertyId id = RawMaterialPropertyId.builder().rawMaterialId(rawMaterialId)
                .rawMaterialPropertyDefinitionId(propertyDefinitionId).build();

        return repository.findById(id).map(RawMaterialPropertyMapper::toResponse).orElseThrow(() -> {
            log.warn("Property assignment not found: {}", id);
            return new ResourceNotFoundException("exception.property.assignment.not.found", rawMaterialId,
                    propertyDefinitionId);
        });
    }

    /**
     * Retrieves all property assignments for a specific raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return list of property assignments
     * @since 1.0
     */
    @Transactional(readOnly = true)
    public List<RawMaterialPropertyResponse> findByRawMaterialId(UUID rawMaterialId) {
        log.debug("Finding properties for raw material: {}", rawMaterialId);

        // Validate that raw material exists
        rawMaterialService.findById(rawMaterialId);

        return RawMaterialPropertyMapper.toResponseList(repository.findByRawMaterialId(rawMaterialId));
    }

    /**
     * Retrieves all raw materials that have a specific property.
     *
     * @param propertyId the property definition ID
     * @return list of property assignments
     * @since 1.0
     */
    @Transactional(readOnly = true)
    public List<RawMaterialPropertyResponse> findByPropertyId(UUID propertyId) {
        log.debug("Finding raw materials with property: {}", propertyId);

        // Validate that property definition exists
        propertyDefinitionService.findById(propertyId);

        return RawMaterialPropertyMapper.toResponseList(repository.findByPropertyId(propertyId));
    }

    /**
     * Deletes a property assignment by its composite key.
     *
     * @param rawMaterialId the raw material ID (part of composite key)
     * @param propertyDefinitionId the property definition ID (part of composite key)
     * @throws ResourceNotFoundException if not found
     * @since 1.0
     */
    public void delete(UUID rawMaterialId, UUID propertyDefinitionId) {
        log.info("Deleting property assignment for raw material: {}, property definition: {}", rawMaterialId,
                propertyDefinitionId);

        RawMaterialPropertyId id = RawMaterialPropertyId.builder().rawMaterialId(rawMaterialId)
                .rawMaterialPropertyDefinitionId(propertyDefinitionId).build();

        if (!repository.existsById(id)) {
            log.warn("Property assignment not found for deletion: {}", id);
            throw new ResourceNotFoundException("exception.property.assignment.not.found", rawMaterialId,
                    propertyDefinitionId);
        }
        repository.deleteById(id);
    }

    /**
     * Deletes all property assignments for a specific raw material.
     *
     * @param rawMaterialId the raw material ID
     * @since 1.0
     */
    public void deleteByRawMaterialId(UUID rawMaterialId) {
        log.info("Deleting all properties for raw material: {}", rawMaterialId);
        repository.deleteByRawMaterialId(rawMaterialId);
    }

    /**
     * Deletes all property assignments for a specific property definition.
     *
     * @param propertyId the property definition ID
     * @since 1.0
     */
    public void deleteByPropertyId(UUID propertyId) {
        log.info("Deleting all raw materials with property: {}", propertyId);
        repository.deleteByPropertyId(propertyId);
    }
}
