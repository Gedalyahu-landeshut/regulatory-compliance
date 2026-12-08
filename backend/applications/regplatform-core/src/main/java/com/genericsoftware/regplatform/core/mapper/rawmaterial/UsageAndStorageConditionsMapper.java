package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.UsageAndStorageConditions;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.CarbonFootprintUnit;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateUsageAndStorageConditionsRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateUsageAndStorageConditionsRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UsageAndStorageConditionsResponse;

import java.util.List;
import java.util.UUID;

/**
 * Mapper for UsageAndStorageConditions entity and DTOs.
 *
 * <p>
 * Provides static utility methods for converting between entity and DTO representations.
 *
 * @since 1.0
 */
public final class UsageAndStorageConditionsMapper {

    private UsageAndStorageConditionsMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a create request to an entity.
     *
     * @param rawMaterialId the raw material ID
     * @param request the creation request
     * @return the entity
     */
    public static UsageAndStorageConditions toEntity(UUID rawMaterialId,
            CreateUsageAndStorageConditionsRequest request) {
        return UsageAndStorageConditions.builder().rawMaterialId(rawMaterialId)
                .incompatibility(request.incompatibility()).formulationGuidance(request.formulationGuidance())
                .storageConditions(request.storageConditions()).shelfLifeMonths(request.shelfLifeMonths())
                .density(request.density()).solubility(request.solubility()).carbonFootprint(request.carbonFootprint())
                .usagePercentageMin(request.usagePercentageMin()).usagePercentageMax(request.usagePercentageMax())
                .disposalInformation(request.disposalInformation()).build();
    }

    /**
     * Converts an entity to a response.
     *
     * @param entity the entity
     * @return the response
     */
    public static UsageAndStorageConditionsResponse toResponse(UsageAndStorageConditions entity) {
        String carbonFootprintUnitName =
                entity.getCarbonFootprintUnit() != null ? entity.getCarbonFootprintUnit().getName() : null;

        return new UsageAndStorageConditionsResponse(entity.getRawMaterialId(), entity.getIncompatibility(),
                entity.getFormulationGuidance(), entity.getStorageConditions(), entity.getShelfLifeMonths(),
                entity.getDensity(), entity.getSolubility(), entity.getCarbonFootprint(),
                entity.getCarbonFootprintUnit() != null ? entity.getCarbonFootprintUnit().getId() : null,
                carbonFootprintUnitName, entity.getUsagePercentageMin(), entity.getUsagePercentageMax(),
                entity.getDisposalInformation(), entity.getCreatedDate(), entity.getModifiedDate(),
                entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of entities to responses.
     *
     * @param entities the entities
     * @return the responses
     */
    public static List<UsageAndStorageConditionsResponse> toResponseList(List<UsageAndStorageConditions> entities) {
        return entities.stream().map(UsageAndStorageConditionsMapper::toResponse).toList();
    }

    /**
     * Updates an entity from a request.
     *
     * <p>
     * Only fields present in the request are updated.
     *
     * @param entity the entity to update
     * @param request the update request
     * @param carbonFootprintUnit the carbon footprint unit to set (if any)
     * @return the updated entity
     */
    public static UsageAndStorageConditions updateEntity(UsageAndStorageConditions entity,
            UpdateUsageAndStorageConditionsRequest request, CarbonFootprintUnit carbonFootprintUnit) {
        request.incompatibility().ifPresent(entity::setIncompatibility);
        request.formulationGuidance().ifPresent(entity::setFormulationGuidance);
        request.storageConditions().ifPresent(entity::setStorageConditions);
        request.shelfLifeMonths().ifPresent(entity::setShelfLifeMonths);
        request.density().ifPresent(entity::setDensity);
        request.solubility().ifPresent(entity::setSolubility);
        request.carbonFootprint().ifPresent(entity::setCarbonFootprint);
        request.usagePercentageMin().ifPresent(entity::setUsagePercentageMin);
        request.usagePercentageMax().ifPresent(entity::setUsagePercentageMax);
        request.disposalInformation().ifPresent(entity::setDisposalInformation);

        if (request.carbonFootprintUnitId().isPresent()) {
            entity.setCarbonFootprintUnit(carbonFootprintUnit);
        }

        return entity;
    }
}
