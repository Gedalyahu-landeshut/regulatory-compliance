package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceIdentifier;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.IngredientComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.RawMaterialComposition;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceIdentifierResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.AddSubstanceRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.IngredientCompositionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.UpdateIngredientRequest;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceAliasNamesMapper;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceIdentifierMapper;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceClassAssignmentRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Static utility mapper for IngredientComposition entities and DTOs.
 *
 * <p>
 * Provides mapping between ingredient composition domain entities and their DTOs. Handles substance identifier
 * transformation using {@link SubstanceIdentifierMapper} for structured identifier responses.
 *
 * @since 1.0
 */
public final class IngredientCompositionMapper {

    private IngredientCompositionMapper() {
    }

    /**
     * Map add request to ingredient composition entity.
     *
     * @param composition the parent composition version
     * @param request the add substance request
     * @param substance the substance to add
     * @param createdBy the user creating the entry
     * @param selectedIdentifier resolved SubstanceIdentifier entity (or null if not provided)
     * @param mainOriginEntity resolved MainOrigin entity (or null if not provided)
     * @return new IngredientComposition entity
     */
    public static IngredientComposition toEntity(RawMaterialComposition composition, AddSubstanceRequest request,
            Substance substance, String createdBy, SubstanceIdentifier selectedIdentifier,
            com.genericsoftware.regplatform.core.domain.referencedata.shared.MainOrigin mainOriginEntity) {
        return IngredientComposition.builder().composition(composition).substance(substance)
                .selectedIdentifier(selectedIdentifier).percentageUsed(request.percentageUsed())
                .percentageMin(request.percentageMin()).percentageMax(request.percentageMax()).origins(mainOriginEntity)
                .reachRegistrationNumber(request.reachRegistrationNumber()).build();
    }

