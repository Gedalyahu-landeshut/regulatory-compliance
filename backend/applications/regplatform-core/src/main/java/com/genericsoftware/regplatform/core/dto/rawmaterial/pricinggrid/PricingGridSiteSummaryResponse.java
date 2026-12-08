package com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Per-site summary of pricing data for the collapsed view of the Detailed Pricing Grid card.
 *
 * <p>
 * The best price is the lowest unit price across all brackets and all packagings of this site's active offer. The offer
 * currency and price unit are used for display.
 *
 * @param rawmaterialSiteId the parent site association identifier
 * @param siteId production site identifier
 * @param siteName production site display name
 * @param rawmaterialCode site-specific RM code (nullable)
 * @param packagingCount number of packagings configured in this site's offer
 * @param bestPrice lowest price across all brackets and packagings (nullable when no brackets)
 * @param bestPriceCurrencyCode currency code of the offer (same for all brackets)
 * @param bestPriceUnitCode unit code of the offer's price unit
 * @since 1.0
 */
public record PricingGridSiteSummaryResponse(UUID rawmaterialSiteId, UUID siteId, String siteName,
        String rawmaterialCode, int packagingCount, BigDecimal bestPrice, String bestPriceCurrencyCode,
        String bestPriceUnitCode) {
}
