package com.genericsoftware.regplatform.core.service.referencedata;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUse;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUseCategory;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceRestrictionType;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceApplicationAndUseRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceApplicationAndUseResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceApplicationAndUseRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.exception.ValidationException;
import com.genericsoftware.regplatform.core.mapper.ApplicationMapper;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceApplicationAndUseRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRestrictionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing substance-specific reference data used in regulatory restrictions.
 *
 * <p>
 * Provides access to substance applicationsAndUses and uses, and restriction types for UI dropdowns and multi-selects.
 * For shared reference data (countries, languages), see SharedReferenceDataService. Reference data is cached on the
 * frontend for performance.
 * </p>
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class SubstanceReferenceDataService {

    private final SubstanceApplicationAndUseRepository substanceApplicationAndUseRepository;
    private final SubstanceRestrictionRepository substanceRestrictionRepository;

    /**
     * Retrieves all restriction types as enum values.
     *
     * <p>
     * Returns the restriction type enum values (LISTED, UNLISTED, REGULATED, FORBIDDEN, AUTHORIZED) as a simple string
     * list for UI dropdowns.
     *
     * @return list of restriction type names
     */
    public List<String> getRestrictionTypes() {
        log.debug("GET /reference-data/restriction-types");

        List<String> types = Arrays.stream(SubstanceRestrictionType.values()).map(Enum::name).toList();

        log.debug("Returning {} restriction types", types.size());
        return types;
    }

    /**
     * Retrieves all SubstanceApplicationsAndUses with optional filters.
     *
     * <p>
     * Supports filtering by category and/or name search. Returns all SubstanceApplicationsAndUses if no filters are
     * provided.
     *
     * @param search optional search term for filtering substanceApplicationsAndUses by name
     * @param category optional category filter
     * @return list of application responses
     */
    public List<SubstanceApplicationAndUseResponse> getSubstanceApplicationsAndUses(Optional<String> search,
            Optional<SubstanceApplicationAndUseCategory> category) {
        log.debug("GET /reference-data/substance-application-and-uses - Search: {}, Category: {}", search, category);

        List<SubstanceApplicationAndUseResponse> applications;

        if (category.isPresent() && search.isPresent()) {
            applications = ApplicationMapper.toResponseList(substanceApplicationAndUseRepository
                    .findByCategoryAndNameContainingIgnoreCase(category.get(), search.get()));
        } else if (category.isPresent()) {
            applications = ApplicationMapper
                    .toResponseList(substanceApplicationAndUseRepository.findByCategory(category.get()));
        } else if (search.isPresent()) {
            applications = ApplicationMapper
                    .toResponseList(substanceApplicationAndUseRepository.findByNameContainingIgnoreCase(search.get()));
        } else {
            applications = ApplicationMapper.toResponseList(substanceApplicationAndUseRepository.findAll());
        }

        log.debug("Found {} substanceApplicationsAndUses", applications.size());
        return applications;
    }

    // =====================================
    // SubstanceApplicationAndUse CRUD Operations
    // =====================================

    /**
     * Creates a new substance application and use.
     *
     * <p>
     * Validates name uniqueness before persisting.
     *
     * @param request the creation request
     * @return the created application response
     * @throws DuplicateResourceException if name already exists
     */
    @Transactional
    public SubstanceApplicationAndUseResponse createSubstanceApplicationAndUse(
            CreateSubstanceApplicationAndUseRequest request) {
        log.info("Creating substance application and use: {}", request.name());

        if (substanceApplicationAndUseRepository.existsByName(request.name())) {
            log.warn("Duplicate application name: {}", request.name());
            throw new DuplicateResourceException("exception.application.duplicate.name", request.name());
        }

        SubstanceApplicationAndUse entity = ApplicationMapper.toEntity(request);
        SubstanceApplicationAndUse saved = substanceApplicationAndUseRepository.save(entity);

        log.debug("Application created: {}", saved.getId());
        return ApplicationMapper.toResponse(saved);
    }

    /**
     * Finds a substance application and use by ID.
     *
     * @param id the application ID
     * @return the application response
     * @throws ResourceNotFoundException if application not found
     */
    public SubstanceApplicationAndUseResponse findSubstanceApplicationAndUseById(UUID id) {
        log.debug("Finding application by ID: {}", id);

        return substanceApplicationAndUseRepository.findById(id).map(ApplicationMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("exception.application.not.found.by.id", id));
    }

    /**
     * Finds a substance application and use by exact name.
     *
     * @param name the application name
     * @return the application response
     * @throws ResourceNotFoundException if application not found
     */
    public SubstanceApplicationAndUseResponse findSubstanceApplicationAndUseByName(String name) {
        log.debug("Finding application by name: {}", name);

        return substanceApplicationAndUseRepository.findByName(name).map(ApplicationMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("exception.application.not.found.by.name", name));
    }

    /**
     * Updates an existing substance application and use.
     *
     * <p>
     * Validates name uniqueness if name is being updated.
     *
     * @param id the application ID
     * @param request the update request with optional fields
     * @return the updated application response
     * @throws ResourceNotFoundException if application not found
     * @throws DuplicateResourceException if new name already exists
     * @throws ValidationException if name is blank, exceeds size limits (500 chars), or category is null
     */
    @Transactional
    public SubstanceApplicationAndUseResponse updateSubstanceApplicationAndUse(UUID id,
            UpdateSubstanceApplicationAndUseRequest request) {
        log.info("Updating application: {}", id);

        SubstanceApplicationAndUse entity = substanceApplicationAndUseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.application.not.found.by.id", id));

        // Validate and check for duplicate name if name is being updated
        if (request.name().isPresent()) {
            String newName = request.name().get();

            // Validate: name cannot be blank
            if (newName == null || newName.isBlank()) {
                throw new ValidationException("validation.application.name.required");
            }

            // Validate: name size limit (max 500 chars)
            if (newName.length() > 500) {
                throw new ValidationException("validation.application.name.size");
            }

            // Check duplicate
            if (substanceApplicationAndUseRepository.existsByNameAndIdNot(newName, id)) {
                throw new DuplicateResourceException("exception.application.duplicate.name", newName);
            }
        }

        // Validate category if provided (must not be null when present)
        if (request.category().isPresent() && request.category().get() == null) {
            throw new ValidationException("validation.application.category.required");
        }

        SubstanceApplicationAndUse updated = ApplicationMapper.updateEntity(entity, request);
        SubstanceApplicationAndUse saved = substanceApplicationAndUseRepository.save(updated);

        log.debug("Application updated: {}", saved.getId());
        return ApplicationMapper.toResponse(saved);
    }

    /**
     * Deletes a substance application and use by ID.
     *
     * <p>
     * Business rule: Cannot delete application if it is referenced by any substance restrictions.
     *
     * @param id the application ID
     * @throws ResourceNotFoundException if application not found
     * @throws BusinessRuleException if application is in use by restrictions
     */
    @Transactional
    public void deleteSubstanceApplicationAndUse(UUID id) {
        log.info("Deleting application: {}", id);

        SubstanceApplicationAndUse entity = substanceApplicationAndUseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.application.not.found.by.id", id));

        // Check if application is in use
        if (substanceRestrictionRepository.existsBySubstanceApplicationsAndUsesId(id)) {
            long usageCount = substanceRestrictionRepository.countBySubstanceApplicationsAndUsesId(id);
            log.warn("Cannot delete application {} - in use by {} restrictions", entity.getName(), usageCount);
            throw new BusinessRuleException("exception.application.in.use.cannot.delete", entity.getName(), usageCount);
        }

        substanceApplicationAndUseRepository.deleteById(id);
        log.debug("Application deleted: {}", id);
    }
}
