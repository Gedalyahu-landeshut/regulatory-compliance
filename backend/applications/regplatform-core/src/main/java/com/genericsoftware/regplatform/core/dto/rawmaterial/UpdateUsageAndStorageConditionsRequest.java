package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for updating usage and storage conditions for a raw material.
 *
 * <p>
 * All fields are optional to support partial updates.
 *
 * @since 1.0
 */
public record UpdateUsageAndStorageConditionsRequest(Optional<String> incompatibility,
        Optional<String> formulationGuidance, Optional<String> storageConditions, Optional<Integer> shelfLifeMonths,
        Optional<BigDecimal> density, Optional<String> solubility, Optional<BigDecimal> carbonFootprint,
        Optional<UUID> carbonFootprintUnitId, Optional<BigDecimal> usagePercentageMin,
        Optional<BigDecimal> usagePercentageMax, Optional<String> disposalInformation) {
}
