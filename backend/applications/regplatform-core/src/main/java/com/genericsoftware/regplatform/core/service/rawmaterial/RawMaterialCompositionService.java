package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.CompositionStatus;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.RawMaterialComposition;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.AllergenGroupConcentrationResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.CompositionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.CompositionVersionHistoryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.CreateCompositionRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceAliasNamesMapper;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.AllergenCompositionMapper;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.IngredientCompositionMapper;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawMaterialCompositionMapper;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAliasRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAllergenGroupAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceClassAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service for managing raw material compositions with version control.
 *
 * <p>
 * Handles:
 * <ul>
 * <li>Creating and managing composition versions</li>
 * <li>Automatic version creation on calendar day changes</li>
 * <li>Manual version triggering</li>
 * <li>Retrieving active and historical compositions</li>
 * <li>Version comparison and history listing</li>
 * <li>Status management (DRAFT, ACTIVE, SUPERSEDED)</li>
 * </ul>
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawMaterialCompositionService {

    private final RawMaterialCompositionRepository compositionRepository;
    private final RawMaterialRepository rawMaterialRepository;
    private final IngredientCompositionService ingredientService;
    private final AllergenCompositionService allergenService;
    private final SubstanceAllergenGroupAssignmentRepository allergenGroupAssignmentRepository;
    private final SubstanceClassAssignmentRepository classAssignmentRepository;
    private final SubstanceAliasRepository aliasRepository;

    /**
     * Create a new composition version for a raw material.
     *
     * <p>
     * If this is the first composition, version number is 1. Otherwise, version number is auto-incremented from
     * existing versions.
     *
     * @param rawMaterialId the raw material ID
     * @param request the create request with version comment
     * @param createdBy the user creating the composition
     * @return CompositionResponse with empty ingredient and allergen lists
     * @throws ResourceNotFoundException if raw material not found
     */
    public CompositionResponse createComposition(UUID rawMaterialId, CreateCompositionRequest request,
            String createdBy) {
        log.debug("Creating new composition for raw material: {}", rawMaterialId);

        // Verify raw material exists
        RawMaterial rawMaterial = rawMaterialRepository.findById(rawMaterialId).orElseThrow(
                () -> new ResourceNotFoundException("exception.rawmaterial.not.found.by.id", rawMaterialId));

        // Determine next version number
        int totalVersions = compositionRepository.countByRawMaterialId(rawMaterialId);
        Integer nextVersionNumber = totalVersions + 1;

        // Create entity with DRAFT status
        RawMaterialComposition entity =
                RawMaterialCompositionMapper.toEntity(rawMaterial, request, nextVersionNumber, createdBy);

        RawMaterialComposition saved = compositionRepository.save(entity);
        log.info("Composition version {} created for raw material {}", nextVersionNumber, rawMaterialId);

        return buildCompositionResponse(saved);
    }

    /**
     * Get the active composition for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return CompositionResponse with all ingredient and allergen entries
     * @throws ResourceNotFoundException if no active composition found
     */
    @Transactional(readOnly = true)
    public CompositionResponse getActiveComposition(UUID rawMaterialId) {
        log.debug("Fetching active composition for raw material: {}", rawMaterialId);

        RawMaterialComposition composition =
                compositionRepository.findByRawMaterialIdAndStatus(rawMaterialId, CompositionStatus.ACTIVE).orElseThrow(
                        () -> new ResourceNotFoundException("exception.composition.not.found.by.id", "ACTIVE"));

        return buildCompositionResponse(composition);
    }

    /**
     * Get a specific composition version by ID.
     *
     * @param compositionId the composition ID
     * @return CompositionResponse with all entries
     * @throws ResourceNotFoundException if composition not found
     */
    @Transactional(readOnly = true)
    public CompositionResponse getCompositionById(UUID compositionId) {
        log.debug("Fetching composition: {}", compositionId);

        RawMaterialComposition composition = compositionRepository.findById(compositionId).orElseThrow(
                () -> new ResourceNotFoundException("exception.composition.not.found.by.id", compositionId));

        return buildCompositionResponse(composition);
    }

    /**
     * Get version history for a raw material (paginated).
     *
     * @param rawMaterialId the raw material ID
     * @param pageable pagination info
     * @return Page of CompositionVersionHistoryResponse
     */
    @Transactional(readOnly = true)
    public Page<CompositionVersionHistoryResponse> getVersionHistory(UUID rawMaterialId, Pageable pageable) {
        log.debug("Fetching version history for raw material: {}", rawMaterialId);

        return compositionRepository.findByRawMaterialIdOrderByVersionNumberDesc(rawMaterialId, pageable)
                .map(RawMaterialCompositionMapper::toVersionHistoryResponse);
    }

    /**
     * Create a new version from existing composition (manual version trigger).
     *
     * <p>
     * Copies ingredient and allergen entries from source composition to new version. Source composition status is
     * updated to SUPERSEDED, new composition is ACTIVE.
     *
     * @param sourceCompositionId the composition to copy from
     * @param request the create request with version comment
     * @param createdBy the user creating the version
     * @return CompositionResponse of new version
     * @throws ResourceNotFoundException if source composition not found
     */
    public CompositionResponse createNewVersion(UUID sourceCompositionId, CreateCompositionRequest request,
            String createdBy) {
        log.debug("Creating new version from composition: {}", sourceCompositionId);

        // Comment is optional for V1 (handled by createComposition) but mandatory for V2+:
        // a new version always replaces an active one, so the change must be justified.
        if (request.versionComment() == null || request.versionComment().isBlank()) {
            throw new BusinessRuleException("validation.composition.version.comment.required");
        }

        RawMaterialComposition sourceComposition = compositionRepository.findById(sourceCompositionId).orElseThrow(
                () -> new ResourceNotFoundException("exception.composition.not.found.by.id", sourceCompositionId));

        UUID rawMaterialId = sourceComposition.getRawMaterialId();
        RawMaterial rawMaterial = sourceComposition.getRawMaterial();

        // Determine next version number
        int totalVersions = compositionRepository.countByRawMaterialId(rawMaterialId);
        Integer nextVersionNumber = totalVersions + 1;

        // Create new composition
        RawMaterialComposition newComposition =
                RawMaterialCompositionMapper.toEntity(rawMaterial, request, nextVersionNumber, createdBy);
        newComposition.setStatus(CompositionStatus.ACTIVE);

        // Copy ingredients and allergens from source
        sourceComposition.getIngredientCompositions().forEach(source -> {
            var copy = new com.genericsoftware.regplatform.core.domain.rawmaterial.composition.IngredientComposition();
            copy.setComposition(newComposition);
            copy.setSubstance(source.getSubstance());
            copy.setSelectedIdentifier(source.getSelectedIdentifier());
            copy.setPercentageUsed(source.getPercentageUsed());
            copy.setPercentageMin(source.getPercentageMin());
            copy.setPercentageMax(source.getPercentageMax());
            copy.setOrigins(source.getOrigins());
            copy.setReachRegistrationNumber(source.getReachRegistrationNumber());
            copy.setCreatedBy(createdBy);
            copy.setModifiedBy(createdBy);
            newComposition.getIngredientCompositions().add(copy);
        });

        sourceComposition.getAllergenCompositions().forEach(source -> {
            var copy = new com.genericsoftware.regplatform.core.domain.rawmaterial.composition.AllergenComposition();
            copy.setComposition(newComposition);
            copy.setSubstance(source.getSubstance());
            copy.setSelectedIdentifier(source.getSelectedIdentifier());
            copy.setPercentageUsed(source.getPercentageUsed());
            copy.setPercentageMin(source.getPercentageMin());
            copy.setPercentageMax(source.getPercentageMax());
            copy.setOrigins(source.getOrigins());
            copy.setReachRegistrationNumber(source.getReachRegistrationNumber());
            copy.setCreatedBy(createdBy);
            copy.setModifiedBy(createdBy);
            newComposition.getAllergenCompositions().add(copy);
        });

        // Mark old versions as superseded
        compositionRepository.findByRawMaterialIdOrderByVersionNumberDesc(rawMaterialId).forEach(comp -> {
            if (comp.getStatus() == CompositionStatus.ACTIVE) {
                comp.setStatus(CompositionStatus.SUPERSEDED);
            }
        });

        RawMaterialComposition saved = compositionRepository.save(newComposition);
        log.info("New composition version {} created from version {}", nextVersionNumber,
                sourceComposition.getVersionNumber());

        return buildCompositionResponse(saved);
    }

    /**
     * Delete a composition (only DRAFT compositions can be deleted).
     *
     * @param compositionId the composition to delete
     * @throws ResourceNotFoundException if composition not found
     * @throws BusinessRuleException if composition is not in DRAFT status
     */
    public void deleteComposition(UUID compositionId) {
        log.debug("Deleting composition: {}", compositionId);

        RawMaterialComposition composition = compositionRepository.findById(compositionId).orElseThrow(
                () -> new ResourceNotFoundException("exception.composition.not.found.by.id", compositionId));

        if (composition.getStatus() != CompositionStatus.DRAFT) {
            throw new BusinessRuleException("exception.composition.immutable", composition.getStatus());
        }

        compositionRepository.delete(composition);
        log.info("Composition {} deleted", compositionId);
    }

    /**
     * Activate a composition (change status from DRAFT to ACTIVE, mark others as SUPERSEDED).
     *
     * @param compositionId the composition to activate
     * @throws ResourceNotFoundException if composition not found
     * @throws BusinessRuleException if composition is not in DRAFT status
     */
    public void activateComposition(UUID compositionId) {
        log.debug("Activating composition: {}", compositionId);

        RawMaterialComposition composition = compositionRepository.findById(compositionId).orElseThrow(
                () -> new ResourceNotFoundException("exception.composition.not.found.by.id", compositionId));

        if (composition.getStatus() != CompositionStatus.DRAFT) {
            throw new BusinessRuleException("exception.composition.immutable", composition.getStatus());
        }

        // Mark existing active composition as superseded
        UUID rawMaterialId = composition.getRawMaterialId();
        compositionRepository.findByRawMaterialIdAndStatus(rawMaterialId, CompositionStatus.ACTIVE)
                .ifPresent(active -> {
                    active.setStatus(CompositionStatus.SUPERSEDED);
                    compositionRepository.save(active);
                });

        // Activate new composition
        composition.setStatus(CompositionStatus.ACTIVE);
        compositionRepository.save(composition);
        log.info("Composition {} activated", compositionId);
    }

    /**
     * Check if a new version should be auto-created (different calendar day from last modification).
     *
     * @param rawMaterialId the raw material ID
     * @return true if a new version should be created
     */
    public boolean shouldAutoCreateVersion(UUID rawMaterialId) {
        return compositionRepository.findLatestVersionByRawMaterialId(rawMaterialId)
                .map(comp -> !comp.getModifiedDate().toLocalDate().equals(LocalDate.now())).orElse(true); // No existing
                                                                                                          // composition
                                                                                                          // = should
                                                                                                          // create
                                                                                                          // first one
    }

    /**
     * Build complete composition response with all entries and validation.
     *
     * @param composition the composition entity
     * @return CompositionResponse with entries and validation summary
     */
    private CompositionResponse buildCompositionResponse(RawMaterialComposition composition) {
        var ingredientSubstances =
                composition.getIngredientCompositions().stream().map(ic -> ic.getSubstance()).toList();
        var allergenSubstances = composition.getAllergenCompositions().stream().map(ac -> ac.getSubstance()).toList();
        // One alias query for the whole composition, ingredients and allergens together (MP-690 Delta 1 item 4a).
        var aliasNames = loadAliasNames(Stream.concat(ingredientSubstances.stream(), allergenSubstances.stream())
                .map(substance -> substance.getId()).collect(Collectors.toSet()));

        var ingredients = IngredientCompositionMapper.toResponseList(composition.getIngredientCompositions(),
                ingredientSubstances, classAssignmentRepository, aliasNames);

        var allergens = AllergenCompositionMapper.toResponseList(composition.getAllergenCompositions(),
                allergenSubstances, aliasNames);

        var allergenGroups = aggregateAllergenGroupConcentrations(composition);

        return RawMaterialCompositionMapper.toResponse(composition, ingredients, allergens, allergenGroups);
    }

    /**
     * Aggregate allergen group concentrations from all substances in the composition.
     *
     * <p>
     * Collects all substances from both ingredient and allergen tables, then sums their percentageUsed values by
     * allergen group. Substances without an allergen group assignment are excluded from the aggregation.
     *
     * @param composition the composition entity with ingredient and allergen lists
     * @return list of allergen group concentrations sorted by group name, empty list if no allergen groups found
     */
    private List<AllergenGroupConcentrationResponse> aggregateAllergenGroupConcentrations(
            RawMaterialComposition composition) {
        // Collect all substances from both tables
        List<UUID> substanceIds = composition.getIngredientCompositions().stream().map(ic -> ic.getSubstance().getId())
                .collect(Collectors.toList());

        substanceIds.addAll(composition.getAllergenCompositions().stream().map(ac -> ac.getSubstance().getId())
                .collect(Collectors.toList()));

        if (substanceIds.isEmpty()) {
            return List.of();
        }

        // Batch-fetch allergen group assignments
        var allergenGroupAssignments =
                allergenGroupAssignmentRepository.findBySubstanceIdInWithSubstanceAllergenGroup(substanceIds);

        // Create a map: substanceId → allergen group name
        Map<UUID, String> substanceToGroupMap =
                allergenGroupAssignments.stream().filter(assignment -> assignment.getAllergenGroup() != null)
                        .collect(Collectors.toMap(assignment -> assignment.getSubstanceId(),
                                assignment -> assignment.getAllergenGroup().getName()));

        // Aggregate concentrations by group
        Map<String, BigDecimal> groupConcentrations = new java.util.LinkedHashMap<>();

        // Add ingredient concentrations
        for (var ingredient : composition.getIngredientCompositions()) {
            String groupName = substanceToGroupMap.get(ingredient.getSubstance().getId());
            if (groupName != null) {
                groupConcentrations.merge(groupName, ingredient.getPercentageUsed(), BigDecimal::add);
            }
        }

        // Add allergen concentrations
        for (var allergen : composition.getAllergenCompositions()) {
            String groupName = substanceToGroupMap.get(allergen.getSubstance().getId());
            if (groupName != null) {
                groupConcentrations.merge(groupName, allergen.getPercentageUsed(), BigDecimal::add);
            }
        }

        // Convert to response DTOs and sort by name
        return groupConcentrations.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .map(entry -> new AllergenGroupConcentrationResponse(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

    /**
     * Loads the alias names of the given substances in ONE query (MP-690 Delta 1 item 4a).
     *
     * @param substanceIds the substances
     * @return alias names by alias-type id, by substance id
     */
    private Map<UUID, Map<String, String>> loadAliasNames(Collection<UUID> substanceIds) {
        if (substanceIds.isEmpty()) {
            return Map.of();
        }
        return SubstanceAliasNamesMapper.toNamesBySubstance(aliasRepository.findBySubstanceIdIn(substanceIds));
    }
}
