package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for usage and storage conditions.
 *
 * @since 1.0
 */
public record UsageAndStorageConditionsResponse(UUID rawMaterialId, String incompatibility, String formulationGuidance,
        String storageConditions, Integer shelfLifeMonths, BigDecimal density, String solubility,
        BigDecimal carbonFootprint, UUID carbonFootprintUnitId, String carbonFootprintUnitName,
        BigDecimal usagePercentageMin, BigDecimal usagePercentageMax, String disposalInformation,
        ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
