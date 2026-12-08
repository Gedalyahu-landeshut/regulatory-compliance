package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Response DTO for RawMaterialNaturalIndex.
 *
 * @param id the unique identifier
 * @param rawMaterialId the raw material this natural index belongs to
 * @param isoNaturalContent ISO 16128: Natural Content (may be null)
 * @param isoNaturalOriginContent ISO 16128: Natural Origin Content (may be null)
 * @param isoOrganicContent ISO 16128: Organic Content (may be null)
 * @param isoOrganicOriginContent ISO 16128: Organic Origin Content (may be null)
 * @param cosmosSyntheticGraft COSMOS: Synthetic Graft (may be null)
 * @param cosmosSynthetic COSMOS: Synthetic (may be null)
 * @param cosmosPpai COSMOS: PPAI (may be null)
 * @param cosmosCpai COSMOS: CPAI (may be null)
 * @param cosmosOrganicPpai COSMOS: Organic PPAI (may be null)
 * @param cosmosOrganicCpai COSMOS: Organic CPAI (may be null)
 * @param createdDate when the index was created
 * @param modifiedDate when the index was last modified
 * @param createdBy the user who created the index
 * @param modifiedBy the user who last modified the index
 * @since 4.1.1
 */
public record RawMaterialNaturalIndexResponse(UUID id, UUID rawMaterialId, Optional<BigDecimal> isoNaturalContent,
        Optional<BigDecimal> isoNaturalOriginContent, Optional<BigDecimal> isoOrganicContent,
        Optional<BigDecimal> isoOrganicOriginContent, Optional<BigDecimal> cosmosSyntheticGraft,
        Optional<BigDecimal> cosmosSynthetic, Optional<BigDecimal> cosmosPpai, Optional<BigDecimal> cosmosCpai,
        Optional<BigDecimal> cosmosOrganicPpai, Optional<BigDecimal> cosmosOrganicCpai, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
