package com.genericsoftware.regplatform.core.service.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceAliasType;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceAliasTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceAliasTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceAliasTypeRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.substance.SubstanceAliasTypeMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceAliasTypeRepository;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing SubstanceAliasType entities.
 *
 * <p>
 * Provides CRUD operations for alias types with proper validation and exception handling.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SubstanceAliasTypeService {

    private final SubstanceAliasTypeRepository repository;

    /**
     * Creates a new alias type.
     *
     * @param request the create request
     * @return the created alias type response
     * @throws DuplicateResourceException if an alias type with the same name already exists
     */
    public SubstanceAliasTypeResponse create(CreateSubstanceAliasTypeRequest request) {
        log.info("Creating new alias type with name: {}", request.name());

        if (repository.existsByName(request.name())) {
            log.warn("Alias type with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.alias.type.name.already.exists", request.name());
        }

        SubstanceAliasType entity = SubstanceAliasTypeMapper.toEntity(request);
        SubstanceAliasType saved = repository.save(entity);

        log.info("Alias type created with ID: {}", saved.getId());
        return SubstanceAliasTypeMapper.toResponse(saved);
    }

    /**
     * Retrieves an alias type by ID.
     *
     * @param id the alias type ID
     * @return the alias type response
     * @throws ResourceNotFoundException if the alias type is not found
     */
    @Transactional(readOnly = true)
    public SubstanceAliasTypeResponse getById(UUID id) {
        log.debug("Fetching alias type with ID: {}", id);

        SubstanceAliasType entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Alias type not found with ID: {}", id);
            return new ResourceNotFoundException("exception.alias.type.not.found.by.id", id);
        });

        return SubstanceAliasTypeMapper.toResponse(entity);
    }

    /**
     * Retrieves all alias types with pagination.
     *
     * @param pageable the pagination information
     * @return a page of alias type responses
     */
    @Transactional(readOnly = true)
    public Page<SubstanceAliasTypeResponse> getAll(Pageable pageable) {
        log.debug("Fetching alias types with pagination: {}", pageable);
        return repository.findAll(pageable).map(SubstanceAliasTypeMapper::toResponse);
    }

    /**
     * Retrieves all alias types with optional search filter and pagination.
     *
     * @param search optional search term for filtering types by name (case-insensitive)
     * @param pageable the pagination information
     * @return a page of alias type responses
     */
    @Transactional(readOnly = true)
    public Page<SubstanceAliasTypeResponse> getAllFiltered(Optional<String> search, Pageable pageable) {
        log.debug("Fetching alias types with search: {} and pagination: {}", search.orElse(null), pageable);
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByNameIgnoreCaseContaining(search.get(), pageable)
                    .map(SubstanceAliasTypeMapper::toResponse);
        }
        return repository.findAll(pageable).map(SubstanceAliasTypeMapper::toResponse);
    }

    /**
     * Updates an alias type.
     *
     * @param id the alias type ID
     * @param request the update request
     * @return the updated alias type response
     * @throws ResourceNotFoundException if the alias type is not found
     */
    public SubstanceAliasTypeResponse update(UUID id, UpdateSubstanceAliasTypeRequest request) {
        log.info("Updating alias type with ID: {}", id);

        SubstanceAliasType entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Alias type not found with ID: {}", id);
            return new ResourceNotFoundException("exception.alias.type.not.found.by.id", id);
        });

        SubstanceAliasTypeMapper.updateEntity(request, entity);
        SubstanceAliasType updated = repository.save(entity);

        log.info("Alias type updated with ID: {}", id);
        return SubstanceAliasTypeMapper.toResponse(updated);
    }

    /**
     * Deletes an alias type.
     *
     * @param id the alias type ID
     * @throws ResourceNotFoundException if the alias type is not found
     */
    public void delete(UUID id) {
        log.info("Deleting alias type with ID: {}", id);

        if (!repository.existsById(id)) {
            log.warn("Alias type not found with ID: {}", id);
            throw new ResourceNotFoundException("exception.alias.type.not.found.by.id", id);
        }

        repository.deleteById(id);
        log.info("Alias type deleted with ID: {}", id);
    }
}
