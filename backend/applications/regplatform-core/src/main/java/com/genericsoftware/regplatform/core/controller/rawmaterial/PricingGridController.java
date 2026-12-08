package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.PricingGridSiteDetailResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.PricingGridSiteSummaryResponse;
import com.genericsoftware.regplatform.core.service.rawmaterial.PricingGridService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Read-only controller for the Detailed Pricing Grid.
 *
 * <p>
 * Provides two views of pricing data:
 * <ul>
 * <li>Summary list — per-site collapsed view showing packaging count and best price.</li>
 * <li>Site detail — full nested offer + packagings + brackets for one site (expanded view).</li>
 * </ul>
 *
 * @since 1.0
 */
@RestController
@RequiredArgsConstructor
public class PricingGridController {

    private static final Logger logger = LoggerFactory.getLogger(PricingGridController.class);

    private final PricingGridService service;

    /**
     * Returns per-site pricing summaries for the collapsed card view.
     *
     * @param rawmaterialId the raw material identifier
     * @return 200 OK with the list of site summaries (one per site with an offer)
     */
    @GetMapping("/v1/price-brackets/summary")
    public ResponseEntity<List<PricingGridSiteSummaryResponse>> getSummaries(@RequestParam UUID rawmaterialId) {
        logger.debug("GET /v1/price-brackets/summary?rawmaterialId={}", rawmaterialId);
        return ResponseEntity.ok(service.getSummaries(rawmaterialId));
    }

    /**
     * Returns the full pricing detail for a single site (offer + all packagings + all brackets).
     *
     * @param siteId the rawmaterial site association identifier
     * @return 200 OK with the detail response
     */
    @GetMapping("/v1/rawmaterial-sites/{siteId}/pricing-detail")
    public ResponseEntity<PricingGridSiteDetailResponse> getDetail(@PathVariable UUID siteId) {
        logger.debug("GET /v1/rawmaterial-sites/{}/pricing-detail", siteId);
        return ResponseEntity.ok(service.getDetail(siteId));
    }
}
