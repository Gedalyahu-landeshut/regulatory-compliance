package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Request DTO for creating a RawMaterialNaturalIndex entry.
 *
 * <p>
 * Tracks natural content indicators based on ISO 16128 and COSMOS standards. The raw material ID is provided as a path
 * variable in the request URL, not in the request body. All fields are optional to allow creating an index with partial
 * data. Validation of field content (when present) is performed in the service layer to avoid conflicts with Optional
 * type constraints.
 *
 * @param isoNaturalContent ISO 16128: Natural Content (optional, 0 to 100 when provided, stored as NUMERIC(7,4) up to 4
 * decimal places)
 * @param isoNaturalOriginContent ISO 16128: Natural Origin Content (optional, 0 to 100 when provided, stored as
 * NUMERIC(7,4) up to 4 decimal places)
 * @param isoOrganicContent ISO 16128: Organic Content (optional, 0 to 100 when provided, stored as NUMERIC(7,4) up to 4
 * decimal places)
 * @param isoOrganicOriginContent ISO 16128: Organic Origin Content (optional, 0 to 100 when provided, stored as
 * NUMERIC(7,4) up to 4 decimal places)
 * @param cosmosSyntheticGraft COSMOS: Synthetic Graft (optional, 0 to 100 when provided, stored as NUMERIC(9,6) up to 6
 * decimal places)
 * @param cosmosSynthetic COSMOS: Synthetic (optional, 0 to 100 when provided, stored as NUMERIC(9,6) up to 6 decimal
 * places)
 * @param cosmosPpai COSMOS: PPAI (optional, 0 to 100 when provided, stored as NUMERIC(9,6) up to 6 decimal places)
 * @param cosmosCpai COSMOS: CPAI (optional, 0 to 100 when provided, stored as NUMERIC(9,6) up to 6 decimal places)
 * @param cosmosOrganicPpai COSMOS: Organic PPAI (optional, 0 to 100 when provided, stored as NUMERIC(9,6) up to 6
 * decimal places)
 * @param cosmosOrganicCpai COSMOS: Organic CPAI (optional, 0 to 100 when provided, stored as NUMERIC(9,6) up to 6
 * decimal places)
 * @since 4.1.1
 */
public record CreateRawMaterialNaturalIndexRequest(Optional<BigDecimal> isoNaturalContent,
        Optional<BigDecimal> isoNaturalOriginContent, Optional<BigDecimal> isoOrganicContent,
        Optional<BigDecimal> isoOrganicOriginContent, Optional<BigDecimal> cosmosSyntheticGraft,
        Optional<BigDecimal> cosmosSynthetic, Optional<BigDecimal> cosmosPpai, Optional<BigDecimal> cosmosCpai,
        Optional<BigDecimal> cosmosOrganicPpai, Optional<BigDecimal> cosmosOrganicCpai) {
}
