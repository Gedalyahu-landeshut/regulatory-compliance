package com.genericsoftware.regplatform.core.service.referencedata.company;

import com.genericsoftware.regplatform.core.domain.referencedata.company.CompanyType;
import com.genericsoftware.regplatform.core.dto.referencedata.company.CompanyTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.company.CreateCompanyTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.company.UpdateCompanyTypeRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.company.CompanyTypeMapper;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.company.CompanyTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing CompanyType reference data.
 *
 * <p>
 * Provides CRUD operations for company types. Prevents deletion of types that are assigned to companies.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CompanyTypeService {

    private final CompanyTypeRepository repository;
    private final CompanyRepository companyRepository;

    /**
     * Creates a new company type.
     *
     * @param request the create request
     * @return the created company type response
     * @throws DuplicateResourceException if a company type with the same name already exists
     */
    public CompanyTypeResponse create(CreateCompanyTypeRequest request) {
        log.info("Creating new company type: {}", request.name());

        if (repository.existsByNameIgnoreCase(request.name())) {
            log.warn("Company type with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.company.type.name.already.exists", request.name());
        }

        CompanyType saved = repository.save(CompanyTypeMapper.toEntity(request));
        log.info("Company type created with ID: {}", saved.getId());
        return CompanyTypeMapper.toResponse(saved);
    }

    /**
     * Retrieves a company type by ID.
     *
     * @param id the company type ID
     * @return the company type response
     * @throws ResourceNotFoundException if the company type is not found
     */
    @Transactional(readOnly = true)
    public CompanyTypeResponse findById(UUID id) {
        return CompanyTypeMapper.toResponse(getEntityById(id));
    }

    /**
     * Retrieves all company types with optional search filter and pagination.
     *
     * @param search optional search term for filtering by name (case-insensitive)
     * @param pageable the pagination information
     * @return a page of company type responses
     */
    @Transactional(readOnly = true)
    public Page<CompanyTypeResponse> findAll(Optional<String> search, Pageable pageable) {
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByNameContainingIgnoreCase(search.get(), pageable).map(CompanyTypeMapper::toResponse);
        }
        return repository.findAll(pageable).map(CompanyTypeMapper::toResponse);
    }

    /**
     * Retrieves all active company types.
     *
     * @return list of active company type responses
     */
    @Transactional(readOnly = true)
    public List<CompanyTypeResponse> findAllActive() {
        return CompanyTypeMapper.toResponseList(repository.findAllByActiveTrue());
    }

    /**
     * Updates a company type.
     *
     * @param id the company type ID
     * @param request the update request
     * @return the updated company type response
     * @throws ResourceNotFoundException if the company type is not found
     * @throws DuplicateResourceException if the new name already exists for another type
     */
    public CompanyTypeResponse update(UUID id, UpdateCompanyTypeRequest request) {
        log.info("Updating company type with ID: {}", id);

        CompanyType entity = getEntityById(id);

        request.name().ifPresent(name -> {
            if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
                log.warn("Company type with name already exists: {}", name);
                throw new DuplicateResourceException("exception.company.type.name.already.exists", name);
            }
        });

        CompanyTypeMapper.updateEntity(request, entity);
        CompanyType updated = repository.save(entity);
        log.info("Company type updated with ID: {}", id);
        return CompanyTypeMapper.toResponse(updated);
    }

    /**
     * Deletes a company type by ID.
     *
     * <p>
     * Deletion is prevented if the type is assigned to any company. Use deactivation ({@code active = false}) instead
     * to hide types without breaking existing assignments.
     *
     * @param id the company type ID
     * @throws ResourceNotFoundException if the company type is not found
     * @throws ResourceInUseException if the company type is assigned to one or more companies
     */
    public void delete(UUID id) {
        log.info("Deleting company type with ID: {}", id);

        CompanyType entity = getEntityById(id);

        if (companyRepository.existsByCompanyTypes_Id(id)) {
            log.warn("Company type '{}' is in use and cannot be deleted", entity.getName());
            throw new ResourceInUseException("exception.company.type.in.use", entity.getName());
        }

        repository.deleteById(id);
        log.info("Company type deleted with ID: {}", id);
    }

    private CompanyType getEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Company type not found with ID: {}", id);
            return new ResourceNotFoundException("exception.company.type.not.found.by.id", id);
        });
    }
}
