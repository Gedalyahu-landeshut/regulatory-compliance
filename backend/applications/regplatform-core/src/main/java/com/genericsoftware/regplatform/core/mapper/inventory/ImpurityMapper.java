package com.genericsoftware.regplatform.core.mapper.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.impurity.Impurity;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityCasNumber;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityRestriction;
import com.genericsoftware.regplatform.core.domain.inventory.substance.CasNumber;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.CreateImpurityRequest;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ImpurityResponse;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.RestrictionListSummaryDto;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.UpdateImpurityRequest;
import com.genericsoftware.regplatform.core.repository.inventory.substance.CasNumberRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Static utility mapper for Impurity entity.
 *
 * @since 1.0
 */
public final class ImpurityMapper {

    private ImpurityMapper() {
        // Prevent instantiation
    }

    /**
     * Convert CreateImpurityRequest to Impurity entity.
     *
     * <p>
     * Creates an Impurity entity with associated ImpurityCasNumber entities for each CAS number in the request. The
     * bidirectional relationship is properly established. CasNumber entities must be looked up or created separately
     * before calling this method.
     *
     * @param request the create request
     * @param casNumberRepository repository to lookup or create CasNumber entities
     * @return the Impurity entity with CAS numbers
     */
    public static Impurity toEntity(CreateImpurityRequest request, CasNumberRepository casNumberRepository) {
        Impurity impurity = Impurity.builder().name(request.name()).comment(request.comment()).build();

        // Create ImpurityCasNumber entities and establish bidirectional relationship
        if (request.casNumbers() != null && !request.casNumbers().isEmpty()) {
            List<ImpurityCasNumber> casNumberEntities = request.casNumbers().stream().map(casValue -> {
                // Lookup or create CasNumber entity
                CasNumber casNumber = casNumberRepository.findByValue(casValue)
                        .orElseGet(() -> casNumberRepository.save(CasNumber.builder().value(casValue).build()));
                return ImpurityCasNumber.builder().impurity(impurity).casNumber(casNumber).build();
            }).toList();
            impurity.setCasNumbers(new ArrayList<>(casNumberEntities));
        }

        return impurity;
    }

    /**
     * Convert Impurity entity to ImpurityResponse (without restriction lists).
     *
     * @param entity the Impurity entity
     * @return the response DTO with empty restriction list
     */
    public static ImpurityResponse toResponse(Impurity entity) {
        List<String> casNumbers = entity.getCasNumbers().stream().map(ImpurityCasNumber::getCasNumberValue).toList();

        return new ImpurityResponse(entity.getId(), entity.getName(), casNumbers, entity.getComment(),
                Collections.emptyList(), entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(),
                entity.getModifiedBy());
    }

    /**
     * Convert Impurity entity to ImpurityResponse with restriction list summaries.
     *
     * @param entity the Impurity entity
     * @param restrictions list of ImpurityRestriction entities
     * @return the response DTO with populated restriction lists
     */
    public static ImpurityResponse toResponseWithRestrictions(Impurity entity, List<ImpurityRestriction> restrictions) {
        List<String> casNumbers = entity.getCasNumbers().stream().map(ImpurityCasNumber::getCasNumberValue).toList();

        List<RestrictionListSummaryDto> restrictionListSummaries = restrictions.stream()
                .map(restriction -> new RestrictionListSummaryDto(restriction.getRestrictionList().getId(),
                        restriction.getRestrictionList().getName()))
                .distinct().toList();

        return new ImpurityResponse(entity.getId(), entity.getName(), casNumbers, entity.getComment(),
                restrictionListSummaries, entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(),
                entity.getModifiedBy());
    }

    /**
     * Update Impurity entity from UpdateImpurityRequest (partial update).
     *
     * <p>
     * For CAS numbers, performs smart update: removes CAS numbers not in new list, keeps existing CAS numbers that
     * match, and adds only new CAS numbers not already present. This avoids constraint violations on the unique
     * (impurity_id, cas_number_value) constraint. Uses Optional.ifPresent() to update only fields that are present in
     * the request.
     *
     * @param entity the Impurity entity to update
     * @param request the update request
     * @param casNumberRepository repository to lookup or create CasNumber entities
     */
    public static void updateEntity(Impurity entity, UpdateImpurityRequest request,
            CasNumberRepository casNumberRepository) {
        request.name().ifPresent(entity::setName);
        request.comment().ifPresent(entity::setComment);

        // Smart update of CAS numbers if provided
        request.casNumbers().ifPresent(casNumbersList -> {
            if (casNumbersList == null || casNumbersList.isEmpty()) {
                // If new list is empty, remove all CAS numbers
                entity.getCasNumbers().clear();
            } else {
                // 1. DELETE: Remove CAS numbers NOT in new list
                entity.getCasNumbers()
                        .removeIf(existingCas -> !casNumbersList.contains(existingCas.getCasNumberValue()));

                // 2. KEEP: CAS numbers that exist in both old and new lists remain unchanged

                // 3. INSERT: Add only NEW CAS numbers not already present
                List<String> existingCasValues =
                        entity.getCasNumbers().stream().map(ImpurityCasNumber::getCasNumberValue).toList();

                List<ImpurityCasNumber> newCasNumbers =
                        casNumbersList.stream().filter(cas -> !existingCasValues.contains(cas)).map(casValue -> {
                            // Lookup or create CasNumber entity
                            CasNumber casNumber = casNumberRepository.findByValue(casValue).orElseGet(
                                    () -> casNumberRepository.save(CasNumber.builder().value(casValue).build()));
                            return ImpurityCasNumber.builder().impurity(entity).casNumber(casNumber).build();
                        }).toList();

                entity.getCasNumbers().addAll(newCasNumbers);
            }
        });
    }
}
