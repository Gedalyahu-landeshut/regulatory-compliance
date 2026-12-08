package com.genericsoftware.regplatform.core.service.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.CasNumber;
import com.genericsoftware.regplatform.core.domain.inventory.substance.EinecsNumber;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceIdentifier;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceAllergenGroupAssignment;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceClassAssignment;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceFamilyAssignment;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceFunctionAssignment;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceFunctionInventoryAssignment;
import com.genericsoftware.regplatform.core.dto.inventory.substance.CreateSubstanceRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceAllergenGroupAssignmentResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceClassAssignmentResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceFamilyAssignmentResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceFunctionInventoryAssignmentResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceFunctionResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceIdentifierRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.UpdateSubstanceRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceAllergenGroupAssignmentMapper;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceClassAssignmentMapper;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceFamilyAssignmentMapper;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceFunctionAssignmentMapper;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceFunctionInventoryAssignmentMapper;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceMapper;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.CasNumberRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.EinecsNumberRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAllergenGroupAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceClassAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceFamilyAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceFunctionAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceFunctionInventoryAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupCompositionRepository;
import com.genericsoftware.regplatform.core.repository.specification.SubstanceSpecification;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceSearchCriteria;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SubstanceService {
    private final SubstanceRepository substanceRepository;
    private final InciRepository inciRepository;
    private final CasNumberRepository casNumberRepository;
    private final EinecsNumberRepository einecsNumberRepository;
    private final SubstanceClassAssignmentRepository classRepository;
    private final SubstanceFamilyAssignmentRepository familyRepository;
    private final SubstanceAllergenGroupAssignmentRepository allergenGroupRepository;
    private final SubstanceFunctionAssignmentRepository functionRepository;
    private final SubstanceFunctionInventoryAssignmentRepository functionInventoryRepository;
    private final SubstanceFunctionAssignmentMapper functionAssignmentMapper;
    private final SubstanceFunctionInventoryAssignmentMapper functionInventoryAssignmentMapper;

    /**
     * Fronts {@code fk_multisourcing_group_composition_substance ... ON DELETE RESTRICT} so {@link #delete(UUID)} can
     * refuse readably instead of letting an integrity error surface (MP-701).
     */
    private final MultisourcingGroupCompositionRepository multisourcingGroupCompositionRepository;

    public SubstanceResponse create(CreateSubstanceRequest request) {
        log.info("Creating Substance with EU name: {} and US name: {}", request.euName(), request.usName());

        Inci euInci = inciRepository.findByName(request.euName()).orElseThrow(
                () -> new ResourceNotFoundException("exception.inci.not.found.for.euname", request.euName()));

        Inci usInci = inciRepository.findByName(request.usName()).orElseThrow(
                () -> new ResourceNotFoundException("exception.inci.not.found.for.usname", request.usName()));

        // Check if a substance with this EU/US name combination already exists
        if (substanceRepository.existsByEuNameIdAndUsNameId(euInci.getId(), usInci.getId())) {
            log.warn("Attempt to create duplicate substance: EU name: {}, US name: {}", request.euName(),
                    request.usName());
            throw new DuplicateResourceException("exception.duplicate.substance.eu.us.name", request.euName(),
                    request.usName());
        }

        Substance substance = SubstanceMapper.toEntity(request, euInci, usInci);

        // Process identifiers with collections
        processIdentifiers(substance, request.identifiers());

        Substance savedSubstance = substanceRepository.save(substance);

        log.debug("Substance created: {}", savedSubstance.getId());
        return buildSubstanceResponse(savedSubstance);
    }

    @Transactional(readOnly = true)
    public SubstanceResponse findById(UUID id) {
        return substanceRepository.findById(id).map(this::buildSubstanceResponse)
                .orElseThrow(() -> new ResourceNotFoundException("exception.substance.not.found.by.id", id));
    }

    @Transactional(readOnly = true)
    public Page<SubstanceResponse> findAll(Pageable pageable) {
        // Transform sort fields before querying
        Pageable transformedPageable = transformSortFields(pageable);

        // Step 1: Execute paginated query with corrected sort fields
        Page<Substance> substances = substanceRepository.findAll(transformedPageable);

        // Step 2: Batch fetch all related data
        return buildSubstanceResponsesPage(substances);
    }

    @Transactional(readOnly = true)
    public Page<SubstanceResponse> findByClassName(String className, Pageable pageable) {
        Pageable transformedPageable = transformSortFields(pageable);
        Page<Substance> substances = substanceRepository.findByClassName(className, transformedPageable);
        return buildSubstanceResponsesPage(substances);
    }

    @Transactional(readOnly = true)
    public Page<SubstanceResponse> search(SubstanceSearchCriteria criteria, Pageable pageable) {
        // Transform sort fields before querying
        Pageable transformedPageable = transformSortFields(pageable);

        // Step 1: Execute paginated query with search criteria and corrected sort fields
        Specification<Substance> spec = SubstanceSpecification.bySearchCriteria(criteria);
        Page<Substance> substances = substanceRepository.findAll(spec, transformedPageable);

        // Step 2: Batch fetch all related data
        return buildSubstanceResponsesPage(substances);
    }

    public SubstanceResponse update(UUID id, UpdateSubstanceRequest request) {
        Substance substance = substanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.substance.not.found.by.id", id));

        Inci euInci = null;
        Inci usInci = null;

        // Only lookup and process EU name if it's being updated
        if (request.euName().isPresent()) {
            euInci = inciRepository.findByName(request.euName().get()).orElseThrow(
                    () -> new ResourceNotFoundException("exception.inci.not.found.for.euname", request.euName().get()));
        }

        // Only lookup and process US name if it's being updated
        if (request.usName().isPresent()) {
            usInci = inciRepository.findByName(request.usName().get()).orElseThrow(
                    () -> new ResourceNotFoundException("exception.inci.not.found.for.usname", request.usName().get()));
        }

        // Check if another substance with the new EU/US name combination already exists
        // Only check if at least one of the names is being updated (changed from current values)
        boolean euNameChanged = euInci != null && !euInci.getId().equals(substance.getEuName().getId());
        boolean usNameChanged = usInci != null && !usInci.getId().equals(substance.getUsName().getId());

        if (euNameChanged || usNameChanged) {
            UUID finalEuNameId = euInci != null ? euInci.getId() : substance.getEuName().getId();
            UUID finalUsNameId = usInci != null ? usInci.getId() : substance.getUsName().getId();

            if (substanceRepository.existsByEuNameIdAndUsNameIdAndIdNot(finalEuNameId, finalUsNameId, id)) {
                log.warn("Attempt to update substance to duplicate: EU name: {}, US name: {}",
                        euInci != null ? euInci.getName() : substance.getEuName().getName(),
                        usInci != null ? usInci.getName() : substance.getUsName().getName());
                throw new DuplicateResourceException("exception.duplicate.substance.eu.us.name",
                        euInci != null ? euInci.getName() : substance.getEuName().getName(),
                        usInci != null ? usInci.getName() : substance.getUsName().getName());
            }
        }

        Substance updatedSubstance = SubstanceMapper.updateEntity(substance, request, euInci, usInci);

        // Process identifier updates if provided
        request.identifiers().ifPresent(identifiers -> processIdentifiers(updatedSubstance, identifiers));

        Substance savedSubstance = substanceRepository.save(updatedSubstance);
        return buildSubstanceResponse(savedSubstance);
    }

    /**
     * Deletes a substance, refusing one that still defines a Multisourcing group's composition identity.
     *
     * <p>
     * {@code fk_multisourcing_group_composition_substance} is {@code ON DELETE RESTRICT} (MP-701), so without this
     * pre-check the refusal would reach the user as an opaque integrity error. Because a group is never deleted and its
     * identity rows are never recomputed, the refusal can be <strong>permanent</strong>: there is no surface that edits
     * a group's identity away.
     *
     * <p>
     * <strong>What is deliberately not guarded here.</strong> A substance referenced by a raw material's or a formula's
     * composition is still not pre-checked: the eleven baseline foreign keys to {@code substance(id)} are implicit
     * {@code NO ACTION}, so such a delete already fails at the database with no readable message. Giving each of those
     * a precise refusal is a separate change with its own acceptance criteria, and MP-701 adds neither the constraint
     * nor the requirement.
     *
     * @param id the substance ID
     * @throws ResourceNotFoundException if no substance has the given ID
     * @throws ResourceInUseException if a Multisourcing group's identity still references the substance
     */
    public void delete(UUID id) {
        if (!substanceRepository.existsById(id)) {
            throw new ResourceNotFoundException("exception.substance.not.found.by.id", id);
        }
        if (multisourcingGroupCompositionRepository.existsBySubstanceId(id)) {
            log.warn("Substance {} cannot be deleted: a Multisourcing group identity still references it", id);
            throw new ResourceInUseException("exception.substance.in.use.multisourcing.group", id);
        }
        substanceRepository.deleteById(id);
    }

    /**
     * Transforms Pageable sort fields from DTO field names to entity property paths.
     *
     * <p>
     * Uses SubstanceSortMapping to translate frontend sort parameters to correct JPA paths. For example: "euName" →
     * "euName.name", "usName" → "usName.name"
     *
     * <p>
     * Preserves pagination (page number, page size) and sort direction.
     *
     * @param pageable the original pageable with DTO field names
     * @return transformed pageable with entity property paths
     */
    private Pageable transformSortFields(Pageable pageable) {
        Sort transformedSort = Sort.by(pageable.getSort().stream().map(order -> {
            String entityPath = SubstanceSortMapping.toEntityPath(order.getProperty());
            return order.isAscending() ? Sort.Order.asc(entityPath) : Sort.Order.desc(entityPath);
        }).toList());

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), transformedSort);
    }

    /**
     * Process identifiers for a substance, handling collections of CAS and EINECS numbers.
     *
     * @param substance the substance entity
     * @param identifierRequests the list of identifier requests
     */
    private void processIdentifiers(Substance substance, List<SubstanceIdentifierRequest> identifierRequests) {
        if (identifierRequests == null || identifierRequests.isEmpty()) {
            return;
        }

        // Clear existing identifiers
        substance.getIdentifiers().clear();

        for (SubstanceIdentifierRequest request : identifierRequests) {
            // Create the identifier
            SubstanceIdentifier identifier =
                    SubstanceIdentifier.builder().substance(substance).source(request.source()).build();

            // Process CAS numbers
            if (request.casNumbers() != null) {
                for (String casValue : request.casNumbers()) {
                    CasNumber casNumber = findOrCreateCasNumber(casValue);
                    identifier.addCasNumber(casNumber);
                }
            }

            // Process EINECS numbers
            if (request.einecsNumbers() != null) {
                for (String einecsValue : request.einecsNumbers()) {
                    EinecsNumber einecsNumber = findOrCreateEinecsNumber(einecsValue);
                    identifier.addEinecsNumber(einecsNumber);
                }
            }

            // Validate that at least one identifier exists
            if (!identifier.hasIdentifiers()) {
                throw new BusinessRuleException("exception.identifier.at.least.one");
            }

            substance.getIdentifiers().add(identifier);
        }
    }

    /**
     * Find an existing CAS number or create a new one.
     *
     * @param value the CAS number value
     * @return the CAS number entity
     */
    private CasNumber findOrCreateCasNumber(String value) {
        return casNumberRepository.findByValue(value).orElseGet(() -> {
            CasNumber casNumber = CasNumber.builder().value(value).build();
            return casNumberRepository.save(casNumber);
        });
    }

    /**
     * Find an existing EINECS number or create a new one.
     *
     * @param value the EINECS number value
     * @return the EINECS number entity
     */
    private EinecsNumber findOrCreateEinecsNumber(String value) {
        return einecsNumberRepository.findByValue(value).orElseGet(() -> {
            EinecsNumber einecsNumber = EinecsNumber.builder().value(value).build();
            return einecsNumberRepository.save(einecsNumber);
        });
    }

    /**
     * Build a complete SubstanceResponse with all related class data (for single substance).
     *
     * <p>
     * Fetches and includes: - Class (one-to-one) - Family assignments (many-to-many) - Allergen group assignments
     * (one-to-one) - Function assignment (one-to-one) - Function inventory assignments (many-to-many)
     *
     * <p>
     * NOTE: This method performs 5 separate queries and should ONLY be used for single substance operations (create,
     * update, findById). For paginated operations (findAll, search), use buildSubstanceResponsesPage() instead to avoid
     * N+1 query problems.
     *
     * @param substance the substance entity
     * @return SubstanceResponse with all class data included
     */
    private SubstanceResponse buildSubstanceResponse(Substance substance) {
        // Fetch class (one-to-one)
        SubstanceClassAssignmentResponse substanceClass = classRepository.findBySubstanceId(substance.getId()).stream()
                .findFirst().map(SubstanceClassAssignmentMapper::toResponse).orElse(null);

        // Fetch family assignments (many-to-many)
        List<SubstanceFamilyAssignmentResponse> families = familyRepository.findBySubstanceId(substance.getId())
                .stream().map(SubstanceFamilyAssignmentMapper::toResponse).toList();

        // Fetch allergen group assignment (one-to-one)
        SubstanceAllergenGroupAssignmentResponse allergenGroup =
                allergenGroupRepository.findBySubstanceId(substance.getId()).stream().findFirst()
                        .map(SubstanceAllergenGroupAssignmentMapper::toResponse).orElse(null);

        // Fetch function assignment (one-to-one)
        SubstanceFunctionResponse function = functionRepository.findBySubstanceId(substance.getId())
                .map(functionAssignmentMapper::toResponse).orElse(null);

        // Fetch function inventory assignments (many-to-many)
        List<SubstanceFunctionInventoryAssignmentResponse> functionInventories =
                functionInventoryRepository.findBySubstanceId(substance.getId()).stream()
                        .map(functionInventoryAssignmentMapper::toResponse).toList();

        return SubstanceMapper.toResponse(substance, substanceClass, families, allergenGroup, function,
                functionInventories);
    }

    /**
     * Build SubstanceResponse page with optimized batch fetching to avoid N+1 query problems.
     *
     * <p>
     * This method implements the batch fetching pattern: 1. Extract all substance IDs from the page 2. Batch fetch ALL
     * related data in 5 queries total (instead of 5*N queries) 3. Group related data by substance ID for O(1) lookup 4.
     * Build responses using pre-fetched data
     *
     * <p>
     * Query optimization: - Before: For 20 substances → 101 queries (1 main + 5×20 related) - After: For 20 substances
     * → 6 queries (1 main + 5 batch queries) - Performance improvement: 94% reduction in database roundtrips
     *
     * @param substancesPage the page of substances
     * @return Page of SubstanceResponse with all related data
     */
    private Page<SubstanceResponse> buildSubstanceResponsesPage(Page<Substance> substancesPage) {
        // Early return if page is empty
        if (substancesPage.isEmpty()) {
            return substancesPage
                    .map(substance -> SubstanceMapper.toResponse(substance, null, List.of(), null, null, List.of()));
        }

        // Step 2: Extract all substance IDs from current page
        List<UUID> substanceIds = substancesPage.getContent().stream().map(Substance::getId).toList();

        // Step 3: Batch fetch ALL related data in 5 queries (instead of 5*N queries)
        List<SubstanceClassAssignment> allClassAssignments =
                classRepository.findBySubstanceIdInWithSubstanceClass(substanceIds);
        List<SubstanceFamilyAssignment> allFamilyAssignments =
                familyRepository.findBySubstanceIdInWithSubstanceFamily(substanceIds);
        List<SubstanceAllergenGroupAssignment> allAllergenGroupAssignments =
                allergenGroupRepository.findBySubstanceIdInWithSubstanceAllergenGroup(substanceIds);
        List<SubstanceFunctionAssignment> allFunctionAssignments =
                functionRepository.findBySubstanceIdInWithSubstanceFunction(substanceIds);
        List<SubstanceFunctionInventoryAssignment> allFunctionInventoryAssignments =
                functionInventoryRepository.findBySubstanceIdInWithSubstanceFunctionInventory(substanceIds);

        // Step 4: Group related data by substance ID for O(1) lookup
        Map<UUID, SubstanceClassAssignment> classMap =
                allClassAssignments.stream().collect(Collectors.toMap(sca -> sca.getSubstance().getId(), sca -> sca));

        Map<UUID, List<SubstanceFamilyAssignment>> familiesMap =
                allFamilyAssignments.stream().collect(Collectors.groupingBy(sfa -> sfa.getSubstance().getId()));

        Map<UUID, SubstanceAllergenGroupAssignment> allergenGroupMap = allAllergenGroupAssignments.stream()
                .collect(Collectors.toMap(saga -> saga.getSubstance().getId(), saga -> saga));

        Map<UUID, SubstanceFunctionAssignment> functionMap = allFunctionAssignments.stream()
                .collect(Collectors.toMap(sfa -> sfa.getSubstance().getId(), sfa -> sfa));

        Map<UUID, List<SubstanceFunctionInventoryAssignment>> functionInventoriesMap = allFunctionInventoryAssignments
                .stream().collect(Collectors.groupingBy(sfia -> sfia.getSubstance().getId()));

        // Step 5: Build responses using pre-fetched data (no additional queries)
        return substancesPage.map(substance -> {
            UUID substanceId = substance.getId();

            // Map assignments to responses (null-safe)
            SubstanceClassAssignmentResponse substanceClass = classMap.containsKey(substanceId)
                    ? SubstanceClassAssignmentMapper.toResponse(classMap.get(substanceId))
                    : null;

            List<SubstanceFamilyAssignmentResponse> families = familiesMap.getOrDefault(substanceId, List.of()).stream()
                    .map(SubstanceFamilyAssignmentMapper::toResponse).toList();

            SubstanceAllergenGroupAssignmentResponse allergenGroup = allergenGroupMap.containsKey(substanceId)
                    ? SubstanceAllergenGroupAssignmentMapper.toResponse(allergenGroupMap.get(substanceId))
                    : null;

            SubstanceFunctionResponse function = functionMap.containsKey(substanceId)
                    ? functionAssignmentMapper.toResponse(functionMap.get(substanceId))
                    : null;

            List<SubstanceFunctionInventoryAssignmentResponse> functionInventories =
                    functionInventoriesMap.getOrDefault(substanceId, List.of()).stream()
                            .map(functionInventoryAssignmentMapper::toResponse).toList();

            return SubstanceMapper.toResponse(substance, substanceClass, families, allergenGroup, function,
                    functionInventories);
        });
    }
}
