package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSiteOffer;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSitePackaging;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.offer.OfferCreateRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.offer.OfferResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.offer.OfferUpdateRequest;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.OfferMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSiteOfferRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSitePackagingRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSiteRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing {@link RawmaterialSiteOffer} entities.
 *
 * <p>
 * Enforces the one-offer-per-site invariant. On {@code createOrUpdate}, if an offer already exists for the site it is
 * updated in-place; otherwise a new one is created. This avoids any need for the caller to distinguish create vs
 * update.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class OfferService {

    private final RawmaterialSiteOfferRepository offerRepository;
    private final RawmaterialSiteRepository siteRepository;
    private final RawmaterialSitePackagingRepository packagingRepository;

    /**
     * Creates a new offer for the given site, or updates it in-place if one already exists.
     *
     * @param rawmaterialSiteId the parent site association identifier
     * @param request the create/update request
     * @return the resulting offer response
     * @throws ResourceNotFoundException if the rawmaterial site does not exist
     */
    public OfferResponse createOrUpdate(UUID rawmaterialSiteId, OfferCreateRequest request) {
        log.info("Create-or-update offer for rawmaterial site: {}", rawmaterialSiteId);

        if (!siteRepository.existsById(rawmaterialSiteId)) {
            throw new ResourceNotFoundException("exception.rawmaterial.site.not.found.by.id", rawmaterialSiteId);
        }

        RawmaterialSiteOffer offer = offerRepository.findByRawmaterialSiteId(rawmaterialSiteId).orElseGet(() -> {
            log.info("No offer found for site {}; creating new one", rawmaterialSiteId);
            return OfferMapper.toEntity(request, rawmaterialSiteId);
        });

        UUID previousPriceUnitId = offer.getPriceUnitId();

        if (offer.getId() != null) {
            log.info("Offer {} already exists for site {}; updating in-place", offer.getId(), rawmaterialSiteId);
            applyCreate(request, offer);
        }

        RawmaterialSiteOffer saved = offerRepository.save(offer);
        cascadePriceUnitToPackagings(saved, previousPriceUnitId);
        log.info("Offer {} saved for site {}", saved.getId(), rawmaterialSiteId);
        return toResponse(saved);
    }

    /**
     * Partially updates an existing offer.
     *
     * @param offerId the offer identifier
     * @param request the update request (all fields optional)
     * @return the updated offer response
     * @throws ResourceNotFoundException if the offer does not exist
     */
    public OfferResponse update(UUID offerId, OfferUpdateRequest request) {
        log.info("Updating offer: {}", offerId);

        RawmaterialSiteOffer entity = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.offer.not.found.by.id", offerId));

        UUID previousPriceUnitId = entity.getPriceUnitId();

        OfferMapper.updateEntity(request, entity);
        RawmaterialSiteOffer saved = offerRepository.save(entity);
        cascadePriceUnitToPackagings(saved, previousPriceUnitId);
        log.info("Offer {} updated", offerId);
        return toResponse(saved);
    }

    /**
     * Returns the offer for the given site, or empty if none exists.
     *
     * @param rawmaterialSiteId the parent site association identifier
     * @return the offer response, or empty
     */
    @Transactional(readOnly = true)
    public Optional<OfferResponse> getOfferBySite(UUID rawmaterialSiteId) {
        return offerRepository.findByRawmaterialSiteId(rawmaterialSiteId).map(this::toResponse);
    }

    // -------------------------------------------------------------------------
    // Package-private — for PricingGridService
    // -------------------------------------------------------------------------

    Optional<RawmaterialSiteOffer> findEntityBySite(UUID rawmaterialSiteId) {
        return offerRepository.findByRawmaterialSiteId(rawmaterialSiteId);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /**
     * Re-points every packaging of this offer at the offer's price unit when that unit has changed.
     *
     * <p>
     * A packaging is always sized in the unit its offer is priced in, so {@code pack_size_unit_id} is a copy of the
     * offer's {@code price_unit_id} rather than an independent choice — the create/edit dialog renders it read-only for
     * that reason. The copy has to be kept in step here, because changing the offer's unit would otherwise leave the
     * children on the old one and the grid would show a "50.00 EUR/L" offer above "10 Kg" packagings.
     *
     * <p>
     * <strong>Only the unit moves; {@code pack_size} is deliberately left alone.</strong> The number is not converted,
     * so a 10 Kg bag becomes a 10 L bag, not a 10-Kg-worth-of-litres bag. There is no conversion factor between weight
     * and volume without a density the system does not hold, so any arithmetic here would be invented. The same applies
     * to the brackets hanging off each packaging: their quantities are expressed in this unit and are likewise
     * re-labelled, not recomputed. Changing an offer's unit is therefore a re-statement of what the numbers mean, and
     * the caller is expected to review the figures afterwards.
     *
     * <p>
     * No-ops when the unit is unchanged, which is the common case for every other field of an offer edit.
     *
     * @param offer the saved offer, carrying the new price unit
     * @param previousPriceUnitId the unit the offer carried before this write, or {@code null} for a new offer
     */
    private void cascadePriceUnitToPackagings(RawmaterialSiteOffer offer, UUID previousPriceUnitId) {
        UUID newPriceUnitId = offer.getPriceUnitId();
        if (newPriceUnitId == null || newPriceUnitId.equals(previousPriceUnitId)) {
            return;
        }

        List<RawmaterialSitePackaging> packagings =
                packagingRepository.findByOfferIdOrderByCreatedDateAsc(offer.getId());
        if (packagings.isEmpty()) {
            return;
        }

        packagings.forEach(packaging -> packaging.setPackSizeUnitId(newPriceUnitId));
        packagingRepository.saveAll(packagings);
        log.info("Offer {} price unit changed {} -> {}; re-pointed {} packaging(s) at the new unit", offer.getId(),
                previousPriceUnitId, newPriceUnitId, packagings.size());
    }

    private void applyCreate(OfferCreateRequest request, RawmaterialSiteOffer entity) {
        entity.setCurrencyCode(request.currencyCode());
        entity.setPriceUnitId(request.priceUnitId());
        entity.setLeadTimeDays(request.leadTimeDays());
        entity.setValidFrom(request.validFrom());
        entity.setValidTo(request.validTo());
    }

    private OfferResponse toResponse(RawmaterialSiteOffer entity) {
        return offerRepository.findById(entity.getId()).map(OfferMapper::toResponse).orElseThrow();
    }
}
