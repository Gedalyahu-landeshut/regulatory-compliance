package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceIdentifier;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.AllergenComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.RawMaterialComposition;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceIdentifierResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.AddSubstanceRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.AllergenCompositionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.UpdateAllergenRequest;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceAliasNamesMapper;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceIdentifierMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Static utility mapper for AllergenComposition entities and DTOs.
 *
 * <p>
 * Provides mapping between allergen composition domain entities and their DTOs. Handles substance identifier
 * transformation using {@link SubstanceIdentifierMapper} for structured identifier responses.
 *
 * @since 1.0
 */
public final class AllergenCompositionMapper {

    private AllergenCompositionMapper() {
    }

    /**
     * Map add request to allergen composition entity.
     *
     * @param composition the parent composition version
     * @param request the add substance request
     * @param substance the allergen substance to add
     * @param createdBy the user creating the entry
     * @param selectedIdentifier resolved SubstanceIdentifier entity (or null if not provided)
     * @param mainOriginEntity resolved MainOrigin entity (or null if not provided)
     * @return new AllergenComposition entity
     */
    public static AllergenComposition toEntity(RawMaterialComposition composition, AddSubstanceRequest request,
            Substance substance, String createdBy, SubstanceIdentifier selectedIdentifier,
            com.genericsoftware.regplatform.core.domain.referencedata.shared.MainOrigin mainOriginEntity) {
        return AllergenComposition.builder().composition(composition).substance(substance)
                .selectedIdentifier(selectedIdentifier).percentageUsed(request.percentageUsed())
                .percentageMin(request.percentageMin()).percentageMax(request.percentageMax()).origins(mainOriginEntity)
                .reachRegistrationNumber(request.reachRegistrationNumber()).build();
    }

    /**
     * Map allergen composition entity to response DTO with structured substance identifiers.
     *
     * <p>
     * Uses
     * {@link SubstanceIdentifierMapper#toResponse(com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceIdentifier)}
     * to map each substance identifier into a structured response containing source, CAS numbers, and EINECS numbers.
     *
     * @param entity the allergen composition entity
     * @param substance the associated allergen substance with identifiers
     * @param aliasNames the substance's alias names by alias-type id, batch-loaded by the caller (MP-690)
     * @return AllergenCompositionResponse DTO with structured identifiers
     */
    public static AllergenCompositionResponse toResponse(AllergenComposition entity, Substance substance,
            Map<String, String> aliasNames) {
        // Map all substance identifiers to structured responses
        List<SubstanceIdentifierResponse> identifiers =
                SubstanceIdentifierMapper.toResponseList(new ArrayList<>(substance.getIdentifiers()));

        // Extract selected identifier ID from entity reference
        UUID selectedIdentifierId =
                entity.getSelectedIdentifier() != null ? entity.getSelectedIdentifier().getId() : null;

        // Extract origin name from entity reference
        String originName = entity.getOrigins() != null ? entity.getOrigins().getName() : null;

        // Note: Allergen group names are extracted separately via repository query
        // This is left empty here and populated by the service layer
        List<String> allergenGroupNames = List.of();

        return new AllergenCompositionResponse(entity.getId(), substance.getId(), substance.getEuName().getName(),
                substance.getUsName().getName(), identifiers, selectedIdentifierId, entity.getPercentageUsed(),
                entity.getPercentageMin(), entity.getPercentageMax(), originName, entity.getReachRegistrationNumber(),
                allergenGroupNames, aliasNames, entity.getCreatedDate(), entity.getModifiedDate(),
                entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Map list of allergen compositions to response DTOs.
     *
     * @param entities list of allergen composition entities
     * @param substanceList corresponding list of substance entities (same order)
     * @param aliasNamesBySubstance alias names by alias-type id, by substance id - loaded in ONE query for the whole
     * composition by the caller (MP-690 Delta 1 item 4a)
     * @return list of AllergenCompositionResponse DTOs
     */
    public static List<AllergenCompositionResponse> toResponseList(List<AllergenComposition> entities,
            List<Substance> substanceList, Map<UUID, Map<String, String>> aliasNamesBySubstance) {
        return entities.stream().map(entity -> {
            Substance substance = substanceList.stream().filter(s -> s.getId().equals(entity.getSubstance().getId()))
                    .findFirst().orElse(entity.getSubstance());
            return toResponse(entity, substance,
                    SubstanceAliasNamesMapper.namesOf(aliasNamesBySubstance, substance.getId()));
        }).toList();
    }

    /**
     * Update allergen composition entity with request data.
     *
     * <p>
     * Two contracts apply, matching the shape of {@link UpdateAllergenRequest}. The {@code Optional} components —
     * {@code selectedIdentifierId}, {@code origins} and {@code reachRegistrationNumber} — are partial updates: an
     * absent value, whether the key was omitted or sent as JSON {@code null}, leaves the column untouched. The three
     * percentages — {@code percentageUsed}, {@code percentageMin} and {@code percentageMax} — are replacements, so each
     * request value is written verbatim and a null CLEARS the column. That is the only way a row carrying a min/max
     * without a "% used" can be repaired under MP-731 — see {@link UpdateAllergenRequest} for the full contract and the
     * reasoning.
     *
     * @param entity the allergen composition to update
     * @param request the update request
     * @param updatedBy the user performing the update
     * @param selectedIdentifier resolved SubstanceIdentifier entity (or null if not updating)
     * @param mainOriginEntity resolved MainOrigin entity (or null if not updating)
     * @return updated AllergenComposition entity
     * @see UpdateAllergenRequest
     */
    public static AllergenComposition updateEntity(AllergenComposition entity, UpdateAllergenRequest request,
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
