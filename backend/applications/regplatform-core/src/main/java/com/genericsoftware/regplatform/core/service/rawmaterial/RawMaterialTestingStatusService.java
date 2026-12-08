package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialTestingStatus;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialTestingStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialTestingStatusResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialTestingStatusRequest;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawMaterialTestingStatusMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialTestingStatusRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing raw material testing status records.
 *
 * <p>
 * Handles CRUD operations for animal testing compliance information associated with raw materials.
 *
 * <p>
 * Transaction Management:
 * <ul>
 * <li>Write operations use {@code @Transactional}</li>
 * <li>Read operations use {@code @Transactional(readOnly = true)}</li>
 * </ul>
 *
 * <p>
 * Exception Handling:
 * <ul>
 * <li>{@link ResourceNotFoundException} - when testing status or raw material not found</li>
 * </ul>
 *
 * <p>
 * Usage:
 * 
 * <pre>
 * // Create testing status
 * var response = service.createTestingStatus(rawMaterialId, request);
 *
 * // Read testing status
 * var response = service.getTestingStatus(rawMaterialId);
 *
 * // Update testing status
 * var response = service.updateTestingStatus(rawMaterialId, request);
 *
 * // Delete testing status
 * service.deleteTestingStatus(rawMaterialId);
 * </pre>
 *
 * @see RawMaterialTestingStatus
 * @see RawMaterialTestingStatusRepository
 * @since 1.1
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawMaterialTestingStatusService {

    private final RawMaterialTestingStatusRepository testingStatusRepository;
    private final RawMaterialRepository rawMaterialRepository;

    /**
     * Creates a new testing status record for a raw material.
     *
     * <p>
     * The raw material must exist. If a testing status already exists for the raw material, the existing record is
     * returned (idempotent behavior).
     *
     * @param rawMaterialId the ID of the raw material
     * @param request the create request containing testing status data
     * @return a response DTO with the created testing status
     * @throws ResourceNotFoundException if the raw material does not exist
     */
    public RawMaterialTestingStatusResponse createTestingStatus(UUID rawMaterialId,
            CreateRawMaterialTestingStatusRequest request) {
        log.info("Creating testing status for raw material: {}", rawMaterialId);

        // Verify raw material exists
        RawMaterial rawMaterial = rawMaterialRepository.findById(rawMaterialId).orElseThrow(() -> {
            log.warn("Raw material not found: {}", rawMaterialId);
            return new ResourceNotFoundException("exception.raw.material.not.found.by.id", rawMaterialId);
        });

        // Check if testing status already exists
        if (testingStatusRepository.existsByRawMaterial(rawMaterial)) {
            log.debug("Testing status already exists for raw material: {}", rawMaterialId);
            return testingStatusRepository.findByRawMaterial(rawMaterial)
                    .map(RawMaterialTestingStatusMapper::toResponse).orElseThrow(() -> new ResourceNotFoundException(
                            "exception.testing.status.not.found.by.raw.material.id", rawMaterialId));
        }

        // Create new testing status
        RawMaterialTestingStatus entity = RawMaterialTestingStatusMapper.toEntity(request);
        entity.setRawMaterial(rawMaterial);

        RawMaterialTestingStatus saved = testingStatusRepository.save(entity);
        log.debug("Testing status created for raw material: {} with ID: {}", rawMaterialId, saved.getId());

        return RawMaterialTestingStatusMapper.toResponse(saved);
    }

    /**
     * Retrieves the testing status for a raw material.
     *
     * @param rawMaterialId the ID of the raw material
     * @return a response DTO with the testing status
     * @throws ResourceNotFoundException if testing status is not found for the raw material
     */
    @Transactional(readOnly = true)
    public RawMaterialTestingStatusResponse getTestingStatus(UUID rawMaterialId) {
        log.debug("Retrieving testing status for raw material: {}", rawMaterialId);

        return testingStatusRepository.findByRawMaterialId(rawMaterialId)
                .map(RawMaterialTestingStatusMapper::toResponse).orElseThrow(() -> {
                    log.warn("Testing status not found for raw material: {}", rawMaterialId);
                    return new ResourceNotFoundException("exception.testing.status.not.found.by.raw.material.id",
                            rawMaterialId);
                });
    }

    /**
     * Retrieves a testing status by its ID.
     *
     * @param testingStatusId the ID of the testing status record
     * @return a response DTO with the testing status
     * @throws ResourceNotFoundException if testing status is not found
     */
    @Transactional(readOnly = true)
    public RawMaterialTestingStatusResponse getTestingStatusById(UUID testingStatusId) {
        log.debug("Retrieving testing status by ID: {}", testingStatusId);

        return testingStatusRepository.findById(testingStatusId).map(RawMaterialTestingStatusMapper::toResponse)
                .orElseThrow(() -> {
                    log.warn("Testing status not found with ID: {}", testingStatusId);
                    return new ResourceNotFoundException("exception.testing.status.not.found.by.id", testingStatusId);
                });
    }

    /**
     * Updates an existing testing status record.
     *
     * <p>
     * Supports partial updates - only provided fields will be updated.
     *
     * @param rawMaterialId the ID of the raw material
     * @param request the update request with optional fields
     * @return a response DTO with the updated testing status
     * @throws ResourceNotFoundException if testing status is not found
     */
    public RawMaterialTestingStatusResponse updateTestingStatus(UUID rawMaterialId,
            UpdateRawMaterialTestingStatusRequest request) {
        log.info("Updating testing status for raw material: {}", rawMaterialId);

        RawMaterialTestingStatus entity = testingStatusRepository.findByRawMaterialId(rawMaterialId).orElseThrow(() -> {
            log.warn("Testing status not found for raw material: {}", rawMaterialId);
            return new ResourceNotFoundException("exception.testing.status.not.found.by.raw.material.id",
                    rawMaterialId);
        });

        RawMaterialTestingStatusMapper.updateEntity(entity, request);
        RawMaterialTestingStatus saved = testingStatusRepository.save(entity);

        log.debug("Testing status updated for raw material: {}", rawMaterialId);
        return RawMaterialTestingStatusMapper.toResponse(saved);
    }

    /**
     * Updates an existing testing status record by its ID.
     *
     * <p>
     * Supports partial updates - only provided fields will be updated.
     *
     * @param testingStatusId the ID of the testing status record
     * @param request the update request with optional fields
     * @return a response DTO with the updated testing status
     * @throws ResourceNotFoundException if testing status is not found
     */
    public RawMaterialTestingStatusResponse updateTestingStatusById(UUID testingStatusId,
            UpdateRawMaterialTestingStatusRequest request) {
        log.info("Updating testing status by ID: {}", testingStatusId);

        RawMaterialTestingStatus entity = testingStatusRepository.findById(testingStatusId).orElseThrow(() -> {
            log.warn("Testing status not found with ID: {}", testingStatusId);
            return new ResourceNotFoundException("exception.testing.status.not.found.by.id", testingStatusId);
        });

        RawMaterialTestingStatusMapper.updateEntity(entity, request);
        RawMaterialTestingStatus saved = testingStatusRepository.save(entity);

        log.debug("Testing status updated: {}", testingStatusId);
        return RawMaterialTestingStatusMapper.toResponse(saved);
    }

    /**
     * Deletes a testing status record.
     *
     * <p>
     * Note: The raw material itself is not deleted, only its testing status.
     *
     * @param rawMaterialId the ID of the raw material
     * @throws ResourceNotFoundException if testing status is not found
     */
    public void deleteTestingStatus(UUID rawMaterialId) {
        log.info("Deleting testing status for raw material: {}", rawMaterialId);

        RawMaterialTestingStatus entity = testingStatusRepository.findByRawMaterialId(rawMaterialId).orElseThrow(() -> {
            log.warn("Testing status not found for raw material: {}", rawMaterialId);
            return new ResourceNotFoundException("exception.testing.status.not.found.by.raw.material.id",
                    rawMaterialId);
        });

        testingStatusRepository.delete(entity);
        log.debug("Testing status deleted for raw material: {}", rawMaterialId);
    }

    /**
     * Deletes a testing status record by its ID.
     *
     * @param testingStatusId the ID of the testing status record
     * @throws ResourceNotFoundException if testing status is not found
     */
    public void deleteTestingStatusById(UUID testingStatusId) {
        log.info("Deleting testing status by ID: {}", testingStatusId);

        if (!testingStatusRepository.existsById(testingStatusId)) {
            log.warn("Testing status not found with ID: {}", testingStatusId);
            throw new ResourceNotFoundException("exception.testing.status.not.found.by.id", testingStatusId);
        }

        testingStatusRepository.deleteById(testingStatusId);
        log.debug("Testing status deleted: {}", testingStatusId);
    }
}