    /**
     * Map ingredient composition entity to response DTO with structured substance identifiers.
     *
     * <p>
     * Uses
     * {@link SubstanceIdentifierMapper#toResponse(com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceIdentifier)}
     * to map each substance identifier into a structured response containing source, CAS numbers, and EINECS numbers.
     *
     * @param entity the ingredient composition entity
     * @param substance the associated substance with identifiers
     * @param isAllergenSubstance true if this substance has the ALLERGEN class assignment
     * @param aliasNames the substance's alias names by alias-type id, batch-loaded by the caller (MP-690)
     * @return IngredientCompositionResponse DTO with structured identifiers
     */
    public static IngredientCompositionResponse toResponse(IngredientComposition entity, Substance substance,
            Boolean isAllergenSubstance, Map<String, String> aliasNames) {
        // Map all substance identifiers to structured responses
        List<SubstanceIdentifierResponse> identifiers =
                SubstanceIdentifierMapper.toResponseList(new ArrayList<>(substance.getIdentifiers()));

        // Extract selected identifier ID from entity reference
        UUID selectedIdentifierId =
                entity.getSelectedIdentifier() != null ? entity.getSelectedIdentifier().getId() : null;

        // Extract origin name from entity reference
        String originName = entity.getOrigins() != null ? entity.getOrigins().getName() : null;

        return new IngredientCompositionResponse(entity.getId(), substance.getId(), substance.getEuName().getName(),
                substance.getUsName().getName(), identifiers, selectedIdentifierId, entity.getPercentageUsed(),
                entity.getPercentageMin(), entity.getPercentageMax(), originName, entity.getReachRegistrationNumber(),
                isAllergenSubstance, aliasNames, entity.getCreatedDate(), entity.getModifiedDate(),
                entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Map list of ingredient compositions to response DTOs.
     *
     * @param entities list of ingredient composition entities
     * @param substanceList corresponding list of substance entities (same order)
     * @param classAssignmentRepository repository to check allergen status
     * @param aliasNamesBySubstance alias names by alias-type id, by substance id - loaded in ONE query for the whole
     * composition by the caller (MP-690 Delta 1 item 4a)
     * @return list of IngredientCompositionResponse DTOs
     */
    public static List<IngredientCompositionResponse> toResponseList(List<IngredientComposition> entities,
            List<Substance> substanceList, SubstanceClassAssignmentRepository classAssignmentRepository,
            Map<UUID, Map<String, String>> aliasNamesBySubstance) {
        return entities.stream().map(entity -> {
            Substance substance = substanceList.stream().filter(s -> s.getId().equals(entity.getSubstance().getId()))
                    .findFirst().orElse(entity.getSubstance());
            boolean isAllergen = classAssignmentRepository.findBySubstanceId(substance.getId())
                    .map(assignment -> assignment.getSubstanceClass() != null
                            && "ALLERGEN".equals(assignment.getSubstanceClass().getName()))
                    .orElse(false);
            return toResponse(entity, substance, isAllergen,
                    SubstanceAliasNamesMapper.namesOf(aliasNamesBySubstance, substance.getId()));
        }).toList();
    }

    /**
     * Map list of ingredient compositions to response DTOs (legacy - assumes no allergens and serves no alias names).
     *
     * @param entities list of ingredient composition entities
     * @param substanceList corresponding list of substance entities (same order)
     * @return list of IngredientCompositionResponse DTOs
     * @deprecated Use the overload that accepts SubstanceClassAssignmentRepository
     */
    @Deprecated(forRemoval = false)
    public static List<IngredientCompositionResponse> toResponseList(List<IngredientComposition> entities,
            List<Substance> substanceList) {
        return entities.stream().map(entity -> {
            Substance substance = substanceList.stream().filter(s -> s.getId().equals(entity.getSubstance().getId()))
                    .findFirst().orElse(entity.getSubstance());
            return toResponse(entity, substance, false, Map.of());
        }).toList();
    }

    /**
     * Update ingredient composition entity with request data.
     *
     * <p>
     * Two contracts apply, matching the shape of {@link UpdateIngredientRequest}. The {@code Optional} components —
     * {@code selectedIdentifierId}, {@code origins} and {@code reachRegistrationNumber} — are partial updates: an
     * absent value, whether the key was omitted or sent as JSON {@code null}, leaves the column untouched. The three
     * percentages — {@code percentageUsed}, {@code percentageMin} and {@code percentageMax} — are replacements, so each
     * request value is written verbatim and a null CLEARS the column. That is the only way a row carrying a min/max
     * without a "% used" can be repaired under MP-731 — see {@link UpdateIngredientRequest} for the full contract and
     * the reasoning.
     *
     * @param entity the ingredient composition to update
     * @param request the update request
     * @param updatedBy the user performing the update
     * @param selectedIdentifier resolved SubstanceIdentifier entity (or null if not updating)
     * @param mainOriginEntity resolved MainOrigin entity (or null if not updating)
     * @return updated IngredientComposition entity
     * @see UpdateIngredientRequest
     */
    public static IngredientComposition updateEntity(IngredientComposition entity, UpdateIngredientRequest request,
            String updatedBy, SubstanceIdentifier selectedIdentifier,
            com.genericsoftware.regplatform.core.domain.referencedata.shared.MainOrigin mainOriginEntity) {
        if (request.selectedIdentifierId().isPresent()) {
            entity.setSelectedIdentifier(selectedIdentifier);
        }
        // Replacement, not partial update: a null percentage clears the column on purpose. These three
        // fields are the MP-731 carve-out; every other component below stays a partial update.
        entity.setPercentageUsed(request.percentageUsed());
        entity.setPercentageMin(request.percentageMin());
        entity.setPercentageMax(request.percentageMax());
        if (request.origins().isPresent()) {
            entity.setOrigins(mainOriginEntity);
        }
        request.reachRegistrationNumber().ifPresent(entity::setReachRegistrationNumber);

        entity.setModifiedBy(updatedBy);
        return entity;
    }
}
