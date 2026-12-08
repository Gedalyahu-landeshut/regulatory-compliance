package com.genericsoftware.regplatform.core.service.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceAllergenGroup;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceAllergenGroupResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceAllergenGroupRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceAllergenGroupRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.substance.SubstanceAllergenGroupMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceAllergenGroupRepository;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing SubstanceAllergenGroup entities.
 *
 * <p>
 * Provides CRUD operations for allergen groups with proper validation and exception handling.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SubstanceAllergenGroupService {

    private final SubstanceAllergenGroupRepository repository;

    /**
     * Creates a new allergen group.
     *
     * @param request the create request
     * @return the created allergen group response
     * @throws DuplicateResourceException if an allergen group with the same name already exists
     */
    public SubstanceAllergenGroupResponse create(CreateSubstanceAllergenGroupRequest request) {
        log.info("Creating new allergen group with name: {}", request.name());

        if (repository.existsByName(request.name())) {
            log.warn("Allergen group with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.allergen.group.name.already.exists", request.name());
        }

        SubstanceAllergenGroup entity = SubstanceAllergenGroupMapper.toEntity(request);
        SubstanceAllergenGroup saved = repository.save(entity);

        log.info("Allergen group created with ID: {}", saved.getId());
        return SubstanceAllergenGroupMapper.toResponse(saved);
    }

    /**
     * Retrieves an allergen group by ID.
     *
     * @param id the allergen group ID
     * @return the allergen group response
     * @throws ResourceNotFoundException if the allergen group is not found
     */
    @Transactional(readOnly = true)
    public SubstanceAllergenGroupResponse getById(UUID id) {
        log.debug("Fetching allergen group with ID: {}", id);

        SubstanceAllergenGroup entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Allergen group not found with ID: {}", id);
            return new ResourceNotFoundException("exception.allergen.group.not.found.by.id", id);
        });

        return SubstanceAllergenGroupMapper.toResponse(entity);
    }

    /**
     * Retrieves all allergen groups with pagination.
     *
     * @param pageable the pagination information
     * @return a page of allergen group responses
     */
    @Transactional(readOnly = true)
    public Page<SubstanceAllergenGroupResponse> getAll(Pageable pageable) {
        log.debug("Fetching allergen groups with pagination: {}", pageable);
        return repository.findAll(pageable).map(SubstanceAllergenGroupMapper::toResponse);
    }

    /**
     * Retrieves all allergen groups with optional search filter and pagination.
     *
     * @param search optional search term for filtering groups by name (case-insensitive)
     * @param pageable the pagination information
     * @return a page of allergen group responses
     */
    @Transactional(readOnly = true)
    public Page<SubstanceAllergenGroupResponse> getAllFiltered(Optional<String> search, Pageable pageable) {
        log.debug("Fetching allergen groups with search: {} and pagination: {}", search.orElse(null), pageable);
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByNameIgnoreCaseContaining(search.get(), pageable)
                    .map(SubstanceAllergenGroupMapper::toResponse);
        }
        return repository.findAll(pageable).map(SubstanceAllergenGroupMapper::toResponse);
    }

    /**
     * Updates an allergen group.
     *
     * @param id the allergen group ID
     * @param request the update request
     * @return the updated allergen group response
     * @throws ResourceNotFoundException if the allergen group is not found
     */
    public SubstanceAllergenGroupResponse update(UUID id, UpdateSubstanceAllergenGroupRequest request) {
        log.info("Updating allergen group with ID: {}", id);

        SubstanceAllergenGroup entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Allergen group not found with ID: {}", id);
            return new ResourceNotFoundException("exception.allergen.group.not.found.by.id", id);
        });

        SubstanceAllergenGroupMapper.updateEntity(request, entity);
        SubstanceAllergenGroup updated = repository.save(entity);

        log.info("Allergen group updated with ID: {}", id);
        return SubstanceAllergenGroupMapper.toResponse(updated);
    }

    /**
     * Deletes an allergen group.
     *
     * @param id the allergen group ID
     * @throws ResourceNotFoundException if the allergen group is not found
     */
    public void delete(UUID id) {
        log.info("Deleting allergen group with ID: {}", id);

        if (!repository.existsById(id)) {
            log.warn("Allergen group not found with ID: {}", id);
            throw new ResourceNotFoundException("exception.allergen.group.not.found.by.id", id);
        }

        repository.deleteById(id);
        log.info("Allergen group deleted with ID: {}", id);
    }
}
