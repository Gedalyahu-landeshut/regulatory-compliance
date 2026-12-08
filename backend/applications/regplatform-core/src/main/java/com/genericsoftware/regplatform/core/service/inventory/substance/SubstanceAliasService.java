package com.genericsoftware.regplatform.core.service.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceAlias;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceAliasType;
import com.genericsoftware.regplatform.core.dto.inventory.substance.CreateSubstanceAliasRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceAliasResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceAliasTypeWithValuesResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.UpdateSubstanceAliasesRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceAliasMapper;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAliasRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceAliasTypeRepository;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing substance aliases.
 *
 * <p>
 * Handles business logic for linking substances to INCI ingredients through alias types. Supports many-to-many
 * relationships: each substance can have multiple aliases referencing different INCIs.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SubstanceAliasService {

    private final SubstanceAliasRepository substanceAliasRepository;
    private final SubstanceRepository substanceRepository;
    private final SubstanceAliasTypeRepository aliasTypeRepository;
    private final InciRepository inciRepository;

    /**
     * Adds an alias to a substance (many-to-many relationship).
     *
     * @param substanceId the substance ID
     * @param request containing substanceId, aliasTypeId, and inciId
     * @return the created alias response
     * @throws ResourceNotFoundException if substance, alias type, or INCI not found
     * @throws DuplicateResourceException if the alias already exists
     */
    public SubstanceAliasResponse addAlias(UUID substanceId, CreateSubstanceAliasRequest request) {
        log.info("Adding alias to substance {}: aliasTypeId={}, inciId={}", substanceId, request.aliasTypeId(),
                request.inciId());

        // Verify substance exists
        Substance substance = substanceRepository.findById(substanceId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId));

        // Verify alias type exists
        SubstanceAliasType aliasType = aliasTypeRepository.findById(request.aliasTypeId()).orElseThrow(
                () -> new ResourceNotFoundException("exception.alias.type.not.found.by.id", request.aliasTypeId()));

        // Verify INCI exists
        Inci inci = inciRepository.findById(request.inciId())
                .orElseThrow(() -> new ResourceNotFoundException("exception.inci.not.found.by.id", request.inciId()));

        // Check if alias already exists (prevent duplicates)
        if (substanceAliasRepository.existsBySubstanceIdAndAliasTypeIdAndInciId(substanceId, request.aliasTypeId(),
                request.inciId())) {
            throw new DuplicateResourceException("exception.substance.alias.duplicate");
        }

        // Create new alias
        SubstanceAlias alias = SubstanceAliasMapper.toEntity(request, substance, aliasType, inci);
        SubstanceAlias saved = substanceAliasRepository.save(alias);

        log.info("Successfully added alias {} to substance {}", saved.getId(), substanceId);
        return SubstanceAliasMapper.toResponse(saved);
    }

    /**
     * Retrieves all aliases for a substance.
     *
     * @param substanceId the substance ID
     * @return list of aliases
     * @throws ResourceNotFoundException if substance not found
     */
    @Transactional(readOnly = true)
    public List<SubstanceAliasResponse> getAliasesBySubstance(UUID substanceId) {
        log.debug("Retrieving aliases for substance {}", substanceId);

        // Verify substance exists
        if (!substanceRepository.existsById(substanceId)) {
            throw new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId);
        }

        List<SubstanceAlias> aliases = substanceAliasRepository.findBySubstanceId(substanceId);
        return SubstanceAliasMapper.toResponseList(aliases);
    }

    /**
     * Removes an alias from a substance.
     *
     * @param substanceId the substance ID
     * @param aliasId the alias ID
     * @throws ResourceNotFoundException if substance or alias not found
     */
    public void removeAlias(UUID substanceId, UUID aliasId) {
        log.info("Removing alias {} from substance {}", aliasId, substanceId);

        // Verify substance exists
        if (!substanceRepository.existsById(substanceId)) {
            throw new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId);
        }

        // Find alias and verify it belongs to the substance
        SubstanceAlias alias = substanceAliasRepository.findBySubstanceIdAndId(substanceId, aliasId).orElseThrow(
                () -> new ResourceNotFoundException("exception.substance.alias.not.found", aliasId, substanceId));

        substanceAliasRepository.delete(alias);
        log.info("Successfully removed alias {} from substance {}", aliasId, substanceId);
    }

    /**
     * Retrieves all alias types with their assigned INCI values for a substance.
     *
     * <p>
     * Returns all alias types from reference data, grouped with their assigned INCI values for the specified substance.
     * Alias types without any assignments will have an empty values list. Results are always sorted by alias type name
     * in ascending order.
     *
     * @param substanceId the substance ID
     * @param pageable pagination parameters (sort is ignored, always sorted by name ASC)
     * @return paginated list of alias types with their assigned INCI values (sorted by name)
     * @throws ResourceNotFoundException if substance not found
     */
    @Transactional(readOnly = true)
    public Page<SubstanceAliasTypeWithValuesResponse> getAllAliasTypesWithSubstanceValues(UUID substanceId,
            Pageable pageable) {
        log.debug("Retrieving all alias types with substance values for substance {}", substanceId);

        // Verify substance exists
        if (!substanceRepository.existsById(substanceId)) {
            throw new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId);
        }

        // Get all aliases for this substance and group by alias type ID
        List<SubstanceAlias> allAliases = substanceAliasRepository.findBySubstanceId(substanceId);
        Map<UUID, List<SubstanceAlias>> aliasesByType = allAliases.stream()
                .collect(java.util.stream.Collectors.groupingBy(alias -> alias.getAliasType().getId()));

        // Override any sort from pageable and always sort by name ASC
        Pageable sortedPageable = org.springframework.data.domain.PageRequest.of(pageable.getPageNumber(),
                pageable.getPageSize(),
                org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.ASC, "name"));

        // Get paginated alias types from reference data with fixed sorting
        Page<SubstanceAliasType> aliasTypesPage = aliasTypeRepository.findAll(sortedPageable);

        // Map each alias type to response with its assigned values
        List<SubstanceAliasTypeWithValuesResponse> responses = aliasTypesPage.getContent().stream()
                .map(aliasType -> SubstanceAliasMapper.toAliasTypeWithValuesResponse(aliasType,
                        aliasesByType.getOrDefault(aliasType.getId(), List.of())))
                .toList();

        log.debug("Retrieved {} alias types with values for substance {}", responses.size(), substanceId);
        return new PageImpl<>(responses, sortedPageable, aliasTypesPage.getTotalElements());
    }

    /**
     * Updates all aliases for a substance in bulk.
     *
     * <p>
     * This is an idempotent operation that replaces the complete set of alias assignments for a substance. Each
     * substance can have at most one INCI per alias type. Sending a null inciId removes the assignment for that type.
     * Returns the final state in the same format as the GET endpoint.
     *
     * @param substanceId the substance ID
     * @param request the desired final state of alias assignments
     * @param pageable pagination parameters for the response
     * @return paginated list of alias types with their values (final state)
     * @throws ResourceNotFoundException if substance not found
     */
    public Page<SubstanceAliasTypeWithValuesResponse> updateAllAliases(UUID substanceId,
            UpdateSubstanceAliasesRequest request, Pageable pageable) {
        log.info("Updating all aliases for substance {}: {} assignments", substanceId, request.assignments().size());

        // Verify substance exists
        Substance substance = substanceRepository.findById(substanceId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId));

        // Process each assignment in the request
        for (var assignment : request.assignments()) {
            UUID aliasTypeId = assignment.aliasTypeId();
            UUID inciId = assignment.inciId();

            // Find existing assignment for this substance + alias type
            var existing = substanceAliasRepository.findBySubstanceIdAndAliasTypeId(substanceId, aliasTypeId);

            if (inciId == null) {
                // NULL INCI = Remove assignment
                if (existing.isPresent()) {
                    log.debug("Removing alias type {} from substance {}", aliasTypeId, substanceId);
                    substanceAliasRepository.delete(existing.get());
                }
            } else {
                // Verify alias type exists
                SubstanceAliasType aliasType = aliasTypeRepository.findById(aliasTypeId).orElseThrow(
                        () -> new ResourceNotFoundException("exception.alias.type.not.found.by.id", aliasTypeId));

                // Verify INCI exists
                Inci inci = inciRepository.findById(inciId)
                        .orElseThrow(() -> new ResourceNotFoundException("exception.inci.not.found.by.id", inciId));

                if (existing.isPresent()) {
                    // UPDATE existing assignment (change INCI)
                    SubstanceAlias alias = existing.get();
                    log.debug("Updating alias type {} for substance {} to INCI {}", aliasTypeId, substanceId, inciId);
                    alias.setInci(inci);
                    substanceAliasRepository.save(alias);
                } else {
                    // CREATE new assignment
                    SubstanceAlias newAlias =
                            SubstanceAlias.builder().substance(substance).aliasType(aliasType).inci(inci).build();
                    log.debug("Creating new alias type {} for substance {} with INCI {}", aliasTypeId, substanceId,
                            inciId);
                    substanceAliasRepository.save(newAlias);
                }
            }
        }

        log.info("Successfully updated all aliases for substance {}", substanceId);

        // Return final state (same as GET endpoint)
        return getAllAliasTypesWithSubstanceValues(substanceId, pageable);
    }
}
