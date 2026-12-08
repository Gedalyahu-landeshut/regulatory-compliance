package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for creating usage and storage conditions for a raw material.
 *
 * <p>
 * The raw material ID is provided as a path variable in the request URL, not in the request body. All fields are
 * optional to support partial data entry.
 *
 * @since 1.0
 */
public record CreateUsageAndStorageConditionsRequest(String incompatibility, String formulationGuidance,
        String storageConditions, Integer shelfLifeMonths, BigDecimal density, String solubility,
        BigDecimal carbonFootprint, UUID carbonFootprintUnitId, BigDecimal usagePercentageMin,
        BigDecimal usagePercentageMax, String disposalInformation) {
}
