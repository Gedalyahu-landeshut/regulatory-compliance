package com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.packaging;

import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.bracket.BracketResponse;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for a packaging within a price offer.
 *
 * <p>
 * Includes the full list of brackets so the frontend can render a packaging block without additional requests.
 *
 * @param id the packaging identifier
 * @param offerId the parent offer identifier
 * @param packagingTypeId the packaging type reference ID
 * @param packagingTypeCode short code of the packaging type (e.g. "DRUM")
 * @param packagingTypeLabel display label of the packaging type (e.g. "Drum")
 * @param packSize pack size value (also the MOQ)
 * @param packSizeUnitId unit entity identifier for the pack size
 * @param packSizeUnitCode short code of the pack size unit (e.g. "kg")
 * @param brackets price brackets for this packaging, ordered by qty_from ascending
 * @param createdDate creation timestamp
 * @param modifiedDate last modification timestamp
 * @param createdBy creator username
 * @param modifiedBy last modifier username
 * @since 1.0
 */
public record PackagingResponse(UUID id, UUID offerId, UUID packagingTypeId, String packagingTypeCode,
        String packagingTypeLabel, BigDecimal packSize, UUID packSizeUnitId, String packSizeUnitCode,
        List<BracketResponse> brackets, ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy,
        String modifiedBy) {
}
