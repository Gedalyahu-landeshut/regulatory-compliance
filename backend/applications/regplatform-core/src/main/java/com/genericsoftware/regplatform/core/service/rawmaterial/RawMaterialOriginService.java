package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialOrigin;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.MainOrigin;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialOriginRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialOriginResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialOriginRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawMaterialOriginMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialOriginRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.MainOriginRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing raw material origin breakdowns.
 *
 * <p>
 * Provides business logic for tracking geographic and material origins with percentage contributions.
 *
 * @since 4.1.1
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawMaterialOriginService {

    private final RawMaterialOriginRepository repository;
    private final RawMaterialRepository rawMaterialRepository;
    private final RawMaterialService rawMaterialService;
    private final MainOriginRepository mainOriginRepository;

    /**
     * Creates a new origin entry for a raw material.
     *
     * @param rawMaterialId the raw material ID from the request path
     * @param request the creation request
     * @return the created origin
     * @throws ResourceNotFoundException if raw material or main origin not found
     * @throws DuplicateResourceException if origin for main origin already exists
     */
    public RawMaterialOriginResponse create(UUID rawMaterialId, CreateRawMaterialOriginRequest request) {
        log.debug("Creating raw material origin for rawMaterialId: {}, mainOriginId: {}", rawMaterialId,
                request.mainOriginId());

        // Validate raw material exists
        rawMaterialService.findById(rawMaterialId); // Validates existence

        // Validate main origin exists
        MainOrigin mainOrigin = mainOriginRepository.findById(request.mainOriginId()).orElseThrow(() -> {
            log.warn("Main origin not found: {}", request.mainOriginId());
            return new ResourceNotFoundException("exception.main.origin.not.found.by.id", request.mainOriginId());
        });
        if (!mainOrigin.getActive()) {
            throw new BusinessRuleException("exception.reference.data.inactive", mainOrigin.getName());
        }

        // Check for duplicate
        if (repository.existsByRawMaterialIdAndMainOriginId(rawMaterialId, request.mainOriginId())) {
            log.warn("Origin already exists for rawMaterialId: {}, mainOriginId: {}", rawMaterialId,
                    request.mainOriginId());
            throw new DuplicateResourceException("exception.duplicate.raw.material.origin", mainOrigin.getName());
        }

        RawMaterial rawMaterial = rawMaterialRepository.getReferenceById(rawMaterialId);
        RawMaterialOrigin entity = RawMaterialOriginMapper.toEntity(request);
        entity.setRawMaterial(rawMaterial);
        entity.setMainOrigin(mainOrigin);

        RawMaterialOrigin saved = repository.save(entity);
        log.info("Raw material origin created with ID: {}", saved.getId());
        return RawMaterialOriginMapper.toResponse(saved);
    }

    /**
     * Retrieves an origin by its ID.
     *
     * @param id the origin ID
     * @return the origin response
     * @throws ResourceNotFoundException if not found
     */
    @Transactional(readOnly = true)
    public RawMaterialOriginResponse findById(UUID id) {
        log.debug("Finding raw material origin by ID: {}", id);
        RawMaterialOrigin entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Raw material origin not found with ID: {}", id);
            return new ResourceNotFoundException("exception.raw.material.origin.not.found", id);
        });
        return RawMaterialOriginMapper.toResponse(entity);
    }

    /**
     * Retrieves all origins for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return list of origins
     */
    @Transactional(readOnly = true)
    public List<RawMaterialOriginResponse> findByRawMaterialId(UUID rawMaterialId) {
        log.debug("Finding all origins for rawMaterialId: {}", rawMaterialId);
        List<RawMaterialOrigin> origins = repository.findByRawMaterialIdOrderByDisplayOrder(rawMaterialId);
        return RawMaterialOriginMapper.toResponseList(origins);
    }

    /**
     * Updates an existing origin.
     *
     * @param id the origin ID
     * @param request the update request
     * @return the updated origin
     * @throws ResourceNotFoundException if origin not found
     * @throws BusinessRuleException if percentage is outside valid range (0.01-100.00)
     */
    public RawMaterialOriginResponse update(UUID id, UpdateRawMaterialOriginRequest request) {
        log.debug("Updating raw material origin with ID: {}", id);

        RawMaterialOrigin entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Raw material origin not found with ID: {}", id);
            return new ResourceNotFoundException("exception.raw.material.origin.not.found", id);
        });

        // Update main origin if provided
        request.mainOriginId().ifPresent(mainOriginId -> {
            // Validate mainOriginId is not null
            if (mainOriginId == null) {
                log.warn("Main origin ID cannot be null");
                throw new BusinessRuleException("validation.main.origin.id.required");
            }
            MainOrigin mainOrigin = mainOriginRepository.findById(mainOriginId).orElseThrow(() -> {
                log.warn("Main origin not found: {}", mainOriginId);
                return new ResourceNotFoundException("exception.main.origin.not.found.by.id", mainOriginId);
            });
            if (!mainOrigin.getActive()) {
                throw new BusinessRuleException("exception.reference.data.inactive", mainOrigin.getName());
            }
            entity.setMainOrigin(mainOrigin);
        });

        // Validate percentage if provided
        request.percentage().ifPresent(percentage -> {
            BigDecimal minValue = new BigDecimal("0.0001");
            BigDecimal maxValue = new BigDecimal("100.0000");
            if (percentage.compareTo(minValue) < 0 || percentage.compareTo(maxValue) > 0) {
                log.warn("Invalid percentage value for origin: {}", percentage);
                throw new BusinessRuleException("validation.percentage.range", percentage);
            }
        });

        RawMaterialOriginMapper.updateEntity(entity, request);
        RawMaterialOrigin updated = repository.save(entity);

        log.info("Raw material origin updated with ID: {}", updated.getId());
        return RawMaterialOriginMapper.toResponse(updated);
    }

    /**
     * Deletes an origin.
     *
     * @param id the origin ID
     * @throws ResourceNotFoundException if not found
     */
    public void delete(UUID id) {
        log.debug("Deleting raw material origin with ID: {}", id);

        RawMaterialOrigin entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Raw material origin not found with ID: {}", id);
            return new ResourceNotFoundException("exception.raw.material.origin.not.found", id);
        });

        repository.delete(entity);
        log.info("Raw material origin deleted with ID: {}", id);
    }
}
