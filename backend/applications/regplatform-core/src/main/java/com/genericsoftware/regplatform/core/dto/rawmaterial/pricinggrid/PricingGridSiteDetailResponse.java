package com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid;

import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.offer.OfferResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.packaging.PackagingResponse;
import java.util.List;
import java.util.UUID;

/**
 * Full pricing detail for an expanded site row in the Detailed Pricing Grid.
 *
 * <p>
 * Contains the offer details and the full list of packagings (each with their brackets embedded). This is the response
 * for a single API call that powers the expanded site row, avoiding N+1 requests.
 *
 * @param rawmaterialSiteId the site association identifier
 * @param offer the active offer for this site (nullable when no offer configured yet)
 * @param packagings packagings within the offer, ordered by creation date
 * @since 1.0
 */
public record PricingGridSiteDetailResponse(UUID rawmaterialSiteId, OfferResponse offer,
        List<PackagingResponse> packagings) {
}
