package com.genericsoftware.regplatform.core.mapper.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.impurity.ConcentrationUnit;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.Impurity;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityRestriction;
import com.genericsoftware.regplatform.core.domain.referencedata.impurity.RestrictionList;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUse;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.*;
import com.genericsoftware.regplatform.core.mapper.ApplicationMapper;
import com.genericsoftware.regplatform.core.mapper.referencedata.RestrictionListMapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Static utility mapper for ImpurityRestriction entity.
 *
 * @since 1.0
 */
public final class ImpurityRestrictionMapper {

    private ImpurityRestrictionMapper() {
        // Prevent instantiation
    }

    public static ImpurityRestriction toEntity(CreateImpurityRestrictionRequest request, Impurity impurity,
            RestrictionList restrictionList, List<SubstanceApplicationAndUse> applicationsAndUses) {

        BigDecimal concentrationValue = null;
        ConcentrationUnit concentrationUnit = null;

        if (request.maxConcentration() != null) {
            concentrationValue = request.maxConcentration().value();
            concentrationUnit = request.maxConcentration().unit();
        }

        return ImpurityRestriction.builder().impurity(impurity).restrictionList(restrictionList)
                .maxConcentrationValue(concentrationValue).maxConcentrationUnit(concentrationUnit)
                .applications(applicationsAndUses != null ? applicationsAndUses : new ArrayList<>())
                .comment(request.comment()).build();
    }

    public static ImpurityRestrictionResponse toResponse(ImpurityRestriction entity) {
        ConcentrationValueDto concentrationDto = null;
        if (entity.getMaxConcentrationValue() != null && entity.getMaxConcentrationUnit() != null) {
            concentrationDto =
                    new ConcentrationValueDto(entity.getMaxConcentrationValue(), entity.getMaxConcentrationUnit());
        }

        // Extract CAS numbers from the impurity's casNumbers collection
        List<String> casNumbers = entity.getImpurity().getCasNumbers().stream()
                .map(com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityCasNumber::getCasNumberValue)
                .toList();

        return new ImpurityRestrictionResponse(entity.getId(), entity.getImpurity().getId(),
                entity.getImpurity().getName(), casNumbers,
                RestrictionListMapper.toResponse(entity.getRestrictionList()),
                entity.getApplications().stream().map(ApplicationMapper::toResponse).toList(), concentrationDto,
                entity.getComment(), entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(),
                entity.getModifiedBy());
    }

    /**
     * Updates domain entity with values from update request.
     *
     * <p>
     * Applies optional field updates. Only provided fields are modified, allowing partial updates.
     *
     * <p>
     * Note: The restriction list cannot be changed during update. It is a fundamental relationship that should remain
     * immutable after creation.
     *
     * @param entity the entity to update
     * @param request the update request with new values
     * @param applications the new list of applications (if applicationIds were updated)
     * @return the updated entity
     */
    public static ImpurityRestriction updateEntity(ImpurityRestriction entity, UpdateImpurityRestrictionRequest request,
            List<SubstanceApplicationAndUse> applications) {

        // Update applications if provided
        if (applications != null) {
            entity.getApplications().clear();
            entity.getApplications().addAll(applications);
        }

        // Update concentration if provided
        request.maxConcentration().ifPresent(concentration -> {
            if (concentration == null) {
                entity.setMaxConcentrationValue(null);
                entity.setMaxConcentrationUnit(null);
            } else {
                entity.setMaxConcentrationValue(concentration.value());
                entity.setMaxConcentrationUnit(concentration.unit());
            }
        });

        // Update comment if provided
        request.comment().ifPresent(entity::setComment);

        return entity;
    }
}
