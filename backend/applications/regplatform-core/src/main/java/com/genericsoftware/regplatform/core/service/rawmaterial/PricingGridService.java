package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSiteOffer;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSitePackaging;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSitePriceBracket;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.PricingGridSiteDetailResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.PricingGridSiteSummaryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.bracket.BracketResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.offer.OfferResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.packaging.PackagingResponse;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.OfferMapper;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.PackagingMapper;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.PriceBracketMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSiteOfferRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSitePackagingRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSitePriceBracketRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read-only aggregation service for the Detailed Pricing Grid.
 *
 * <p>
 * Provides two views of pricing data for a raw material:
 * <ul>
 * <li><b>Summary</b> — one entry per site that has an offer, showing packaging count and best (lowest) price across all
 * packagings and brackets. Consumed by the collapsed card view.</li>
 * <li><b>Detail</b> — full nested offer + packagings + brackets for a single site. Consumed when a site row is
 * expanded.</li>
 * </ul>
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class PricingGridService {

    private final RawmaterialSiteOfferRepository offerRepository;
    private final RawmaterialSitePackagingRepository packagingRepository;
    private final RawmaterialSitePriceBracketRepository bracketRepository;

    /**
     * Returns per-site pricing summaries for all sites of a raw material that have an offer configured.
     *
     * <p>
     * Best price = the lowest {@code price} across all brackets of all packagings within the site's offer.
     *
     * @param rawmaterialId the raw material identifier
     * @return list of site summaries (one per site with an offer)
     */
    public List<PricingGridSiteSummaryResponse> getSummaries(UUID rawmaterialId) {
        log.debug("Computing pricing summaries for rawmaterial: {}", rawmaterialId);

        List<RawmaterialSiteOffer> offers = offerRepository.findAllByRawmaterialId(rawmaterialId);
        List<PricingGridSiteSummaryResponse> summaries = new ArrayList<>();

        for (RawmaterialSiteOffer offer : offers) {
            List<RawmaterialSitePackaging> packagings =
                    packagingRepository.findByOfferIdOrderByCreatedDateAsc(offer.getId());

            int packagingCount = packagings.size();

            List<RawmaterialSitePriceBracket> allBrackets = packagings.stream()
                    .flatMap(p -> bracketRepository.findByPackagingIdOrderByQtyFromAsc(p.getId()).stream()).toList();

            BigDecimal bestPrice = allBrackets.stream().map(RawmaterialSitePriceBracket::getPrice)
                    .min(Comparator.naturalOrder()).orElse(null);

            String currencyCode = offer.getCurrencyCode();
            String priceUnitCode = offer.getPriceUnit() != null ? offer.getPriceUnit().getCode() : null;

            String siteName = null;
            UUID siteId = null;
            String rawmaterialCode = null;
            if (offer.getRawmaterialSite() != null) {
                var site = offer.getRawmaterialSite();
                rawmaterialCode = site.getRawmaterialCode();
                if (site.getSite() != null) {
                    siteId = site.getSite().getId();
                    siteName = site.getSite().getName();
                }
            }

            summaries.add(new PricingGridSiteSummaryResponse(offer.getRawmaterialSiteId(), siteId, siteName,
                    rawmaterialCode, packagingCount, bestPrice, currencyCode, priceUnitCode));
        }

        return summaries;
    }

    /**
     * Returns the full pricing detail for a single site: its offer, all packagings, and all brackets per packaging.
     *
     * @param rawmaterialSiteId the site association identifier
     * @return the detail response (offer may be null if none configured)
     */
    public PricingGridSiteDetailResponse getDetail(UUID rawmaterialSiteId) {
        log.debug("Fetching pricing detail for rawmaterial site: {}", rawmaterialSiteId);

        Optional<RawmaterialSiteOffer> offerOpt = offerRepository.findByRawmaterialSiteId(rawmaterialSiteId);

        OfferResponse offerResponse = offerOpt.map(OfferMapper::toResponse).orElse(null);

        List<PackagingResponse> packagingResponses = List.of();
        if (offerOpt.isPresent()) {
            UUID offerId = offerOpt.get().getId();
            List<RawmaterialSitePackaging> packagings = packagingRepository.findByOfferIdOrderByCreatedDateAsc(offerId);

            packagingResponses = packagings.stream().map(pkg -> {
                List<BracketResponse> brackets = PriceBracketMapper
                        .toResponseList(bracketRepository.findByPackagingIdOrderByQtyFromAsc(pkg.getId()));
                return PackagingMapper.toResponse(pkg, brackets);
            }).toList();
        }

        return new PricingGridSiteDetailResponse(rawmaterialSiteId, offerResponse, packagingResponses);
    }
}
