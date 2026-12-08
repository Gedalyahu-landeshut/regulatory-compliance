package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceIdentifier;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.AllergenComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.CompositionStatus;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.IngredientComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.RawMaterialComposition;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.MainOrigin;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.AddSubstanceRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.IngredientCompositionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.UpdateIngredientRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceAliasNamesMapper;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.IngredientCompositionMapper;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceIdentifierRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAliasRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceClassAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.AllergenCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.IngredientCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialCompositionRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.MainOriginRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing ingredient composition entries within raw material compositions.
 *
 * <p>
 * Handles:
 * <ul>
 * <li>Adding ingredients to active compositions</li>
 * <li>Updating ingredient entries with partial update support</li>
 * <li>Removing ingredients</li>
 * <li>Validating percentages (see {@link CompositionPercentageValidator}) and duplicate substances</li>
 * <li>Moving between ingredient and allergen tables on override changes</li>
 * </ul>
 *
 * @see CompositionPercentageValidator
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class IngredientCompositionService {

    private final IngredientCompositionRepository ingredientRepository;
    private final RawMaterialCompositionRepository compositionRepository;
    private final SubstanceRepository substanceRepository;
    private final AllergenCompositionRepository allergenRepository;
    private final SubstanceClassAssignmentRepository classAssignmentRepository;
    private final SubstanceIdentifierRepository substanceIdentifierRepository;
    private final MainOriginRepository mainOriginRepository;
    private final SubstanceAliasRepository aliasRepository;

    /**
     * Add an ingredient to an active composition.
     *
     * @param compositionId the composition ID
     * @param request the add request
     * @param createdBy the user adding the ingredient
     * @return IngredientCompositionResponse
     * @throws ResourceNotFoundException if composition or substance not found
     * @throws BusinessRuleException if composition is not ACTIVE, or the percentage rule is breached
     * @see CompositionPercentageValidator#validate(java.math.BigDecimal, java.math.BigDecimal, java.math.BigDecimal)
     */
    public IngredientCompositionResponse addIngredient(UUID compositionId, AddSubstanceRequest request,
            String createdBy) {
        log.debug("Adding ingredient to composition: {}", compositionId);

        RawMaterialComposition composition = compositionRepository.findById(compositionId).orElseThrow(
                () -> new ResourceNotFoundException("exception.composition.not.found.by.id", compositionId));

        if (composition.getStatus() != CompositionStatus.ACTIVE) {
            throw new BusinessRuleException("exception.composition.immutable", composition.getStatus());
        }

        Substance substance = substanceRepository.findById(request.substanceId()).orElseThrow(
                () -> new ResourceNotFoundException("exception.substance.not.found.by.id", request.substanceId()));

        // Check for duplicate in both tables
        if (ingredientRepository.existsByCompositionIdAndSubstanceId(compositionId, request.substanceId())) {
            throw new DuplicateResourceException("exception.composition.duplicate.substance", request.substanceId());
        }
        if (allergenRepository.existsByCompositionIdAndSubstanceId(compositionId, request.substanceId())) {
            throw new DuplicateResourceException("exception.composition.duplicate.substance", request.substanceId());
        }

        // Validate the percentage rule (MP-731): % used required as soon as a min or a max is entered, and ordered
        CompositionPercentageValidator.validate(request.percentageUsed(), request.percentageMin(),
                request.percentageMax());

        // Resolve substance identifier and origin entities
        SubstanceIdentifier selectedIdentifier =
                resolveSelectedIdentifier(request.selectedIdentifierId(), request.substanceId());
        MainOrigin origin =
                request.origins() != null ? mainOriginRepository.findById(request.origins()).orElse(null) : null;

        IngredientComposition entity = IngredientCompositionMapper.toEntity(composition, request, substance, createdBy,
                selectedIdentifier, origin);
        IngredientComposition saved = ingredientRepository.save(entity);

        log.info("Ingredient added to composition {}: {}", compositionId, substance.getId());

        boolean isAllergen = isSubstanceAllergen(substance);
        return IngredientCompositionMapper.toResponse(saved, substance, isAllergen,
                SubstanceAliasNamesMapper.namesOf(loadAliasNames(List.of(substance.getId())), substance.getId()));
    }

    /**
     * Update an ingredient entry (partial update).
     *
     * <p>
     * If includeInAllergens is toggled to true, the ingredient will be moved to the allergen table if the substance is
     * an allergen.
     *
     * <p>
     * The three percentages have <strong>replacement semantics</strong> (see {@link UpdateIngredientRequest}), so the
     * request's own values are the values the row will hold and the percentage rule is applied to them directly. A
     * caller that empties all three therefore stores three nulls, which is how a legacy row carrying a min/max without
     * a "% used" is repaired (MP-731 AC3, AC5). The rule is checked before the "move to allergen table" branch too: the
     * move is refused if the row it would create breaches the rule, and it carries the request's percentages, so a
     * percentage edit submitted in the same request as the move toggle is persisted rather than discarded.
     *
     * @param ingredientId the ingredient ID
     * @param request the update request
     * @param updatedBy the user updating
     * @return IngredientCompositionResponse
     * @throws ResourceNotFoundException if ingredient not found
     * @throws BusinessRuleException if composition is not ACTIVE, the substance is not an allergen, or the percentage
     * rule is breached
     * @throws DuplicateResourceException if allergen already exists in allergen table for this composition
     * @see CompositionPercentageValidator#validate(java.math.BigDecimal, java.math.BigDecimal, java.math.BigDecimal)
     */
    public IngredientCompositionResponse updateIngredient(UUID ingredientId, UpdateIngredientRequest request,
            String updatedBy) {
        log.debug("Updating ingredient: {}", ingredientId);

        IngredientComposition entity = ingredientRepository.findById(ingredientId).orElseThrow(
                () -> new ResourceNotFoundException("exception.composition.not.found.by.id", ingredientId));

        RawMaterialComposition composition = entity.getComposition();
        if (composition.getStatus() != CompositionStatus.ACTIVE) {
            throw new BusinessRuleException("exception.composition.immutable", composition.getStatus());
        }

        // Handle move to allergen if present
        if (request.includeInAllergens().isPresent() && request.includeInAllergens().get()) {
            Substance substance = entity.getSubstance();
            // Verify substance is an allergen
            if (!isSubstanceAllergen(substance)) {
                throw new BusinessRuleException("exception.composition.substance.not.allergen", substance.getId());
            }
            // Check for duplicate in allergen table
            if (allergenRepository.existsByCompositionIdAndSubstanceId(composition.getId(), substance.getId())) {
                throw new DuplicateResourceException("exception.composition.duplicate.substance", substance.getId());
            }
            // The row the move is about to create has to satisfy the rule as well, so refuse before anything is
            // written or deleted - otherwise a move would be a way to land a breaching row in the allergen table
            CompositionPercentageValidator.validate(request.percentageUsed(), request.percentageMin(),
                    request.percentageMax());
            // Move to allergen table - this returns the ID of the created allergen
            UUID createdAllergenId = moveToAllergen(entity, updatedBy, request.percentageUsed(),
                    request.percentageMin(), request.percentageMax());
            ingredientRepository.delete(entity);
            log.info("Ingredient {} moved to allergen composition", ingredientId);
            // Return null to signal that the ingredient no longer exists (controller will handle this)
            return null;
        }

        // The request's own three percentages are what the row will hold (replacement semantics), so the rule is
        // applied to them directly - emptying all three stores three nulls and is the AC3/AC5 repair path
        CompositionPercentageValidator.validate(request.percentageUsed(), request.percentageMin(),
                request.percentageMax());

        // Resolve substance identifier and origin entities for update
        SubstanceIdentifier selectedIdentifier = null;
        if (request.selectedIdentifierId().isPresent()) {
            selectedIdentifier =
                    resolveSelectedIdentifier(request.selectedIdentifierId().get(), entity.getSubstance().getId());
        }
        MainOrigin origin = null;
        if (request.origins().isPresent()) {
            origin = mainOriginRepository.findById(request.origins().get()).orElse(null);
        }

        IngredientComposition updated =
                IngredientCompositionMapper.updateEntity(entity, request, updatedBy, selectedIdentifier, origin);
        IngredientComposition saved = ingredientRepository.save(updated);

        log.info("Ingredient {} updated", ingredientId);

        boolean isAllergen = isSubstanceAllergen(saved.getSubstance());
        UUID substanceId = saved.getSubstance().getId();
        return IngredientCompositionMapper.toResponse(saved, saved.getSubstance(), isAllergen,
                SubstanceAliasNamesMapper.namesOf(loadAliasNames(List.of(substanceId)), substanceId));
    }

    /**
     * Delete an ingredient from composition.
     *
     * @param ingredientId the ingredient ID
     * @throws ResourceNotFoundException if ingredient not found
     * @throws BusinessRuleException if composition is not ACTIVE
     */
    public void deleteIngredient(UUID ingredientId) {
        log.debug("Deleting ingredient: {}", ingredientId);

        IngredientComposition entity = ingredientRepository.findById(ingredientId).orElseThrow(
                () -> new ResourceNotFoundException("exception.composition.not.found.by.id", ingredientId));

        RawMaterialComposition composition = entity.getComposition();
        if (composition.getStatus() != CompositionStatus.ACTIVE) {
            throw new BusinessRuleException("exception.composition.immutable", composition.getStatus());
        }

        ingredientRepository.delete(entity);
        log.info("Ingredient {} deleted", ingredientId);
    }

    /**
     * Get all ingredients in a composition (read-only with eager loading).
     *
     * @param compositionId the composition ID
     * @return list of IngredientCompositionResponse
     */
    @Transactional(readOnly = true)
    public List<IngredientCompositionResponse> getIngredientsByComposition(UUID compositionId) {
        log.debug("Fetching ingredients for composition: {}", compositionId);

        List<IngredientComposition> entities = ingredientRepository.findByCompositionIdWithSubstance(compositionId);
        List<Substance> substances = entities.stream().map(IngredientComposition::getSubstance).toList();

        return IngredientCompositionMapper.toResponseList(entities, substances, classAssignmentRepository,
                loadAliasNames(substances.stream().map(Substance::getId).collect(Collectors.toSet())));
    }

    /**
     * Move ingredient entry to allergen table (when includeInAllergens is toggled).
     *
     * <p>
     * The percentages are passed in rather than copied from {@code ingredientEntity} so that a percentage edit
     * submitted in the same request as the move toggle reaches the new row (MP-731). They are the request's values,
     * which the caller has already validated.
     *
     * @param ingredientEntity the ingredient to move
     * @param movedBy the user performing the move
     * @param percentageUsed the usage percentage to carry over (nullable)
     * @param percentageMin the minimum percentage to carry over (nullable)
     * @param percentageMax the maximum percentage to carry over (nullable)
     * @return UUID of the created allergen composition
     */
    private UUID moveToAllergen(IngredientComposition ingredientEntity, String movedBy, BigDecimal percentageUsed,
            BigDecimal percentageMin, BigDecimal percentageMax) {
        RawMaterialComposition composition = ingredientEntity.getComposition();
        Substance substance = ingredientEntity.getSubstance();

        AllergenComposition allergen = AllergenComposition.builder().composition(composition).substance(substance)
                .selectedIdentifier(ingredientEntity.getSelectedIdentifier()).percentageUsed(percentageUsed)
                .percentageMin(percentageMin).percentageMax(percentageMax).origins(ingredientEntity.getOrigins())
                .reachRegistrationNumber(ingredientEntity.getReachRegistrationNumber()).build();

        AllergenComposition saved = allergenRepository.save(allergen);
        log.info("Ingredient {} moved to allergen table with new id {}", ingredientEntity.getId(), saved.getId());
        return saved.getId();
    }

    /**
     * Resolve a SubstanceIdentifier by ID, validating it belongs to the given substance.
     *
     * @param identifierId the identifier ID (nullable)
     * @param substanceId the substance ID the identifier must belong to
     * @return resolved SubstanceIdentifier, or null if identifierId is null
     * @throws ResourceNotFoundException if identifier not found or does not belong to the substance
     */
    private SubstanceIdentifier resolveSelectedIdentifier(UUID identifierId, UUID substanceId) {
        if (identifierId == null) {
            return null;
        }
        SubstanceIdentifier identifier = substanceIdentifierRepository.findById(identifierId).orElseThrow(
                () -> new ResourceNotFoundException("exception.substance.identifier.not.found.by.id", identifierId));
        if (!identifier.getSubstance().getId().equals(substanceId)) {
            throw new BusinessRuleException("exception.composition.identifier.not.belong.to.substance", identifierId,
                    substanceId);
        }
        return identifier;
    }

    /**
     * Check if a substance has the "ALLERGEN" class assignment.
     *
     * @param substance the substance to check
     * @return true if the substance has a class assignment with name "ALLERGEN", false otherwise
     */
    private boolean isSubstanceAllergen(Substance substance) {
        return classAssignmentRepository.findBySubstanceId(substance.getId())
                .map(assignment -> assignment.getSubstanceClass() != null
                        && "ALLERGEN".equals(assignment.getSubstanceClass().getName()))
                .orElse(false);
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
