package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSite;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialSiteRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSiteResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialSiteRequest;
import java.util.List;
import java.util.UUID;

/**
 * Static utility mapper for RawmaterialSite entity.
 *
 * <p>
 * Converts between RawmaterialSite entities and DTOs using static methods.
 *
 * @since 1.0
 */
public final class RawmaterialSiteMapper {

    private RawmaterialSiteMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateRawmaterialSiteRequest to a RawmaterialSite entity.
     *
     * @param request the create request
     * @return a new RawmaterialSite entity
     */
    public static RawmaterialSite toEntity(CreateRawmaterialSiteRequest request, UUID rawmaterialId) {
        return RawmaterialSite.builder().rawmaterialId(rawmaterialId).siteId(request.siteId())
                .rawmaterialCode(request.rawmaterialCode()).pricePerUnit(request.pricePerUnit())
                .unitId(request.unitId()).supplierCompanyId(request.supplierCompanyId())
                .currencyCode(request.currencyCode()).build();
    }

    /**
     * Converts a RawmaterialSite entity to a RawmaterialSiteResponse.
     *
     * <p>
     * Each resolved display value is read from its {@code @ManyToOne} mirror, which is {@code null} whenever the
     * corresponding id column is. After an update the service re-points those mirrors at the rows it loaded while
     * validating, so the names here belong to the ids being returned rather than to the previous ones.
     *
     * @param entity the entity
     * @return the response DTO
     */
    public static RawmaterialSiteResponse toResponse(RawmaterialSite entity) {
        String siteCode = entity.getSite() != null ? entity.getSite().getCode() : null;
        String siteName = entity.getSite() != null ? entity.getSite().getName() : null;
        String unitCode = entity.getUnit() != null ? entity.getUnit().getCode() : null;
        String unitName = entity.getUnit() != null ? entity.getUnit().getName() : null;
        String supplierCompanyName = entity.getSupplierCompany() != null ? entity.getSupplierCompany().getName() : null;
        String currencyName = entity.getCurrency() != null ? entity.getCurrency().getName() : null;

        return new RawmaterialSiteResponse(entity.getId(), entity.getRawmaterialId(), entity.getSiteId(),
                entity.getRawmaterialCode(), siteCode, siteName, entity.getPricePerUnit(), entity.getUnitId(), unitCode,
                unitName, entity.getSupplierCompanyId(), supplierCompanyName, entity.getCurrencyCode(), currencyName,
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of RawmaterialSite entities to a list of responses.
     *
     * @param entities the entities
     * @return list of response DTOs
     */
    public static List<RawmaterialSiteResponse> toResponseList(List<RawmaterialSite> entities) {
        return entities.stream().map(RawmaterialSiteMapper::toResponse).toList();
    }

    /**
     * Updates a RawmaterialSite entity with values from an UpdateRawmaterialSiteRequest.
     *
     * <p>
     * Two contracts apply, matching the shape of {@link UpdateRawmaterialSiteRequest}. Every {@code Optional} component
     * — {@code siteId}, {@code rawmaterialCode}, {@code unitId}, {@code supplierCompanyId} and {@code currencyCode} —
     * is a partial update: an absent value, whether the key was omitted or sent as JSON {@code null}, leaves the column
     * untouched. {@code pricePerUnit} is the single exception: it is a replacement, so the request value is written
     * verbatim and a null CLEARS the column. That is the only way a row carrying a price without a currency or a unit
     * can be repaired under MP-656 — see {@link UpdateRawmaterialSiteRequest} for the full contract and the reasoning.
     *
     * @param request the update request
     * @param entity the entity to update
     */
    public static void updateEntity(UpdateRawmaterialSiteRequest request, RawmaterialSite entity) {
        request.siteId().ifPresent(entity::setSiteId);
        request.rawmaterialCode().ifPresent(entity::setRawmaterialCode);
        request.unitId().ifPresent(entity::setUnitId);
        request.supplierCompanyId().ifPresent(entity::setSupplierCompanyId);
        request.currencyCode().ifPresent(entity::setCurrencyCode);

        // Replacement, not partial update: a null price clears the column on purpose. This one
        // field is the MP-656 carve-out; the unit and the currency above stay partial updates.
        entity.setPricePerUnit(request.pricePerUnit());
    }
}
