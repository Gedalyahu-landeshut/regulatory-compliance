package com.genericsoftware.regplatform.core.service.inventory.impurity;

import com.genericsoftware.regplatform.core.domain.inventory.impurity.Impurity;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityRestriction;
import com.genericsoftware.regplatform.core.domain.referencedata.impurity.RestrictionList;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUse;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.CreateImpurityRestrictionRequest;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ImpurityRestrictionResponse;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.UpdateImpurityRestrictionRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.inventory.ImpurityRestrictionMapper;
import com.genericsoftware.regplatform.core.repository.inventory.ImpurityRepository;
import com.genericsoftware.regplatform.core.repository.inventory.ImpurityRestrictionRepository;
import com.genericsoftware.regplatform.core.repository.inventory.ImpurityRestrictionSpecification;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceApplicationAndUseRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.RestrictionListRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing impurity restrictions.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ImpurityRestrictionService {

    private final ImpurityRestrictionRepository restrictionRepository;
    private final ImpurityRepository impurityRepository;
    private final RestrictionListRepository restrictionListRepository;
    private final SubstanceApplicationAndUseRepository applicationRepository;

    /**
     * Find all restrictions for a specific impurity with optional filters, pagination, and sorting.
     *
     * @param impurityId impurity unique identifier
     * @param restrictionListId optional restriction list filter
     * @param search optional search term for comment field (case-insensitive)
     * @param pageable pagination and sorting parameters
     * @return page of impurity restriction response DTOs
     */
    @Transactional(readOnly = true)
    public Page<ImpurityRestrictionResponse> findAllByImpurityId(UUID impurityId, Optional<UUID> restrictionListId,
            Optional<String> search, Pageable pageable) {
        log.debug("Finding restrictions - impurityId: {}, restrictionListId: {}, search: {}, pageable: {}", impurityId,
                restrictionListId, search, pageable);

        Specification<ImpurityRestriction> spec =
                ImpurityRestrictionSpecification.withFilters(impurityId, restrictionListId, search);

        Page<ImpurityRestriction> restrictionsPage = restrictionRepository.findAll(spec, pageable);

        log.debug("Found {} restrictions (page {} of {})", restrictionsPage.getNumberOfElements(),
                restrictionsPage.getNumber() + 1, restrictionsPage.getTotalPages());
        return restrictionsPage.map(ImpurityRestrictionMapper::toResponse);
    }

    /**
     * Find a specific restriction by ID.
     *
     * @param impurityId impurity unique identifier
     * @param restrictionId restriction unique identifier
     * @return impurity restriction response DTO
     * @throws ResourceNotFoundException if restriction not found or doesn't belong to impurity
     */
    @Transactional(readOnly = true)
    public ImpurityRestrictionResponse findById(UUID impurityId, UUID restrictionId) {
        log.debug("Finding restriction: impurityId={}, restrictionId={}", impurityId, restrictionId);
        ImpurityRestriction restriction = restrictionRepository.findById(restrictionId).orElseThrow(
                () -> new ResourceNotFoundException("exception.impurity.restriction.not.found.by.id", restrictionId));

        if (!restriction.getImpurity().getId().equals(impurityId)) {
            throw new ResourceNotFoundException("exception.impurity.restriction.not.found.by.id", restrictionId);
        }

        return ImpurityRestrictionMapper.toResponse(restriction);
    }

    /**
     * Create a new impurity restriction.
     *
     * @param impurityId impurity unique identifier
     * @param request creation request
     * @return created impurity restriction response DTO
     * @throws ResourceNotFoundException if impurity or restriction list not found
     * @throws DuplicateResourceException if restriction already exists for this impurity and restriction list
     */
    public ImpurityRestrictionResponse create(UUID impurityId, CreateImpurityRestrictionRequest request) {
        log.info("Creating restriction for impurity: {}, restrictionList: {}", impurityId, request.restrictionListId());

        // Validate impurity exists
        Impurity impurity = impurityRepository.findById(impurityId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.impurity.not.found.by.id", impurityId));

        // Validate restriction list exists
        RestrictionList restrictionList = restrictionListRepository.findById(request.restrictionListId())
                .orElseThrow(() -> new ResourceNotFoundException("exception.restriction.list.not.found.by.id",
                        request.restrictionListId()));

        // Check for duplicate
        if (restrictionRepository.existsByImpurityIdAndRestrictionListId(impurityId, request.restrictionListId())) {
            throw new DuplicateResourceException("exception.duplicate.impurity.restriction", impurity.getName(),
                    restrictionList.getName());
        }

        log.info("comment = {}", request.comment());
        // Validate and load applicationsAndUses
        List<SubstanceApplicationAndUse> applicationsAndUses = new ArrayList<>();
        if (request.applicationsAndUsesIds() != null && !request.applicationsAndUsesIds().isEmpty()) {
            log.info("applicationsAndUses = {}", request.applicationsAndUsesIds());
            applicationsAndUses = applicationRepository.findAllById(request.applicationsAndUsesIds());
            if (applicationsAndUses.size() != request.applicationsAndUsesIds().size()) {
                throw new ResourceNotFoundException("exception.application.not.found.by.id", "one or more");
            }
        }

        // Create restriction
        ImpurityRestriction restriction =
                ImpurityRestrictionMapper.toEntity(request, impurity, restrictionList, applicationsAndUses);
        ImpurityRestriction saved = restrictionRepository.save(restriction);
        log.info("Restriction created with id: {}", saved.getId());

        return ImpurityRestrictionMapper.toResponse(saved);
    }

    /**
     * Update an existing impurity restriction.
     *
     * @param impurityId impurity unique identifier
     * @param restrictionId restriction unique identifier
     * @param request update request
     * @return updated impurity restriction response DTO
     * @throws ResourceNotFoundException if restriction not found or doesn't belong to impurity
     */
    public ImpurityRestrictionResponse update(UUID impurityId, UUID restrictionId,
            UpdateImpurityRestrictionRequest request) {
        log.info("Updating restriction: impurityId={}, restrictionId={}", impurityId, restrictionId);

        ImpurityRestriction restriction = restrictionRepository.findById(restrictionId).orElseThrow(
                () -> new ResourceNotFoundException("exception.impurity.restriction.not.found.by.id", restrictionId));

        if (!restriction.getImpurity().getId().equals(impurityId)) {
            throw new ResourceNotFoundException("exception.impurity.restriction.not.found.by.id", restrictionId);
        }

        // Resolve applications if provided
        List<SubstanceApplicationAndUse> applications = null;
        if (request.applicationsAndUsesIds().isPresent()) {
            List<UUID> ids = request.applicationsAndUsesIds().get();
            if (ids == null || ids.isEmpty()) {
                applications = new ArrayList<>();
            } else {
                applications = applicationRepository.findAllById(ids);
                if (applications.size() != ids.size()) {
                    throw new ResourceNotFoundException("exception.application.not.found.by.id", "one or more");
                }
            }
        }

        ImpurityRestriction updated = ImpurityRestrictionMapper.updateEntity(restriction, request, applications);
        ImpurityRestriction saved = restrictionRepository.save(updated);
        log.info("Restriction updated: {}", restrictionId);

        return ImpurityRestrictionMapper.toResponse(saved);
    }

    /**
     * Delete an impurity restriction.
     *
     * @param impurityId impurity unique identifier
     * @param restrictionId restriction unique identifier
     * @throws ResourceNotFoundException if restriction not found or doesn't belong to impurity
     */
    public void delete(UUID impurityId, UUID restrictionId) {
        log.info("Deleting restriction: impurityId={}, restrictionId={}", impurityId, restrictionId);

        ImpurityRestriction restriction = restrictionRepository.findById(restrictionId).orElseThrow(
                () -> new ResourceNotFoundException("exception.impurity.restriction.not.found.by.id", restrictionId));

        if (!restriction.getImpurity().getId().equals(impurityId)) {
            throw new ResourceNotFoundException("exception.impurity.restriction.not.found.by.id", restrictionId);
        }

        restrictionRepository.deleteById(restrictionId);
        log.info("Restriction deleted: {}", restrictionId);
    }
}
