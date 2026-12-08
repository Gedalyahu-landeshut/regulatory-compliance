package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceIdentifier;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.AllergenComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.CompositionStatus;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.IngredientComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.RawMaterialComposition;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.MainOrigin;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.AddSubstanceRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.AllergenCompositionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.UpdateAllergenRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceAliasNamesMapper;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.AllergenCompositionMapper;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceIdentifierRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAliasRepository;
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
 * Service for managing allergen composition entries within raw material compositions.
 *
 * <p>
 * Handles:
 * <ul>
 * <li>Adding allergens to active compositions (auto-detection from substance.allergens26)</li>
 * <li>Updating allergen entries with partial update support</li>
 * <li>Removing allergens</li>
 * <li>Validating percentages (see {@link CompositionPercentageValidator}) and duplicate substances</li>
 * <li>Moving to/from ingredient table via override toggle</li>
 * </ul>
 *
 * @see CompositionPercentageValidator
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AllergenCompositionService {

    private final AllergenCompositionRepository allergenRepository;
    private final RawMaterialCompositionRepository compositionRepository;
    private final SubstanceRepository substanceRepository;
    private final IngredientCompositionRepository ingredientRepository;
    private final SubstanceIdentifierRepository substanceIdentifierRepository;
    private final MainOriginRepository mainOriginRepository;
    private final SubstanceAliasRepository aliasRepository;

    /**
     * Add an allergen to an active composition.
     *
     * <p>
     * For allergen substances (substance.allergens26 = true), this is the default location unless
     * includeInMainIngredients is set to true.
     *
     * @param compositionId the composition ID
     * @param request the add request
     * @param createdBy the user adding the allergen
     * @return AllergenCompositionResponse
     * @throws ResourceNotFoundException if composition or substance not found
     * @throws BusinessRuleException if composition is not ACTIVE, or the percentage rule is breached
     * @see CompositionPercentageValidator#validate(java.math.BigDecimal, java.math.BigDecimal, java.math.BigDecimal)
     */
    public AllergenCompositionResponse addAllergen(UUID compositionId, AddSubstanceRequest request, String createdBy) {
        log.debug("Adding allergen to composition: {}", compositionId);

        RawMaterialComposition composition = compositionRepository.findById(compositionId).orElseThrow(
                () -> new ResourceNotFoundException("exception.composition.not.found.by.id", compositionId));

        if (composition.getStatus() != CompositionStatus.ACTIVE) {
            throw new BusinessRuleException("exception.composition.immutable", composition.getStatus());
        }

        Substance substance = substanceRepository.findById(request.substanceId()).orElseThrow(
                () -> new ResourceNotFoundException("exception.substance.not.found.by.id", request.substanceId()));

        // Check for duplicate in both tables
        if (allergenRepository.existsByCompositionIdAndSubstanceId(compositionId, request.substanceId())) {
            throw new DuplicateResourceException("exception.composition.duplicate.substance", request.substanceId());
        }
        if (ingredientRepository.existsByCompositionIdAndSubstanceId(compositionId, request.substanceId())) {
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

        AllergenComposition entity = AllergenCompositionMapper.toEntity(composition, request, substance, createdBy,
                selectedIdentifier, origin);
        AllergenComposition saved = allergenRepository.save(entity);

        log.info("Allergen added to composition {}: {}", compositionId, substance.getId());

        return AllergenCompositionMapper.toResponse(saved, substance,
                SubstanceAliasNamesMapper.namesOf(loadAliasNames(List.of(substance.getId())), substance.getId()));
    }

    /**
     * Update an allergen entry (partial update).
     *
     * <p>
     * If includeInMainIngredients is toggled:
     * <ul>
     * <li>false → true: Move to ingredient_composition table</li>
     * <li>true → false: Move to allergen_composition table (from ingredient)</li>
     * </ul>
     *
     * <p>
     * The three percentages have <strong>replacement semantics</strong> (see {@link UpdateAllergenRequest}), so the
     * request's own values are the values the row will hold and the percentage rule is applied to them directly. A
     * caller that empties all three therefore stores three nulls, which is how a legacy row carrying a min/max without
     * a "% used" is repaired (MP-731 AC3, AC5). The rule is checked before the "move to ingredient table" branch too:
     * the move is refused if the row it would create breaches the rule, and it carries the request's percentages, so a
     * percentage edit submitted in the same request as the move toggle is persisted rather than discarded.
     *
     * @param allergenId the allergen ID
     * @param request the update request with possible override toggle
     * @param updatedBy the user updating
     * @return AllergenCompositionResponse
     * @throws ResourceNotFoundException if allergen not found
     * @throws BusinessRuleException if composition is not ACTIVE, or the percentage rule is breached
     * @see CompositionPercentageValidator#validate(java.math.BigDecimal, java.math.BigDecimal, java.math.BigDecimal)
     */
    public AllergenCompositionResponse updateAllergen(UUID allergenId, UpdateAllergenRequest request,
            String updatedBy) {
        log.debug("Updating allergen: {}", allergenId);

        AllergenComposition entity = allergenRepository.findById(allergenId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.composition.not.found.by.id", allergenId));

        RawMaterialComposition composition = entity.getComposition();
        if (composition.getStatus() != CompositionStatus.ACTIVE) {
            throw new BusinessRuleException("exception.composition.immutable", composition.getStatus());
        }

        // Handle override toggle if present
        if (request.includeInMainIngredients().isPresent()) {
            boolean override = request.includeInMainIngredients().get();
            if (override) {
                // The row the move is about to create has to satisfy the rule as well, so refuse before anything is
                // written or deleted - otherwise a move would be a way to land a breaching row in the ingredient table
                CompositionPercentageValidator.validate(request.percentageUsed(), request.percentageMin(),
                        request.percentageMax());
                // Move to ingredient table, carrying the request's percentages so an edit sent alongside the toggle
                // is not silently dropped
                moveToIngredient(entity, updatedBy, request.percentageUsed(), request.percentageMin(),
                        request.percentageMax());
                allergenRepository.delete(entity);
                log.info("Allergen {} moved to ingredient composition", allergenId);
                return null; // Will be handled by caller to return ingredient response
            }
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

        AllergenComposition updated =
                AllergenCompositionMapper.updateEntity(entity, request, updatedBy, selectedIdentifier, origin);
        AllergenComposition saved = allergenRepository.save(updated);

        log.info("Allergen {} updated", allergenId);

        UUID substanceId = saved.getSubstance().getId();
        return AllergenCompositionMapper.toResponse(saved, saved.getSubstance(),
                SubstanceAliasNamesMapper.namesOf(loadAliasNames(List.of(substanceId)), substanceId));
    }

    /**
     * Delete an allergen from composition.
     *
     * @param allergenId the allergen ID
     * @throws ResourceNotFoundException if allergen not found
     * @throws BusinessRuleException if composition is not ACTIVE
     */
    public void deleteAllergen(UUID allergenId) {
        log.debug("Deleting allergen: {}", allergenId);

        AllergenComposition entity = allergenRepository.findById(allergenId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.composition.not.found.by.id", allergenId));

        RawMaterialComposition composition = entity.getComposition();
        if (composition.getStatus() != CompositionStatus.ACTIVE) {
            throw new BusinessRuleException("exception.composition.immutable", composition.getStatus());
        }

        allergenRepository.delete(entity);
        log.info("Allergen {} deleted", allergenId);
    }

    /**
     * Get all allergens in a composition (read-only with eager loading).
     *
     * @param compositionId the composition ID
     * @return list of AllergenCompositionResponse
     */
    @Transactional(readOnly = true)
    public List<AllergenCompositionResponse> getAllergensByComposition(UUID compositionId) {
        log.debug("Fetching allergens for composition: {}", compositionId);

        List<AllergenComposition> entities =
                allergenRepository.findByCompositionIdWithSubstanceAndAllergens(compositionId);

        List<Substance> substances = entities.stream().map(AllergenComposition::getSubstance).toList();
        return AllergenCompositionMapper.toResponseList(entities, substances,
                loadAliasNames(substances.stream().map(Substance::getId).collect(Collectors.toSet())));
    }

    /**
     * Move allergen entry to ingredient table (when override is checked).
     *
     * <p>
     * The percentages are passed in rather than copied from {@code allergenEntity} so that a percentage edit submitted
     * in the same request as the override toggle reaches the new row (MP-731). They are the request's values, which the
     * caller has already validated.
     *
     * @param allergenEntity the allergen to move
     * @param movedBy the user performing the move
     * @param percentageUsed the usage percentage to carry over (nullable)
     * @param percentageMin the minimum percentage to carry over (nullable)
     * @param percentageMax the maximum percentage to carry over (nullable)
     */
    private void moveToIngredient(AllergenComposition allergenEntity, String movedBy, BigDecimal percentageUsed,
            BigDecimal percentageMin, BigDecimal percentageMax) {
        RawMaterialComposition composition = allergenEntity.getComposition();
        Substance substance = allergenEntity.getSubstance();

        IngredientComposition ingredient = IngredientComposition.builder().composition(composition).substance(substance)
                .selectedIdentifier(allergenEntity.getSelectedIdentifier()).percentageUsed(percentageUsed)
                .percentageMin(percentageMin).percentageMax(percentageMax).origins(allergenEntity.getOrigins())
                .reachRegistrationNumber(allergenEntity.getReachRegistrationNumber()).build();

        ingredientRepository.save(ingredient);
        log.info("Allergen {} moved to ingredient table", allergenEntity.getId());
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
