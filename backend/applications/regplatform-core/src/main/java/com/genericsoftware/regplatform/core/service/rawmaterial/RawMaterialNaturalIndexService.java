package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialNaturalIndex;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialNaturalIndexRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialNaturalIndexResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialNaturalIndexRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawMaterialNaturalIndexMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialNaturalIndexRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Service for managing raw material natural index scores.
 *
 * <p>
 * Manages ISO 16128 and COSMOS natural index indicators for raw materials.
 *
 * @since 4.1.1
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawMaterialNaturalIndexService {

    private final RawMaterialNaturalIndexRepository repository;
    private final RawMaterialRepository rawMaterialRepository;
    private final RawMaterialService rawMaterialService;

    /**
     * Creates a new natural index for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @param request the creation request
     * @return the created natural index
     * @throws ResourceNotFoundException if raw material not found
     * @throws DuplicateResourceException if natural index already exists for this raw material
     * @throws BusinessRuleException if provided values are outside 0-100 range
     */
    public RawMaterialNaturalIndexResponse create(UUID rawMaterialId, CreateRawMaterialNaturalIndexRequest request) {
        log.debug("Creating raw material natural index for rawMaterialId: {}", rawMaterialId);

        // Validate all provided fields
        validateNaturalIndexValues(request);

        // Validate raw material exists
        rawMaterialService.findById(rawMaterialId);

        // Check for duplicate
        if (repository.existsByRawMaterialId(rawMaterialId)) {
            log.warn("Natural index already exists for rawMaterialId: {}", rawMaterialId);
            throw new DuplicateResourceException("exception.duplicate.raw.material.natural.index", rawMaterialId);
        }

        RawMaterial rawMaterial = rawMaterialRepository.getReferenceById(rawMaterialId);
        RawMaterialNaturalIndex entity = RawMaterialNaturalIndexMapper.toEntity(rawMaterialId, request);
        entity.setRawMaterial(rawMaterial);

        RawMaterialNaturalIndex saved = repository.save(entity);
        log.info("Raw material natural index created with ID: {}", saved.getId());
        return RawMaterialNaturalIndexMapper.toResponse(saved);
    }

    /**
     * Retrieves the natural index for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return the natural index response
     * @throws ResourceNotFoundException if not found
     */
    @Transactional(readOnly = true)
    public RawMaterialNaturalIndexResponse findByRawMaterialId(UUID rawMaterialId) {
        log.debug("Finding natural index for rawMaterialId: {}", rawMaterialId);
        RawMaterialNaturalIndex entity = repository.findByRawMaterialId(rawMaterialId).orElseThrow(
                () -> new ResourceNotFoundException("exception.raw.material.natural.index.not.found", rawMaterialId));
        return RawMaterialNaturalIndexMapper.toResponse(entity);
    }

    /**
     * Updates an existing natural index.
     *
     * @param rawMaterialId the raw material ID
     * @param request the update request
     * @return the updated natural index
     * @throws ResourceNotFoundException if not found
     * @throws BusinessRuleException if provided values are outside 0-100 range
     */
    public RawMaterialNaturalIndexResponse update(UUID rawMaterialId, UpdateRawMaterialNaturalIndexRequest request) {
        log.debug("Updating natural index for rawMaterialId: {}", rawMaterialId);

        // Validate all provided fields
        validateNaturalIndexValues(request);

        RawMaterialNaturalIndex entity = repository.findByRawMaterialId(rawMaterialId).orElseThrow(
                () -> new ResourceNotFoundException("exception.raw.material.natural.index.not.found", rawMaterialId));

        RawMaterialNaturalIndexMapper.updateEntity(entity, request);
        RawMaterialNaturalIndex updated = repository.save(entity);

        log.info("Natural index updated for rawMaterialId: {}", rawMaterialId);
        return RawMaterialNaturalIndexMapper.toResponse(updated);
    }

    /**
     * Validates natural index values from a create request.
     *
     * <p>
     * Only validates fields that are present (not empty). Absent fields are skipped.
     *
     * @param request the create request
     * @throws BusinessRuleException if any provided value is outside 0-100 range
     */
    private void validateNaturalIndexValues(CreateRawMaterialNaturalIndexRequest request) {
        validateValues(request.isoNaturalContent(), "isoNaturalContent");
        validateValues(request.isoNaturalOriginContent(), "isoNaturalOriginContent");
        validateValues(request.isoOrganicContent(), "isoOrganicContent");
        validateValues(request.isoOrganicOriginContent(), "isoOrganicOriginContent");
        validateValues(request.cosmosSyntheticGraft(), "cosmosSyntheticGraft");
        validateValues(request.cosmosSynthetic(), "cosmosSynthetic");
        validateValues(request.cosmosPpai(), "cosmosPpai");
        validateValues(request.cosmosCpai(), "cosmosCpai");
        validateValues(request.cosmosOrganicPpai(), "cosmosOrganicPpai");
        validateValues(request.cosmosOrganicCpai(), "cosmosOrganicCpai");
    }

    /**
     * Validates natural index values from an update request.
     *
     * <p>
     * Only validates fields that are present (not empty). Absent fields are skipped.
     *
     * @param request the update request
     * @throws BusinessRuleException if any provided value is outside 0-100 range
     */
    private void validateNaturalIndexValues(UpdateRawMaterialNaturalIndexRequest request) {
        validateValues(request.isoNaturalContent(), "isoNaturalContent");
        validateValues(request.isoNaturalOriginContent(), "isoNaturalOriginContent");
        validateValues(request.isoOrganicContent(), "isoOrganicContent");
        validateValues(request.isoOrganicOriginContent(), "isoOrganicOriginContent");
        validateValues(request.cosmosSyntheticGraft(), "cosmosSyntheticGraft");
        validateValues(request.cosmosSynthetic(), "cosmosSynthetic");
        validateValues(request.cosmosPpai(), "cosmosPpai");
        validateValues(request.cosmosCpai(), "cosmosCpai");
        validateValues(request.cosmosOrganicPpai(), "cosmosOrganicPpai");
        validateValues(request.cosmosOrganicCpai(), "cosmosOrganicCpai");
    }

    /**
     * Validates a single natural index value if present.
     *
     * @param value the optional value to validate
     * @param fieldName the field name for error reporting
     * @throws BusinessRuleException if value is present and outside 0-100 range
     */
    private void validateValues(java.util.Optional<BigDecimal> value, String fieldName) {
        final BigDecimal zero = BigDecimal.ZERO;
        final BigDecimal hundred = new BigDecimal("100");

        if (value.isPresent() && isOutOfRange(value.get(), zero, hundred)) {
            throw new BusinessRuleException("error.natural.index.value.out.of.range", fieldName);
        }
    }

    /**
     * Checks if a value is outside the specified range.
     *
     * @param value the value to check
     * @param min the minimum allowed value (inclusive)
     * @param max the maximum allowed value (inclusive)
     * @return true if value is less than min or greater than max
     */
    private boolean isOutOfRange(BigDecimal value, BigDecimal min, BigDecimal max) {
        return value.compareTo(min) < 0 || value.compareTo(max) > 0;
    }

    /**
     * Deletes the natural index for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @throws ResourceNotFoundException if not found
     */
    public void deleteByRawMaterialId(UUID rawMaterialId) {
        log.debug("Deleting natural index for rawMaterialId: {}", rawMaterialId);

        if (!repository.existsByRawMaterialId(rawMaterialId)) {
            log.warn("Natural index not found for rawMaterialId: {}", rawMaterialId);
            throw new ResourceNotFoundException("exception.raw.material.natural.index.not.found", rawMaterialId);
        }

        repository.deleteByRawMaterialId(rawMaterialId);
        log.info("Natural index deleted for rawMaterialId: {}", rawMaterialId);
    }
}
