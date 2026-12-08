package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialOriginType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.OriginType;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialOriginTypeRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialOriginTypeResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialOriginTypeRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawMaterialOriginTypeMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialOriginTypeRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.OriginTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing raw material origin type breakdowns.
 *
 * <p>
 * Provides business logic for tracking origin types (Végétal, Animal, Minéral, Synthétique) with percentage
 * contributions.
 *
 * @since 4.2.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawMaterialOriginTypeService {

    private final RawMaterialOriginTypeRepository repository;
    private final RawMaterialRepository rawMaterialRepository;
    private final RawMaterialService rawMaterialService;
    private final OriginTypeRepository originTypeRepository;

    /**
     * Creates a new origin type entry for a raw material.
     *
     * @param rawMaterialId the raw material ID from the request path
     * @param request the creation request
     * @return the created origin type
     * @throws ResourceNotFoundException if raw material or origin type not found
     * @throws DuplicateResourceException if origin type for this type already exists
     */
    public RawMaterialOriginTypeResponse create(UUID rawMaterialId, CreateRawMaterialOriginTypeRequest request) {
        log.debug("Creating raw material origin type for rawMaterialId: {}, originTypeId: {}", rawMaterialId,
                request.originTypeId());

        // Validate raw material exists
        rawMaterialService.findById(rawMaterialId); // Validates existence

        // Validate origin type exists
        OriginType originType = originTypeRepository.findById(request.originTypeId()).orElseThrow(() -> {
            log.warn("Origin type not found: {}", request.originTypeId());
            return new ResourceNotFoundException("exception.origin.type.not.found.by.id", request.originTypeId());
        });
        if (!originType.getActive()) {
            throw new BusinessRuleException("exception.reference.data.inactive", originType.getName());
        }

        // Check for duplicate
        if (repository.existsByRawMaterialIdAndOriginTypeId(rawMaterialId, request.originTypeId())) {
            log.warn("Origin type already exists for rawMaterialId: {}, originTypeId: {}", rawMaterialId,
                    request.originTypeId());
            throw new DuplicateResourceException("exception.duplicate.raw.material.origin.type", originType.getName());
        }

        RawMaterial rawMaterial = rawMaterialRepository.getReferenceById(rawMaterialId);
        RawMaterialOriginType entity = RawMaterialOriginTypeMapper.toEntity(request);
        entity.setRawMaterial(rawMaterial);
        entity.setOriginType(originType);

        RawMaterialOriginType saved = repository.save(entity);
        log.info("Raw material origin type created with ID: {}", saved.getId());
        return RawMaterialOriginTypeMapper.toResponse(saved);
    }

    /**
     * Retrieves an origin type by its ID.
     *
     * @param id the origin type ID
     * @return the origin type response
     * @throws ResourceNotFoundException if not found
     */
    @Transactional(readOnly = true)
    public RawMaterialOriginTypeResponse findById(UUID id) {
        log.debug("Finding raw material origin type by ID: {}", id);
        RawMaterialOriginType entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Raw material origin type not found with ID: {}", id);
            return new ResourceNotFoundException("exception.raw.material.origin.type.not.found", id);
        });
        return RawMaterialOriginTypeMapper.toResponse(entity);
    }

    /**
     * Retrieves all origin types for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return list of origin types
     */
    @Transactional(readOnly = true)
    public List<RawMaterialOriginTypeResponse> findByRawMaterialId(UUID rawMaterialId) {
        log.debug("Finding all origin types for rawMaterialId: {}", rawMaterialId);
        List<RawMaterialOriginType> originTypes = repository.findByRawMaterialIdOrderByDisplayOrder(rawMaterialId);
        return RawMaterialOriginTypeMapper.toResponseList(originTypes);
    }

    /**
     * Updates an existing origin type.
     *
     * @param id the origin type ID
     * @param request the update request
     * @return the updated origin type
     * @throws ResourceNotFoundException if origin type not found
     * @throws BusinessRuleException if percentage is outside valid range (0.01-100.00)
     */
    public RawMaterialOriginTypeResponse update(UUID id, UpdateRawMaterialOriginTypeRequest request) {
        log.debug("Updating raw material origin type with ID: {}", id);

        RawMaterialOriginType entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Raw material origin type not found with ID: {}", id);
            return new ResourceNotFoundException("exception.raw.material.origin.type.not.found", id);
        });

        // Update origin type if provided
        request.originTypeId().ifPresent(originTypeId -> {
            // Validate originTypeId is not null
            if (originTypeId == null) {
                log.warn("Origin type ID cannot be null");
                throw new BusinessRuleException("validation.origin.type.id.required");
            }
            OriginType originType = originTypeRepository.findById(originTypeId).orElseThrow(() -> {
                log.warn("Origin type not found: {}", originTypeId);
                return new ResourceNotFoundException("exception.origin.type.not.found.by.id", originTypeId);
            });
            if (!originType.getActive()) {
                throw new BusinessRuleException("exception.reference.data.inactive", originType.getName());
            }
            entity.setOriginType(originType);
        });

        // Validate percentage if provided
        request.percentage().ifPresent(percentage -> {
            BigDecimal minValue = new BigDecimal("0.0001");
            BigDecimal maxValue = new BigDecimal("100.0000");
            if (percentage.compareTo(minValue) < 0 || percentage.compareTo(maxValue) > 0) {
                log.warn("Invalid percentage value for origin type: {}", percentage);
                throw new BusinessRuleException("validation.percentage.range", percentage);
            }
        });

        RawMaterialOriginTypeMapper.updateEntity(entity, request);
        RawMaterialOriginType updated = repository.save(entity);

        log.info("Raw material origin type updated with ID: {}", updated.getId());
        return RawMaterialOriginTypeMapper.toResponse(updated);
    }

    /**
     * Deletes an origin type.
     *
     * @param id the origin type ID
     * @throws ResourceNotFoundException if not found
     */
    public void delete(UUID id) {
        log.debug("Deleting raw material origin type with ID: {}", id);

        RawMaterialOriginType entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Raw material origin type not found with ID: {}", id);
            return new ResourceNotFoundException("exception.raw.material.origin.type.not.found", id);
        });

        repository.delete(entity);
        log.info("Raw material origin type deleted with ID: {}", id);
    }
}
