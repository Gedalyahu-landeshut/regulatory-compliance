package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialManufacturer;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialManufacturerRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialManufacturerResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialManufacturerRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawmaterialManufacturerMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialManufacturerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing RawmaterialManufacturer associations.
 *
 * <p>
 * Handles CRUD operations for raw material manufacturer relationships with validation and business logic. Enforces
 * one-to-one relationship: each raw material has at most one manufacturer.
 * </p>
 *
 * @since 3.1.1
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawmaterialManufacturerService {

    private final RawmaterialManufacturerRepository repository;

    /**
     * Creates a new raw material manufacturer association.
     *
     * @param request the create request DTO
     * @return the created raw material manufacturer response
     * @throws DuplicateResourceException if the raw material already has a manufacturer
     */
    public RawmaterialManufacturerResponse create(CreateRawmaterialManufacturerRequest request) {
        log.info("Creating manufacturer for raw material: {}", request.rawmaterialId());

        if (repository.existsByRawmaterialId(request.rawmaterialId())) {
            log.warn("Raw material already has a manufacturer: {}", request.rawmaterialId());
            throw new DuplicateResourceException("exception.rawmaterial.manufacturer.already.exists",
                    request.rawmaterialId());
        }

        RawmaterialManufacturer entity = RawmaterialManufacturerMapper.toEntity(request);
        RawmaterialManufacturer saved = repository.save(entity);

        log.info("Raw material manufacturer created with ID: {}", saved.getId());
        return RawmaterialManufacturerMapper.toResponse(saved);
    }

    /**
     * Retrieves the manufacturer for a specific raw material.
     *
     * <p>
     * Since the relationship is one-to-one, this returns a single manufacturer or throws an exception if none is found.
     * </p>
     *
     * @param rawmaterialId the raw material ID
     * @return the raw material manufacturer response
     * @throws ResourceNotFoundException if no manufacturer is found for the raw material
     */
    @Transactional(readOnly = true)
    public RawmaterialManufacturerResponse getByRawmaterialId(UUID rawmaterialId) {
        log.debug("Fetching raw material manufacturer for rawmaterial ID: {}", rawmaterialId);

        RawmaterialManufacturer entity = repository.findByRawmaterialId(rawmaterialId).orElseThrow(() -> {
            log.warn("Raw material manufacturer not found for rawmaterial ID: {}", rawmaterialId);
            return new ResourceNotFoundException("exception.rawmaterial.manufacturer.not.found", rawmaterialId);
        });

        return RawmaterialManufacturerMapper.toResponse(entity);
    }

    /**
     * Updates an existing raw material manufacturer association.
     *
     * @param rawmaterialId the raw material ID
     * @param request the update request DTO
     * @return the updated raw material manufacturer response
     * @throws ResourceNotFoundException if no manufacturer is found for the raw material
     */
    public RawmaterialManufacturerResponse update(UUID rawmaterialId, UpdateRawmaterialManufacturerRequest request) {
        log.info("Updating raw material manufacturer for rawmaterial ID: {}", rawmaterialId);

        RawmaterialManufacturer entity = repository.findByRawmaterialId(rawmaterialId).orElseThrow(() -> {
            log.warn("Raw material manufacturer not found for rawmaterial ID: {}", rawmaterialId);
            return new ResourceNotFoundException("exception.rawmaterial.manufacturer.not.found", rawmaterialId);
        });

        RawmaterialManufacturerMapper.updateEntity(request, entity);
        RawmaterialManufacturer updated = repository.save(entity);

        log.info("Raw material manufacturer updated for rawmaterial ID: {}", rawmaterialId);
        return RawmaterialManufacturerMapper.toResponse(updated);
    }

    /**
     * Deletes a raw material manufacturer association.
     *
     * @param rawmaterialId the raw material ID
     * @throws ResourceNotFoundException if no manufacturer is found for the raw material
     */
    public void delete(UUID rawmaterialId) {
        log.info("Deleting manufacturer for raw material: {}", rawmaterialId);

        RawmaterialManufacturer entity = repository.findByRawmaterialId(rawmaterialId).orElseThrow(() -> {
            log.warn("Raw material manufacturer not found for rawmaterial ID: {}", rawmaterialId);
            return new ResourceNotFoundException("exception.rawmaterial.manufacturer.not.found", rawmaterialId);
        });

        repository.delete(entity);
        log.info("Deleted manufacturer for raw material: {}", rawmaterialId);
    }
}
