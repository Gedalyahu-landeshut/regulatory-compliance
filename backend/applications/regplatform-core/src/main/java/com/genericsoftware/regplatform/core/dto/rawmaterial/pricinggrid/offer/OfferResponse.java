package com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.offer;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for a raw material site price offer.
 *
 * @param id the offer identifier
 * @param rawmaterialSiteId the parent site association identifier
 * @param currencyCode ISO 4217 currency code
 * @param priceUnitId unit entity identifier
 * @param priceUnitCode short code of the unit (e.g. "kg")
 * @param leadTimeDays delivery lead time in days (nullable)
 * @param validFrom start of offer validity (nullable)
 * @param validTo end of offer validity (nullable)
 * @param createdDate creation timestamp
 * @param modifiedDate last modification timestamp
 * @param createdBy creator username
 * @param modifiedBy last modifier username
 * @since 1.0
 */
public record OfferResponse(UUID id, UUID rawmaterialSiteId, String currencyCode, UUID priceUnitId,
        String priceUnitCode, Integer leadTimeDays, LocalDate validFrom, LocalDate validTo, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
