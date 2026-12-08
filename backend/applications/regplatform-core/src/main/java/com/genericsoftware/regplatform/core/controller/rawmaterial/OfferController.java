package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.offer.OfferCreateRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.offer.OfferResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.offer.OfferUpdateRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.OfferService;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for managing price offers on raw material sites.
 *
 * <p>
 * One offer per site is enforced at the DB level. The {@code POST} endpoint behaves as an upsert: if an offer already
 * exists for the site it is updated in-place; otherwise a new one is created.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/rawmaterial-sites/{siteId}/offer")
@RequiredArgsConstructor
public class OfferController {

    private static final Logger logger = LoggerFactory.getLogger(OfferController.class);

    private final OfferService service;

    /**
     * Creates or updates the offer for a rawmaterial site.
     *
     * @param siteId the rawmaterial site association identifier
     * @param request the offer data
     * @return 200 OK with the resulting offer
     */
    @PostMapping
    public ResponseEntity<OfferResponse> createOrUpdate(@PathVariable UUID siteId,
            @Valid @RequestBody OfferCreateRequest request) {
        logger.info("POST /v1/rawmaterial-sites/{}/offer", siteId);
        return ResponseEntity.ok(service.createOrUpdate(siteId, request));
    }

    /**
     * Partially updates the offer for a rawmaterial site.
     *
     * @param siteId the rawmaterial site association identifier (used to locate the offer)
     * @param request the partial update
     * @return 200 OK with the updated offer
     */
    @PutMapping
    public ResponseEntity<OfferResponse> update(@PathVariable UUID siteId,
            @Valid @RequestBody OfferUpdateRequest request) {
        logger.info("PUT /v1/rawmaterial-sites/{}/offer", siteId);
        return service.getOfferBySite(siteId).map(existing -> ResponseEntity.ok(service.update(existing.id(), request)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Returns the offer for a rawmaterial site, if one exists.
     *
     * @param siteId the rawmaterial site association identifier
     * @return 200 OK with the offer, or 204 No Content if none configured
     */
    @GetMapping
    public ResponseEntity<OfferResponse> getOffer(@PathVariable UUID siteId) {
        logger.debug("GET /v1/rawmaterial-sites/{}/offer", siteId);
        return service.getOfferBySite(siteId).map(ResponseEntity::ok).orElse(ResponseEntity.noContent().build());
    }
}
