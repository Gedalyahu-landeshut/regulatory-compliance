package com.genericsoftware.regplatform.core.service.company;

import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.referencedata.company.CompanyType;
import com.genericsoftware.regplatform.core.dto.company.CompanyResponse;
import com.genericsoftware.regplatform.core.dto.company.CompanySearchCriteria;
import com.genericsoftware.regplatform.core.dto.company.CreateCompanyRequest;
import com.genericsoftware.regplatform.core.dto.company.UpdateCompanyRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.company.CompanyMapper;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.company.CompanyTypeRepository;
import com.genericsoftware.regplatform.core.repository.specification.CompanySpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing companies.
 *
 * <p>
 * Provides CRUD operations and search functionality for companies.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CompanyService {

    private final CompanyRepository repository;
    private final CompanyTypeRepository companyTypeRepository;

    /**
     * Creates a new company.
     *
     * @param request the create request
     * @return the created company response
     * @throws DuplicateResourceException if a company with the same name or code already exists
     * @throws ResourceNotFoundException if the subsidiaryOfId or any companyTypeId references a non-existent entity
     */
    public CompanyResponse create(CreateCompanyRequest request) {
        log.info("Creating new company with name: {}", request.name());

        if (repository.existsByNameIgnoreCase(request.name())) {
            log.warn("Company with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.duplicate.company.name", request.name());
        }

        if (request.companyCode() != null && !request.companyCode().isBlank()
                && repository.existsByCompanyCode(request.companyCode())) {
            log.warn("Company with code already exists: {}", request.companyCode());
            throw new DuplicateResourceException("exception.duplicate.company.code", request.companyCode());
        }

        String subsidiaryOfName = null;
        if (request.isSubsidiary() && request.subsidiaryOfId() != null) {
            Company parent = repository.findById(request.subsidiaryOfId()).orElseThrow(() -> {
                log.warn("Parent company not found with ID: {}", request.subsidiaryOfId());
                return new ResourceNotFoundException("exception.company.subsidiary.not.found",
                        request.subsidiaryOfId());
            });
            subsidiaryOfName = parent.getName();
        }

        Set<CompanyType> resolvedTypes = resolveCompanyTypes(request.companyTypeIds());
        Company entity = CompanyMapper.toEntity(request, resolvedTypes);
        Company saved = repository.save(entity);

        log.info("Company created with ID: {}", saved.getId());
        return CompanyMapper.toResponse(saved, subsidiaryOfName);
    }

    /**
     * Retrieves a company by ID.
     *
     * @param id the company ID
     * @return the company response
     * @throws ResourceNotFoundException if the company is not found
     */
    @Transactional(readOnly = true)
    public CompanyResponse findById(UUID id) {
        log.debug("Fetching company with ID: {}", id);

        Company entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Company not found with ID: {}", id);
            return new ResourceNotFoundException("exception.company.not.found.by.id", id);
        });

        String subsidiaryOfName = resolveParentName(entity.getSubsidiaryOfId());
        return CompanyMapper.toResponse(entity, subsidiaryOfName);
    }

    /**
     * Searches companies with criteria and pagination.
     *
     * @param criteria the search criteria
     * @param pageable the pagination information
     * @return a page of company responses
     */
    @Transactional(readOnly = true)
    public Page<CompanyResponse> search(CompanySearchCriteria criteria, Pageable pageable) {
        log.debug("Searching companies with criteria: {}, pagination: {}", criteria, pageable);

        Page<Company> page = repository.findAll(CompanySpecification.bySearchCriteria(criteria), pageable);

        // Batch-resolve parent names
        Set<UUID> parentIds = page.getContent().stream().map(Company::getSubsidiaryOfId).filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<UUID, String> parentNames = Map.of();
        if (!parentIds.isEmpty()) {
            parentNames = repository.findByIdIn(parentIds).stream()
                    .collect(Collectors.toMap(Company::getId, Company::getName));
        }

        Map<UUID, String> finalParentNames = parentNames;
        return page.map(entity -> CompanyMapper.toResponse(entity,
                entity.getSubsidiaryOfId() != null ? finalParentNames.get(entity.getSubsidiaryOfId()) : null));
    }

    /**
     * Updates a company.
     *
     * @param id the company ID
     * @param request the update request
     * @return the updated company response
     * @throws ResourceNotFoundException if the company is not found
     * @throws DuplicateResourceException if the new name or code already exists
     */
    public CompanyResponse update(UUID id, UpdateCompanyRequest request) {
        log.info("Updating company with ID: {}", id);

        Company entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Company not found with ID: {}", id);
            return new ResourceNotFoundException("exception.company.not.found.by.id", id);
        });

        // Validate name uniqueness if changing
        request.name().ifPresent(name -> {
            if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
                log.warn("Company with name already exists: {}", name);
                throw new DuplicateResourceException("exception.duplicate.company.name", name);
            }
        });

        // Validate company code uniqueness if changing
        request.companyCode().ifPresent(code -> {
            if (code != null && !code.isBlank() && repository.existsByCompanyCodeAndIdNot(code, id)) {
                log.warn("Company with code already exists: {}", code);
                throw new DuplicateResourceException("exception.duplicate.company.code", code);
            }
        });

        // Prevent self-subsidiary
        request.subsidiaryOfId().ifPresent(parentId -> {
            if (parentId != null && parentId.equals(id)) {
                log.warn("Company cannot be its own subsidiary: {}", id);
                throw new DuplicateResourceException("exception.company.circular.subsidiary", id);
            }
            if (parentId != null && !repository.existsById(parentId)) {
                log.warn("Parent company not found with ID: {}", parentId);
                throw new ResourceNotFoundException("exception.company.subsidiary.not.found", parentId);
            }
        });

        // Resolve types only if companyTypeIds is present in the request
        Set<CompanyType> resolvedTypes = null;
        if (request.companyTypeIds().isPresent()) {
            resolvedTypes = resolveCompanyTypes(request.companyTypeIds().get());
        }

        CompanyMapper.updateEntity(request, entity, resolvedTypes);
        Company updated = repository.save(entity);

        String subsidiaryOfName = resolveParentName(updated.getSubsidiaryOfId());

        log.info("Company updated with ID: {}", id);
        return CompanyMapper.toResponse(updated, subsidiaryOfName);
    }

    /**
     * Deletes a company by ID.
     *
     * @param id the company ID
     * @throws ResourceNotFoundException if the company is not found
     */
    public void delete(UUID id) {
        log.info("Deleting company with ID: {}", id);

        if (!repository.existsById(id)) {
            log.warn("Company not found with ID: {}", id);
            throw new ResourceNotFoundException("exception.company.not.found.by.id", id);
        }

        repository.deleteById(id);
        log.info("Company deleted with ID: {}", id);
    }

    private String resolveParentName(UUID subsidiaryOfId) {
        if (subsidiaryOfId == null) {
            return null;
        }
        return repository.findById(subsidiaryOfId).map(Company::getName).orElse(null);
    }

    private Set<CompanyType> resolveCompanyTypes(Set<UUID> typeIds) {
        if (typeIds == null || typeIds.isEmpty()) {
            return new HashSet<>();
        }
        List<CompanyType> found = companyTypeRepository.findAllById(typeIds);
        if (found.size() != typeIds.size()) {
            Set<UUID> foundIds = found.stream().map(CompanyType::getId).collect(Collectors.toSet());
            UUID missingId = typeIds.stream().filter(id -> !foundIds.contains(id)).findFirst().orElseThrow();
            log.warn("Company type not found with ID: {}", missingId);
            throw new ResourceNotFoundException("exception.company.type.not.found.by.id", missingId);
        }
        return new HashSet<>(found);
    }
}
