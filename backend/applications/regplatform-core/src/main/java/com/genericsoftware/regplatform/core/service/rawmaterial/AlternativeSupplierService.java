package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.AlternativeSupplier;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.dto.rawmaterial.AlternativeSupplierResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateAlternativeSupplierRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateAlternativeSupplierRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.AlternativeSupplierMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.AlternativeSupplierRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing alternative suppliers for raw materials.
 *
 * <p>
 * Handles CRUD operations for alternative suppliers per raw material per site. Enforces business rules including unique
 * constraint on (rawMaterialId, siteId, tradeName).
 * </p>
 *
 * <p>
 * Usage example:
 * 
 * <pre>
 * // Create a new alternative supplier
 * AlternativeSupplierResponse response = service.createAlternativeSupplier(rawMaterialId, request);
 *
 * // Get all alternative suppliers for a raw material
 * Page&lt;AlternativeSupplierResponse&gt; suppliers = service.getAllByRawMaterial(rawMaterialId, pageable);
 *
 * // Update an alternative supplier
 * AlternativeSupplierResponse updated = service.updateAlternativeSupplier(rawMaterialId, supplierId, request);
 * </pre>
 *
 * @since 5.1
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AlternativeSupplierService {

    private final AlternativeSupplierRepository alternativeSupplierRepository;
    private final RawMaterialRepository rawMaterialRepository;

    /**
     * Creates a new alternative supplier for a raw material.
     *
     * <p>
     * Validates that:
     * <ul>
     * <li>The raw material exists</li>
     * <li>The trade name is unique per (rawMaterialId, siteId)</li>
     * </ul>
     * </p>
     *
     * @param rawMaterialId the raw material ID
     * @param request the create request
     * @return the created alternative supplier response
     * @throws ResourceNotFoundException if the raw material is not found
     * @throws DuplicateResourceException if the trade name already exists for the same site
     */
    public AlternativeSupplierResponse createAlternativeSupplier(UUID rawMaterialId,
            CreateAlternativeSupplierRequest request) {
        log.debug("Creating alternative supplier for raw material: {}", rawMaterialId);

        // Validate raw material exists
        RawMaterial rawMaterial = rawMaterialRepository.findById(rawMaterialId).orElseThrow(
                () -> new ResourceNotFoundException("exception.alternative.supplier.raw.material.not.found",
                        rawMaterialId));

        // Check for duplicate trade name in the same site
        if (alternativeSupplierRepository.existsByRawMaterialIdAndSiteIdAndTradeName(rawMaterialId, request.siteId(),
                request.tradeName())) {
            log.warn("Duplicate trade name '{}' for raw material {} in site {}", request.tradeName(), rawMaterialId,
                    request.siteId());
            throw new DuplicateResourceException("exception.duplicate.alternative.supplier.trade.name",
                    request.tradeName(), request.siteId());
        }

        // Create the entity
        AlternativeSupplier entity = AlternativeSupplierMapper.toEntity(rawMaterialId, request);
        AlternativeSupplier saved = alternativeSupplierRepository.save(entity);

        log.info("Alternative supplier created for raw material {}: {} ({})", rawMaterialId, saved.getTradeName(),
                saved.getId());

        return AlternativeSupplierMapper.toResponse(saved);
    }

    /**
     * Gets a specific alternative supplier by its ID.
     *
     * @param rawMaterialId the raw material ID
     * @param supplierId the alternative supplier ID
     * @return the alternative supplier response
     * @throws ResourceNotFoundException if the alternative supplier is not found or doesn't belong to the raw material
     */
    @Transactional(readOnly = true)
    public AlternativeSupplierResponse getAlternativeSupplier(UUID rawMaterialId, UUID supplierId) {
        log.debug("Fetching alternative supplier {} for raw material {}", supplierId, rawMaterialId);

        AlternativeSupplier entity = alternativeSupplierRepository.findById(supplierId).orElseThrow(
                () -> new ResourceNotFoundException("exception.alternative.supplier.not.found.by.id", supplierId));

        // Validate the supplier belongs to the raw material
        if (!entity.getRawMaterialId().equals(rawMaterialId)) {
            log.warn("Alternative supplier {} does not belong to raw material {}", supplierId, rawMaterialId);
            throw new ResourceNotFoundException("exception.alternative.supplier.not.found.by.id", supplierId);
        }

        return AlternativeSupplierMapper.toResponse(entity);
    }

    /**
     * Gets all alternative suppliers for a raw material (paginated).
     *
     * @param rawMaterialId the raw material ID
     * @param pageable pagination parameters
     * @return a page of alternative suppliers
     */
    @Transactional(readOnly = true)
    public Page<AlternativeSupplierResponse> getAllByRawMaterial(UUID rawMaterialId, Pageable pageable) {
        log.debug("Fetching alternative suppliers for raw material: {}", rawMaterialId);

        // Validate raw material exists
        if (!rawMaterialRepository.existsById(rawMaterialId)) {
            throw new ResourceNotFoundException("exception.alternative.supplier.raw.material.not.found", rawMaterialId);
        }

        return alternativeSupplierRepository.findByRawMaterialId(rawMaterialId, pageable)
                .map(AlternativeSupplierMapper::toResponse);
    }

    /**
     * Gets all alternative suppliers for a raw material and site.
     *
     * @param rawMaterialId the raw material ID
     * @param siteId the site ID
     * @param pageable pagination parameters
     * @return a page of alternative suppliers
     */
    @Transactional(readOnly = true)
    public Page<AlternativeSupplierResponse> getAllByRawMaterialAndSite(UUID rawMaterialId, UUID siteId,
            Pageable pageable) {
        log.debug("Fetching alternative suppliers for raw material {} and site {}", rawMaterialId, siteId);

        // Validate raw material exists
        if (!rawMaterialRepository.existsById(rawMaterialId)) {
            throw new ResourceNotFoundException("exception.alternative.supplier.raw.material.not.found", rawMaterialId);
        }

        return alternativeSupplierRepository.findByRawMaterialIdAndSiteId(rawMaterialId, siteId, pageable)
                .map(AlternativeSupplierMapper::toResponse);
    }

    /**
     * Updates an alternative supplier with partial update support.
     *
     * <p>
     * Only fields present in the update request will be modified. If the trade name is being updated, uniqueness will
     * be re-validated.
     * </p>
     *
     * @param rawMaterialId the raw material ID
     * @param supplierId the alternative supplier ID
     * @param request the update request
     * @return the updated alternative supplier response
     * @throws ResourceNotFoundException if the alternative supplier is not found
     * @throws DuplicateResourceException if the new trade name conflicts with existing suppliers in the same site
     */
    public AlternativeSupplierResponse updateAlternativeSupplier(UUID rawMaterialId, UUID supplierId,
            UpdateAlternativeSupplierRequest request) {
        log.debug("Updating alternative supplier {} for raw material {}", supplierId, rawMaterialId);

        // Fetch the existing entity
        AlternativeSupplier entity = alternativeSupplierRepository.findById(supplierId).orElseThrow(
                () -> new ResourceNotFoundException("exception.alternative.supplier.not.found.by.id", supplierId));

        // Validate the supplier belongs to the raw material
        if (!entity.getRawMaterialId().equals(rawMaterialId)) {
            log.warn("Alternative supplier {} does not belong to raw material {}", supplierId, rawMaterialId);
            throw new ResourceNotFoundException("exception.alternative.supplier.not.found.by.id", supplierId);
        }

        // Check for duplicate trade name if it's being changed
        String newTradeName = request.tradeName();
        if (newTradeName != null && !newTradeName.equals(entity.getTradeName())
                && alternativeSupplierRepository.existsByRawMaterialIdAndSiteIdAndTradeNameAndIdNot(rawMaterialId,
                        entity.getSiteId(), newTradeName, supplierId)) {
            log.warn("Duplicate trade name '{}' for raw material {} in site {}", newTradeName, rawMaterialId,
                    entity.getSiteId());
            throw new DuplicateResourceException("exception.duplicate.alternative.supplier.trade.name", newTradeName,
                    entity.getSiteId());
        }

        // Apply updates
        AlternativeSupplier updated = AlternativeSupplierMapper.updateEntity(entity, request);
        AlternativeSupplier saved = alternativeSupplierRepository.save(updated);

        log.info("Alternative supplier {} updated for raw material {}", supplierId, rawMaterialId);

        return AlternativeSupplierMapper.toResponse(saved);
    }

    /**
     * Deletes an alternative supplier.
     *
     * @param rawMaterialId the raw material ID
     * @param supplierId the alternative supplier ID
     * @throws ResourceNotFoundException if the alternative supplier is not found
     */
    public void deleteAlternativeSupplier(UUID rawMaterialId, UUID supplierId) {
        log.debug("Deleting alternative supplier {} for raw material {}", supplierId, rawMaterialId);

        // Fetch and validate
        AlternativeSupplier entity = alternativeSupplierRepository.findById(supplierId).orElseThrow(
                () -> new ResourceNotFoundException("exception.alternative.supplier.not.found.by.id", supplierId));

        // Validate the supplier belongs to the raw material
        if (!entity.getRawMaterialId().equals(rawMaterialId)) {
            log.warn("Alternative supplier {} does not belong to raw material {}", supplierId, rawMaterialId);
            throw new ResourceNotFoundException("exception.alternative.supplier.not.found.by.id", supplierId);
        }

        // Delete
        alternativeSupplierRepository.deleteById(supplierId);

        log.info("Alternative supplier {} deleted for raw material {}", supplierId, rawMaterialId);
    }
}
