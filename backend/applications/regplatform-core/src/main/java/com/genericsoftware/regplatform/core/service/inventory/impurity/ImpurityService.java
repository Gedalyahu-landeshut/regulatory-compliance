package com.genericsoftware.regplatform.core.service.inventory.impurity;

import com.genericsoftware.regplatform.core.domain.inventory.impurity.Impurity;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityCasNumber;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityRestriction;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.CreateImpurityRequest;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ImpurityResponse;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ImpuritySearchCriteria;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.UpdateImpurityRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.inventory.ImpurityMapper;
import com.genericsoftware.regplatform.core.repository.ImpurityCasNumberRepository;
import com.genericsoftware.regplatform.core.repository.inventory.ImpurityRepository;
import com.genericsoftware.regplatform.core.repository.inventory.ImpurityRestrictionRepository;
import com.genericsoftware.regplatform.core.repository.inventory.ImpuritySpecification;
import com.genericsoftware.regplatform.core.repository.inventory.substance.CasNumberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing impurities.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ImpurityService {

    private final ImpurityRepository impurityRepository;
    private final ImpurityRestrictionRepository impurityRestrictionRepository;
    private final ImpurityCasNumberRepository impurityCasNumberRepository;
    private final CasNumberRepository casNumberRepository;

    /**
     * Find impurity by ID.
     *
     * @param id impurity unique identifier
     * @return impurity response DTO
     * @throws ResourceNotFoundException if impurity not found
     */
    @Transactional(readOnly = true)
    public ImpurityResponse findById(UUID id) {
        log.debug("Finding impurity by id: {}", id);
        Impurity impurity = impurityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.impurity.not.found.by.id", id));
        return ImpurityMapper.toResponse(impurity);
    }

    /**
     * Find all impurities with pagination.
     *
     * <p>
     * This method delegates to {@link #search(String, Pageable)} with null text to ensure consistent response structure
     * with restriction lists included.
     *
     * @param pageable pagination parameters
     * @return page of impurity response DTOs with restriction lists
     */
    @Transactional(readOnly = true)
    public Page<ImpurityResponse> findAll(Pageable pageable) {
        log.debug("Finding all impurities with pageable: {}", pageable);
        ImpuritySearchCriteria criteria = new ImpuritySearchCriteria(Optional.empty(), Optional.empty());
        return search(criteria, pageable);
    }

    /**
     * Search impurities by text across name, CAS number, and comment fields.
     *
     * <p>
     * This method returns impurities with their associated restriction lists (ID and name only). Uses optimized batch
     * fetching with LEFT JOIN FETCH to avoid N+1 query problems.
     *
     * @param criteria search criteria containing text and optional textOperator
     * @param pageable pagination parameters
     * @return page of matching impurity response DTOs with restriction list summaries
     */
    @Transactional(readOnly = true)
    public Page<ImpurityResponse> search(ImpuritySearchCriteria criteria, Pageable pageable) {
        log.debug("Searching impurities with criteria: {}", criteria);
        Specification<Impurity> spec = ImpuritySpecification.buildSearchSpec(criteria);
        Page<Impurity> impurities = impurityRepository.findAll(spec, pageable);

        // Handle empty results early
        if (impurities.isEmpty()) {
            return impurities.map(ImpurityMapper::toResponse);
        }

        // Extract all impurity IDs from the page
        List<UUID> impurityIds = impurities.getContent().stream().map(Impurity::getId).toList();

        // Batch fetch ALL restrictions with their restriction lists in ONE query using LEFT JOIN FETCH
        List<ImpurityRestriction> allRestrictions =
                impurityRestrictionRepository.findByImpurityIdInWithRestrictionList(impurityIds);

        // Group restrictions by impurity ID for O(1) lookup
        Map<UUID, List<ImpurityRestriction>> restrictionsByImpurity =
                allRestrictions.stream().collect(Collectors.groupingBy(ir -> ir.getImpurity().getId()));

        // Map to response DTOs with O(1) restriction lookup
        return impurities.map(impurity -> {
            List<ImpurityRestriction> restrictions = restrictionsByImpurity.getOrDefault(impurity.getId(), List.of());
            return ImpurityMapper.toResponseWithRestrictions(impurity, restrictions);
        });
    }

    /**
     * Create a new impurity.
     *
     * <p>
     * Validates that no duplicate CAS numbers exist within the request.
     *
     * @param request creation request
     * @return created impurity response DTO
     * @throws BusinessRuleException if duplicate CAS numbers found in request
     */
    public ImpurityResponse create(CreateImpurityRequest request) {
        log.info("Creating impurity: {}", request.name());

        // Validate no duplicate CAS numbers in the request
        validateNoDuplicateCasNumbers(request.casNumbers());

        Impurity impurity = ImpurityMapper.toEntity(request, casNumberRepository);
        Impurity saved = impurityRepository.save(impurity);

        // Manually save ImpurityCasNumber records (no cascade on relationship)
        if (!saved.getCasNumbers().isEmpty()) {
            saved.getCasNumbers().forEach(ic -> ic.setImpurity(saved));
            impurityCasNumberRepository.saveAll(saved.getCasNumbers());
        }

        log.info("Impurity created with id: {}", saved.getId());
        return ImpurityMapper.toResponse(saved);
    }

    /**
     * Update an existing impurity.
     *
     * <p>
     * Validates that no duplicate CAS numbers exist within the request.
     *
     * @param id impurity unique identifier
     * @param request update request
     * @return updated impurity response DTO
     * @throws ResourceNotFoundException if impurity not found
     * @throws BusinessRuleException if duplicate CAS numbers found in request
     */
    public ImpurityResponse update(UUID id, UpdateImpurityRequest request) {
        log.info("Updating impurity: {}", id);

        // Validate no duplicate CAS numbers in the request if CAS numbers are being updated
        request.casNumbers().ifPresent(this::validateNoDuplicateCasNumbers);

        Impurity impurity = impurityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.impurity.not.found.by.id", id));

        // If CAS numbers are being updated, manually delete removed ones (no cascade)
        request.casNumbers().ifPresent(newCasNumbers -> {
            if (newCasNumbers == null || newCasNumbers.isEmpty()) {
                // Delete all CAS number associations
                impurityCasNumberRepository.deleteAllByImpurityId(id);
                impurity.getCasNumbers().clear();
            } else {
                // Find and delete CAS numbers that are not in the new list
                List<ImpurityCasNumber> casToDelete = impurity.getCasNumbers().stream()
                        .filter(impurityCas -> !newCasNumbers.contains(impurityCas.getCasNumberValue())).toList();

                if (!casToDelete.isEmpty()) {
                    // Delete from database
                    impurityCasNumberRepository.deleteAll(casToDelete);
                    // Remove from collection
                    impurity.getCasNumbers().removeAll(casToDelete);
                }
            }
        });

        ImpurityMapper.updateEntity(impurity, request, casNumberRepository);

        // Manually save new ImpurityCasNumber records (no cascade)
        List<ImpurityCasNumber> unsavedCasNumbers =
                impurity.getCasNumbers().stream().filter(ic -> ic.getId() == null).toList();
        if (!unsavedCasNumbers.isEmpty()) {
            impurityCasNumberRepository.saveAll(unsavedCasNumbers);
        }

        Impurity updated = impurityRepository.save(impurity);
        log.info("Impurity updated: {}", id);
        return ImpurityMapper.toResponse(updated);
    }

    /**
     * Delete an impurity.
     *
     * <p>
     * This method first deletes all associated impurity restrictions to avoid foreign key constraint violations, then
     * deletes the impurity itself. Both operations are executed within the same transaction.
     *
     * @param id impurity unique identifier
     * @throws ResourceNotFoundException if impurity not found
     */
    public void delete(UUID id) {
        log.info("Deleting impurity: {}", id);
        if (!impurityRepository.existsById(id)) {
            throw new ResourceNotFoundException("exception.impurity.not.found.by.id", id);
        }

        // Delete associated restrictions first to avoid foreign key constraint violation
        log.debug("Deleting restrictions for impurity: {}", id);
        impurityRestrictionRepository.deleteAllByImpurityId(id);

        // Delete associated CAS numbers to avoid foreign key constraint violation
        log.debug("Deleting CAS numbers for impurity: {}", id);
        impurityCasNumberRepository.deleteAllByImpurityId(id);

        // Then delete the impurity
        impurityRepository.deleteById(id);
        log.info("Impurity deleted: {}", id);
    }

    /**
     * Validate that no duplicate CAS numbers exist within the provided list.
     *
     * @param casNumbers list of CAS numbers to validate
     * @throws BusinessRuleException if duplicate CAS numbers found
     */
    private void validateNoDuplicateCasNumbers(List<String> casNumbers) {
        if (casNumbers == null || casNumbers.isEmpty()) {
            return;
        }

        Set<String> uniqueCasNumbers = new HashSet<>(casNumbers);
        if (uniqueCasNumbers.size() < casNumbers.size()) {
            log.warn("Duplicate CAS numbers found in request: {}", casNumbers);
            throw new BusinessRuleException("exception.impurity.duplicate.cas.numbers");
        }
    }
}
