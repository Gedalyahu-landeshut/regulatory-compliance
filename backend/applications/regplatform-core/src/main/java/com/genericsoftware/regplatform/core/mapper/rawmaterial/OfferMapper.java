package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSiteOffer;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.offer.OfferCreateRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.offer.OfferResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.offer.OfferUpdateRequest;
import java.util.UUID;

/**
 * Static utility mapper for {@link RawmaterialSiteOffer}.
 *
 * @since 1.0
 */
public final class OfferMapper {

    private OfferMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a {@link OfferCreateRequest} to a new entity.
     *
     * @param request the create request
     * @param rawmaterialSiteId the parent site association identifier
     * @return a new unsaved entity
     */
    public static RawmaterialSiteOffer toEntity(OfferCreateRequest request, UUID rawmaterialSiteId) {
        return RawmaterialSiteOffer.builder().rawmaterialSiteId(rawmaterialSiteId).currencyCode(request.currencyCode())
                .priceUnitId(request.priceUnitId()).leadTimeDays(request.leadTimeDays()).validFrom(request.validFrom())
                .validTo(request.validTo()).build();
    }

    /**
     * Applies fields from an {@link OfferUpdateRequest} onto an existing entity (partial update).
     *
     * @param request the update request
     * @param entity the entity to modify in-place
     */
    public static void updateEntity(OfferUpdateRequest request, RawmaterialSiteOffer entity) {
        request.currencyCode().ifPresent(entity::setCurrencyCode);
        request.priceUnitId().ifPresent(entity::setPriceUnitId);
        request.leadTimeDays().ifPresent(entity::setLeadTimeDays);
        request.validFrom().ifPresent(entity::setValidFrom);
        request.validTo().ifPresent(entity::setValidTo);
    }

    /**
     * Converts a fully-loaded entity to a response DTO.
     *
     * @param entity the entity (priceUnit association must be loaded)
     * @return the response DTO
     */
    public static OfferResponse toResponse(RawmaterialSiteOffer entity) {
        if (entity == null) {
            return null;
        }
        String priceUnitCode = entity.getPriceUnit() != null ? entity.getPriceUnit().getCode() : null;
        return new OfferResponse(entity.getId(), entity.getRawmaterialSiteId(), entity.getCurrencyCode(),
                entity.getPriceUnitId(), priceUnitCode, entity.getLeadTimeDays(), entity.getValidFrom(),
                entity.getValidTo(), entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(),
                entity.getModifiedBy());
    }
}
