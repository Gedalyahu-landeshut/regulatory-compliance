package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.ImpurityComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.RawMaterialComposition;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.Impurity;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.CreateImpurityCompositionRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.ImpurityCompositionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.UpdateImpurityCompositionRequest;

import java.util.List;

/**
 * Static mapper for ImpurityComposition entities and DTOs.
 *
 * <p>
 * Converts between domain entities and request/response DTOs. Handles extraction of impurity metadata (name, CAS
 * numbers, restrictions) for response DTOs.
 *
 * @since 1.0
 */
public final class ImpurityCompositionMapper {

    private ImpurityCompositionMapper() {
        // Prevent instantiation
    }

    /**
     * Convert a create request to a new ImpurityComposition entity.
     *
     * @param request the create request
     * @param composition the parent composition
     * @param impurity the referenced impurity
     * @return new ImpurityComposition entity
     */
    public static ImpurityComposition toEntity(CreateImpurityCompositionRequest request,
            RawMaterialComposition composition, Impurity impurity) {
        return ImpurityComposition.builder().composition(composition).impurity(impurity)
                .minConcentration(request.minConcentration()).maxConcentration(request.maxConcentration())
                .concentrationUnit(request.concentrationUnit()).comment(request.comment()).build();
    }

    /**
     * Convert an ImpurityComposition entity to a response DTO.
     *
     * <p>
     * Extracts impurity metadata (name, CAS numbers) and restriction tags (IFRA, SVHC, etc.) from the referenced
     * impurity and its restrictions.
     *
     * @param entity the impurity composition entity
     * @return response DTO with metadata and restriction tags
     */
    public static ImpurityCompositionResponse toResponse(ImpurityComposition entity) {
        Impurity impurity = entity.getImpurity();

        // Extract CAS numbers from the impurity
        List<String> casNumbers = impurity.getCasNumberValues();

        // Extract restriction tags (restriction list names)
        List<String> restrictionTags = impurity.getRestrictions().stream()
                .map(restriction -> restriction.getRestrictionList().getName()).distinct().sorted().toList();

        return new ImpurityCompositionResponse(entity.getId(), impurity.getId(), impurity.getName(), casNumbers,
                entity.getMinConcentration(), entity.getMaxConcentration(), entity.getConcentrationUnit(),
                entity.getComment(), restrictionTags, entity.getCreatedBy(), entity.getCreatedDate(),
                entity.getModifiedBy(), entity.getModifiedDate());
    }

    /**
     * Convert a list of ImpurityComposition entities to response DTOs.
     *
     * @param entities list of entities
     * @return list of response DTOs
     */
    public static List<ImpurityCompositionResponse> toResponseList(List<ImpurityComposition> entities) {
        return entities.stream().map(ImpurityCompositionMapper::toResponse).toList();
    }

    /**
     * Update an ImpurityComposition entity from an update request.
     *
     * <p>
     * Only updates fields that are present in the Optional fields of the request. The impurity reference itself cannot
     * be changed.
     *
     * @param entity the entity to update
     * @param request the update request
     * @return the updated entity
     */
    public static ImpurityComposition updateEntity(ImpurityComposition entity,
            UpdateImpurityCompositionRequest request) {
        request.minConcentration().ifPresent(entity::setMinConcentration);
        request.maxConcentration().ifPresent(entity::setMaxConcentration);
        request.concentrationUnit().ifPresent(entity::setConcentrationUnit);
        request.comment().ifPresent(entity::setComment);

        return entity;
    }
}
