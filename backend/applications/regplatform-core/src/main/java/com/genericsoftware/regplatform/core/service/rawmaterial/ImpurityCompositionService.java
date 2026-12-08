package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.ImpurityComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.RawMaterialComposition;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.Impurity;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.CreateImpurityCompositionRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.ImpurityCompositionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.UpdateImpurityCompositionRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.ImpurityCompositionMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.ImpurityCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialCompositionRepository;
import com.genericsoftware.regplatform.core.repository.inventory.ImpurityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for managing impurity compositions within raw material composition versions.
 *
 * <p>
 * Handles CRUD operations for impurity entries, including:
 * <ul>
 * <li>Adding impurities to composition versions with duplicate prevention</li>
 * <li>Retrieving impurity entries with optional pagination</li>
 * <li>Updating concentration data and comments</li>
 * <li>Deleting impurity entries</li>
 * </ul>
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ImpurityCompositionService {

    private final ImpurityCompositionRepository impurityCompositionRepository;
    private final RawMaterialCompositionRepository compositionRepository;
    private final ImpurityRepository impurityRepository;

    /**
     * Add an impurity to a composition version.
     *
     * <p>
     * Validates that:
     * <ul>
     * <li>The composition exists</li>
     * <li>The impurity exists in the reference table</li>
     * <li>The impurity is not already added to this composition</li>
     * </ul>
     *
     * @param compositionId the composition version ID
     * @param request the create request with impurity and concentration data
     * @param createdBy the username of the user creating the entry
     * @return response DTO with created impurity composition
     * @throws ResourceNotFoundException if composition or impurity not found
     * @throws DuplicateResourceException if impurity already exists in composition
     */
    public ImpurityCompositionResponse addImpurityToComposition(UUID compositionId,
            CreateImpurityCompositionRequest request, String createdBy) {
        log.info("Adding impurity {} to composition {}", request.impurityId(), compositionId);

        RawMaterialComposition composition = compositionRepository.findById(compositionId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.raw.material.composition.not.found.by.id",
                        compositionId));

        Impurity impurity = impurityRepository.findById(request.impurityId()).orElseThrow(
                () -> new ResourceNotFoundException("exception.impurity.not.found.by.id", request.impurityId()));

        // Check for duplicate
        if (impurityCompositionRepository.existsByCompositionIdAndImpurityId(compositionId, request.impurityId())) {
            log.warn("Impurity {} already exists in composition {}", request.impurityId(), compositionId);
            throw new DuplicateResourceException("exception.impurity.composition.duplicate", impurity.getName());
        }

        ImpurityComposition entity = ImpurityCompositionMapper.toEntity(request, composition, impurity);
        ImpurityComposition saved = impurityCompositionRepository.save(entity);

        log.info("Impurity composition added with ID: {}", saved.getId());
        return ImpurityCompositionMapper.toResponse(saved);
    }

    /**
     * Get all impurities for a composition version (paginated).
     *
     * @param compositionId the composition version ID
     * @param pageable pagination parameters
     * @return page of impurity compositions
     * @throws ResourceNotFoundException if composition not found
     */
    @Transactional(readOnly = true)
    public Page<ImpurityCompositionResponse> getImpuritiesByComposition(UUID compositionId, Pageable pageable) {
        log.info("Fetching impurities for composition {} with pagination {}", compositionId, pageable);

        // Verify composition exists
        if (!compositionRepository.existsById(compositionId)) {
            throw new ResourceNotFoundException("exception.raw.material.composition.not.found.by.id", compositionId);
        }

        List<ImpurityComposition> allImpurities = impurityCompositionRepository.findByCompositionId(compositionId);

        // Manual pagination
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), allImpurities.size());
        List<ImpurityComposition> pageContent = allImpurities.subList(start, end);

        List<ImpurityCompositionResponse> responses = ImpurityCompositionMapper.toResponseList(pageContent);
        return new PageImpl<>(responses, pageable, allImpurities.size());
    }

    /**
     * Get a single impurity composition entry by ID.
     *
     * @param id the impurity composition ID
     * @return response DTO
     * @throws ResourceNotFoundException if not found
     */
    @Transactional(readOnly = true)
    public ImpurityCompositionResponse getImpurityCompositionById(UUID id) {
        log.info("Fetching impurity composition with ID: {}", id);

        ImpurityComposition entity = impurityCompositionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.impurity.composition.not.found.by.id", id));

        return ImpurityCompositionMapper.toResponse(entity);
    }

    /**
     * Update an impurity composition entry.
     *
     * <p>
     * Allows partial updates to concentration data and comment. The impurity reference itself cannot be changed.
     *
     * @param id the impurity composition ID
     * @param request the update request with optional fields
     * @param modifiedBy the username of the user making the update
     * @return updated response DTO
     * @throws ResourceNotFoundException if not found
     */
    public ImpurityCompositionResponse updateImpurityComposition(UUID id, UpdateImpurityCompositionRequest request,
            String modifiedBy) {
        log.info("Updating impurity composition {}", id);

        ImpurityComposition entity = impurityCompositionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.impurity.composition.not.found.by.id", id));

        ImpurityCompositionMapper.updateEntity(entity, request);
        ImpurityComposition updated = impurityCompositionRepository.save(entity);

        log.info("Impurity composition {} updated", id);
        return ImpurityCompositionMapper.toResponse(updated);
    }

    /**
     * Delete an impurity composition entry.
     *
     * @param id the impurity composition ID
     * @throws ResourceNotFoundException if not found
     */
    public void deleteImpurityComposition(UUID id) {
        log.info("Deleting impurity composition {}", id);

        if (!impurityCompositionRepository.existsById(id)) {
            throw new ResourceNotFoundException("exception.impurity.composition.not.found.by.id", id);
        }

        impurityCompositionRepository.deleteById(id);
        log.info("Impurity composition {} deleted", id);
    }

    /**
     * Delete all impurity entries for a composition (internal use). Called when a composition version is deleted.
     *
     * @param compositionId the composition version ID
     */
    public void deleteByCompositionId(UUID compositionId) {
        log.info("Deleting all impurity compositions for composition {}", compositionId);
        impurityCompositionRepository.deleteByCompositionId(compositionId);
    }
}
