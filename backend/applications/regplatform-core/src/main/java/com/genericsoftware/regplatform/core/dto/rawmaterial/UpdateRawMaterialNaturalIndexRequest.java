package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Request DTO for updating an existing RawMaterialNaturalIndex.
 *
 * <p>
 * All fields are optional to support partial updates. Validation of field content (when present) is performed in the
 * service layer to avoid conflicts with Optional type constraints.
 *
 * @param isoNaturalContent ISO 16128: Natural Content (optional, 0-100 when provided)
 * @param isoNaturalOriginContent ISO 16128: Natural Origin Content (optional, 0-100 when provided)
 * @param isoOrganicContent ISO 16128: Organic Content (optional, 0-100 when provided)
 * @param isoOrganicOriginContent ISO 16128: Organic Origin Content (optional, 0-100 when provided)
 * @param cosmosSyntheticGraft COSMOS: Synthetic Graft (optional, 0-100 when provided)
 * @param cosmosSynthetic COSMOS: Synthetic (optional, 0-100 when provided)
 * @param cosmosPpai COSMOS: PPAI (optional, 0-100 when provided)
 * @param cosmosCpai COSMOS: CPAI (optional, 0-100 when provided)
 * @param cosmosOrganicPpai COSMOS: Organic PPAI (optional, 0-100 when provided)
 * @param cosmosOrganicCpai COSMOS: Organic CPAI (optional, 0-100 when provided)
 * @since 4.1.1
 */
public record UpdateRawMaterialNaturalIndexRequest(Optional<BigDecimal> isoNaturalContent,
        Optional<BigDecimal> isoNaturalOriginContent, Optional<BigDecimal> isoOrganicContent,
        Optional<BigDecimal> isoOrganicOriginContent, Optional<BigDecimal> cosmosSyntheticGraft,
        Optional<BigDecimal> cosmosSynthetic, Optional<BigDecimal> cosmosPpai, Optional<BigDecimal> cosmosCpai,
        Optional<BigDecimal> cosmosOrganicPpai, Optional<BigDecimal> cosmosOrganicCpai) {
}
