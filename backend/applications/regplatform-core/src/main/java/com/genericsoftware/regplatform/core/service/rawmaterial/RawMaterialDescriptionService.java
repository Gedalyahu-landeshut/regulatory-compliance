package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ProductType;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialDescription;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialDescriptionRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialDescriptionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialDescriptionRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawMaterialDescriptionMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.ProductTypeRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialDescriptionRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing raw material descriptions.
 *
 * <p>
 * Handles CRUD operations for raw material descriptions including validation of raw material existence and product type
 * references.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
public class RawMaterialDescriptionService {
    private static final Logger logger = LoggerFactory.getLogger(RawMaterialDescriptionService.class);

    private final RawMaterialDescriptionRepository repository;
    private final ProductTypeRepository productTypeRepository;
    private final RawMaterialService rawMaterialService;

    public RawMaterialDescriptionResponse create(UUID rawMaterialId, CreateRawMaterialDescriptionRequest request) {
        logger.info("Creating description for raw material: {}", rawMaterialId);

        // Validate raw material exists
        rawMaterialService.findById(rawMaterialId);

        // Check if description already exists
        if (repository.existsByRawMaterialId(rawMaterialId)) {
            logger.warn("Description already exists for raw material: {}", rawMaterialId);
            throw new DuplicateResourceException("exception.description.duplicate", rawMaterialId);
        }

        RawMaterialDescription entity = RawMaterialDescriptionMapper.toEntity(rawMaterialId, request);

        // Load product type if provided
        if (request.productTypeId() != null) {
            ProductType productType = productTypeRepository.findById(request.productTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("exception.product.type.not.found.by.id",
                            request.productTypeId()));
            if (!productType.getActive()) {
                throw new BusinessRuleException("exception.reference.data.inactive", productType.getName());
            }
            entity.setProductType(productType);
        }

        RawMaterialDescription saved = repository.save(entity);
        logger.debug("Description created for raw material: {}", saved.getRawMaterialId());
        return RawMaterialDescriptionMapper.toResponse(saved);
    }

    /**
     * Retrieves a raw material description by its raw material ID.
     *
     * <p>
     * This method follows proper REST semantics: if no description exists for the raw material, it throws
     * {@link ResourceNotFoundException} resulting in HTTP 404 Not Found. This allows clients to distinguish between:
     * <ul>
     * <li>Description exists (200 OK with data)</li>
     * <li>Description doesn't exist (404 Not Found)</li>
     * <li>Parent raw material doesn't exist (404 Not Found)</li>
     * </ul>
     *
     * <p>
     * <strong>Client Handling:</strong> Clients should catch 404 errors to determine if they should show "Add
     * Description" UI vs "Edit Description" UI.
     *
     * @param rawMaterialId the unique identifier of the parent raw material
     * @return the description response with all fields populated
     * @throws ResourceNotFoundException if the description or parent raw material does not exist
     * @see #create(UUID, CreateRawMaterialDescriptionRequest)
     * @see #update(UUID, UpdateRawMaterialDescriptionRequest)
     */
    @Transactional(readOnly = true)
    public RawMaterialDescriptionResponse findByRawMaterialId(UUID rawMaterialId) {
        logger.debug("Retrieving description for raw material: {}", rawMaterialId);

        // Return description or throw 404 if not found (proper REST semantics)
        // Note: We don't validate raw material existence here - if the description doesn't exist,
        // we return 404 with "Description not found" message, regardless of whether the raw material exists.
        return repository.findById(rawMaterialId).map(RawMaterialDescriptionMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("exception.description.not.found", rawMaterialId));
    }

    public RawMaterialDescriptionResponse update(UUID rawMaterialId, UpdateRawMaterialDescriptionRequest request) {
        logger.info("Updating description for raw material: {}", rawMaterialId);

        RawMaterialDescription entity = repository.findById(rawMaterialId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.description.not.found", rawMaterialId));

        ProductType productType = null;
        if (request.productTypeId().isPresent() && request.productTypeId().get() != null) {
            productType = productTypeRepository.findById(request.productTypeId().get())
                    .orElseThrow(() -> new ResourceNotFoundException("exception.product.type.not.found.by.id",
                            request.productTypeId().get()));
            if (!productType.getActive()) {
                throw new BusinessRuleException("exception.reference.data.inactive", productType.getName());
            }
        }

        RawMaterialDescription updated = RawMaterialDescriptionMapper.updateEntity(entity, request, productType);
        RawMaterialDescription saved = repository.saveAndFlush(updated);
        logger.debug("Description updated for raw material: {}", saved.getRawMaterialId());
        return RawMaterialDescriptionMapper.toResponse(saved);
    }

    public void delete(UUID rawMaterialId) {
        logger.info("Deleting description for raw material: {}", rawMaterialId);

        if (!repository.existsById(rawMaterialId)) {
            throw new ResourceNotFoundException("exception.description.not.found", rawMaterialId);
        }

        repository.deleteById(rawMaterialId);
        logger.debug("Description deleted for raw material: {}", rawMaterialId);
    }
}
