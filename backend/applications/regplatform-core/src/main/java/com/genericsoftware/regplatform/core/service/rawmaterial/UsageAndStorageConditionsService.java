package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.UsageAndStorageConditions;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.CarbonFootprintUnit;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateUsageAndStorageConditionsRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateUsageAndStorageConditionsRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UsageAndStorageConditionsResponse;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.UsageAndStorageConditionsMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.UsageAndStorageConditionsRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.CarbonFootprintUnitRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing usage and storage conditions for raw materials.
 *
 * <p>
 * Handles CRUD operations for usage and storage conditions including validation of raw material existence and carbon
 * footprint unit references.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UsageAndStorageConditionsService {
    private static final Logger logger = LoggerFactory.getLogger(UsageAndStorageConditionsService.class);

    private final UsageAndStorageConditionsRepository repository;
    private final CarbonFootprintUnitRepository carbonFootprintUnitRepository;
    private final RawMaterialRepository rawMaterialRepository;

    /**
     * Creates usage and storage conditions for a raw material.
     *
     * @param rawMaterialId the ID of the raw material
     * @param request the creation request
     * @return the created conditions response
     * @throws ResourceNotFoundException if raw material not found
     * @throws DuplicateResourceException if conditions already exist for this raw material
     */
    public UsageAndStorageConditionsResponse create(UUID rawMaterialId,
            CreateUsageAndStorageConditionsRequest request) {
        logger.info("Creating usage and storage conditions for raw material: {}", rawMaterialId);

        // Validate raw material exists
        if (!rawMaterialRepository.existsById(rawMaterialId)) {
            throw new ResourceNotFoundException("exception.rawmaterial.not.found.by.id", rawMaterialId);
        }

        // Check if conditions already exist
        if (repository.existsByRawMaterialId(rawMaterialId)) {
            logger.warn("Usage and storage conditions already exist for raw material: {}", rawMaterialId);
            throw new DuplicateResourceException("exception.usage.storage.conditions.duplicate", rawMaterialId);
        }

        UsageAndStorageConditions entity = UsageAndStorageConditionsMapper.toEntity(rawMaterialId, request);

        // Load carbon footprint unit if provided
        if (request.carbonFootprintUnitId() != null) {
            CarbonFootprintUnit unit = carbonFootprintUnitRepository.findById(request.carbonFootprintUnitId())
                    .orElseThrow(() -> new ResourceNotFoundException("exception.carbon.footprint.unit.not.found.by.id",
                            request.carbonFootprintUnitId()));
            entity.setCarbonFootprintUnit(unit);
        }

        UsageAndStorageConditions saved = repository.save(entity);
        logger.debug("Usage and storage conditions created for raw material: {}", saved.getRawMaterialId());
        return UsageAndStorageConditionsMapper.toResponse(saved);
    }

    /**
     * Retrieves usage and storage conditions for a raw material.
     *
     * @param rawMaterialId the ID of the raw material
     * @return the conditions response
     * @throws ResourceNotFoundException if conditions not found for this raw material
     */
    @Transactional(readOnly = true)
    public UsageAndStorageConditionsResponse findByRawMaterialId(UUID rawMaterialId) {
        logger.debug("Retrieving usage and storage conditions for raw material: {}", rawMaterialId);
        return repository.findById(rawMaterialId).map(UsageAndStorageConditionsMapper::toResponse).orElseThrow(
                () -> new ResourceNotFoundException("exception.usage.storage.conditions.not.found", rawMaterialId));
    }

    /**
     * Updates usage and storage conditions for a raw material.
     *
     * @param rawMaterialId the ID of the raw material
     * @param request the update request
     * @return the updated conditions response
     * @throws ResourceNotFoundException if conditions not found for this raw material
     */
    public UsageAndStorageConditionsResponse update(UUID rawMaterialId,
            UpdateUsageAndStorageConditionsRequest request) {
        logger.info("Updating usage and storage conditions for raw material: {}", rawMaterialId);

        UsageAndStorageConditions entity = repository.findById(rawMaterialId).orElseThrow(
                () -> new ResourceNotFoundException("exception.usage.storage.conditions.not.found", rawMaterialId));

        CarbonFootprintUnit carbonFootprintUnit = null;
        if (request.carbonFootprintUnitId().isPresent() && request.carbonFootprintUnitId().get() != null) {
            carbonFootprintUnit = carbonFootprintUnitRepository.findById(request.carbonFootprintUnitId().get())
                    .orElseThrow(() -> new ResourceNotFoundException("exception.carbon.footprint.unit.not.found.by.id",
                            request.carbonFootprintUnitId().get()));
        }

        UsageAndStorageConditions updated =
                UsageAndStorageConditionsMapper.updateEntity(entity, request, carbonFootprintUnit);
        UsageAndStorageConditions saved = repository.saveAndFlush(updated);
        logger.debug("Usage and storage conditions updated for raw material: {}", saved.getRawMaterialId());
        return UsageAndStorageConditionsMapper.toResponse(saved);
    }

    /**
     * Deletes usage and storage conditions for a raw material.
     *
     * @param rawMaterialId the ID of the raw material
     * @throws ResourceNotFoundException if conditions not found for this raw material
     */
    public void delete(UUID rawMaterialId) {
        logger.info("Deleting usage and storage conditions for raw material: {}", rawMaterialId);

        if (!repository.existsById(rawMaterialId)) {
            throw new ResourceNotFoundException("exception.usage.storage.conditions.not.found", rawMaterialId);
        }

        repository.deleteById(rawMaterialId);
        logger.debug("Usage and storage conditions deleted for raw material: {}", rawMaterialId);
    }
}
