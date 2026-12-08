package com.genericsoftware.regplatform.core.service.referencedata;

import com.genericsoftware.regplatform.core.domain.referencedata.impurity.RestrictionList;
import com.genericsoftware.regplatform.core.dto.referencedata.impurity.CreateRestrictionListRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.impurity.RestrictionListResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.impurity.UpdateRestrictionListRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.RestrictionListMapper;
import com.genericsoftware.regplatform.core.repository.inventory.ImpurityRestrictionRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.RestrictionListRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service for managing impurity reference data (restriction lists).
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ImpurityReferenceDataService {

    private final RestrictionListRepository restrictionListRepository;
    private final ImpurityRestrictionRepository impurityRestrictionRepository;

    /**
     * Find all restriction lists with pagination.
     *
     * @param pageable pagination parameters
     * @return page of restriction list response DTOs
     */
    @Transactional(readOnly = true)
    public Page<RestrictionListResponse> findAllRestrictionLists(Pageable pageable) {
        log.debug("Finding all restriction lists with pageable: {}", pageable);
        return restrictionListRepository.findAll(pageable).map(RestrictionListMapper::toResponse);
    }

    /**
     * Find all restriction lists with optional search filter and pagination.
     *
     * @param search optional search term for filtering lists by name (case-insensitive)
     * @param pageable pagination information
     * @return a page of restriction list responses
     */
    @Transactional(readOnly = true)
    public Page<RestrictionListResponse> findAllRestrictionListsFiltered(Optional<String> search, Pageable pageable) {
        log.debug("Finding restriction lists with search: {} and pageable: {}", search.orElse(null), pageable);
        if (search.isPresent() && !search.get().isBlank()) {
            return restrictionListRepository.findByNameIgnoreCaseContaining(search.get(), pageable)
                    .map(RestrictionListMapper::toResponse);
        }
        return restrictionListRepository.findAll(pageable).map(RestrictionListMapper::toResponse);
    }

    /**
     * Find restriction list by ID.
     *
     * @param id restriction list UUID
     * @return restriction list response DTO
     * @throws ResourceNotFoundException if restriction list not found
     */
    @Transactional(readOnly = true)
    public RestrictionListResponse findRestrictionListById(java.util.UUID id) {
        log.debug("Finding restriction list by ID: {}", id);
        RestrictionList restrictionList = restrictionListRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.restriction.list.not.found.by.id", id));
        return RestrictionListMapper.toResponse(restrictionList);
    }

    /**
     * Find restriction list by name.
     *
     * @param name restriction list name
     * @return restriction list response DTO
     * @throws ResourceNotFoundException if restriction list not found
     */
    @Transactional(readOnly = true)
    public RestrictionListResponse findRestrictionListByName(String name) {
        log.debug("Finding restriction list by name: {}", name);
        RestrictionList restrictionList = restrictionListRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("exception.restriction.list.not.found.by.name", name));
        return RestrictionListMapper.toResponse(restrictionList);
    }

    /**
     * Create a new restriction list.
     *
     * @param request creation request
     * @return created restriction list response DTO
     * @throws DuplicateResourceException if restriction list name already exists
     */
    public RestrictionListResponse createRestrictionList(CreateRestrictionListRequest request) {
        log.info("Creating restriction list: {}", request.name());

        if (restrictionListRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("exception.duplicate.restriction.list.name", request.name());
        }

        RestrictionList restrictionList = RestrictionListMapper.toEntity(request);
        RestrictionList saved = restrictionListRepository.save(restrictionList);
        log.info("Restriction list created with ID: {} and name: {}", saved.getId(), saved.getName());

        return RestrictionListMapper.toResponse(saved);
    }

    /**
     * Update an existing restriction list.
     *
     * @param id restriction list UUID
     * @param request update request
     * @return updated restriction list response DTO
     * @throws ResourceNotFoundException if restriction list not found
     * @throws DuplicateResourceException if name already exists
     */
    public RestrictionListResponse updateRestrictionList(java.util.UUID id, UpdateRestrictionListRequest request) {
        log.info("Updating restriction list: {}", id);

        RestrictionList restrictionList = restrictionListRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.restriction.list.not.found.by.id", id));

        // Check for duplicate name if name is being updated
        if (request.name().isPresent() && restrictionListRepository.existsByNameAndIdNot(request.name().get(), id)) {
            throw new DuplicateResourceException("exception.duplicate.restriction.list.name", request.name().get());
        }

        RestrictionListMapper.updateEntity(restrictionList, request);
        RestrictionList updated = restrictionListRepository.save(restrictionList);
        log.info("Restriction list updated: {}", id);

        return RestrictionListMapper.toResponse(updated);
    }

    /**
     * Delete a restriction list.
     *
     * @param id restriction list UUID
     * @throws ResourceNotFoundException if restriction list not found
     * @throws ResourceInUseException if restriction list is in use
     */
    public void deleteRestrictionList(java.util.UUID id) {
        log.info("Deleting restriction list: {}", id);

        RestrictionList restrictionList = restrictionListRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.restriction.list.not.found.by.id", id));

        // Check if in use
        long usageCount = impurityRestrictionRepository.countByRestrictionListId(id);
        if (usageCount > 0) {
            throw new ResourceInUseException("exception.restriction.list.in.use", restrictionList.getName(),
                    usageCount);
        }

        restrictionListRepository.deleteById(id);
        log.info("Restriction list deleted: {}", id);
    }
}
