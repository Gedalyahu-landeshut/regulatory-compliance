package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.AlternativeSupplier;
import com.genericsoftware.regplatform.core.dto.rawmaterial.AlternativeSupplierResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateAlternativeSupplierRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateAlternativeSupplierRequest;

import java.util.List;
import java.util.UUID;

/**
 * Static utility mapper for AlternativeSupplier entities and DTOs.
 *
 * <p>
 * Provides conversion methods between entity and DTO representations:
 * <ul>
 * <li>{@code toEntity()} - converts create requests to entities</li>
 * <li>{@code toResponse()} - converts entities to response DTOs</li>
 * <li>{@code toResponseList()} - converts entity lists to response DTOs</li>
 * <li>{@code updateEntity()} - applies partial updates from update requests</li>
 * </ul>
 * </p>
 *
 * @since 5.1
 */
public final class AlternativeSupplierMapper {

    private AlternativeSupplierMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a create request to an AlternativeSupplier entity.
     *
     * @param rawMaterialId the raw material ID
     * @param request the create request
     * @return the constructed entity
     */
    public static AlternativeSupplier toEntity(UUID rawMaterialId, CreateAlternativeSupplierRequest request) {
        return AlternativeSupplier.builder().rawMaterialId(rawMaterialId).siteId(request.siteId())
                .supplierId(request.supplierId()).manufacturerId(request.manufacturerId())
                .distributorId(request.distributorId()).tradeName(request.tradeName())
                .supplierCode(request.supplierCode()).reachStatusId(request.reachStatusId())
                .packSize(request.packSize()).moq(request.moq()).unitId(request.unitId())
                .averagePrice(request.averagePrice()).priceUpdateDate(request.priceUpdateDate())
                .dossierUpdated(request.dossierUpdated()).leadTimeDays(request.leadTimeDays())
                .status(request.status() != null ? request.status()
                        : com.genericsoftware.regplatform.core.domain.rawmaterial.AlternativeSupplierStatus.ACTIVE)
                .csarCode(request.csarCode()).chinaManufacturer(request.chinaManufacturer())
                .chinaRmName(request.chinaRmName()).build();
    }

    /**
     * Converts an AlternativeSupplier entity to a response DTO.
     *
     * <p>
     * Denormalizes relationships by including resolved names alongside IDs. Null relationships are handled gracefully.
     * </p>
     *
     * @param entity the entity to convert
     * @return the response DTO
     */
    public static AlternativeSupplierResponse toResponse(AlternativeSupplier entity) {
        return new AlternativeSupplierResponse(entity.getId(), entity.getRawMaterialId(), entity.getSiteId(),
                entity.getSite() != null ? entity.getSite().getName() : null, entity.getSupplierId(),
                entity.getSupplier() != null ? entity.getSupplier().getName() : null, entity.getManufacturerId(),
                entity.getManufacturer() != null ? entity.getManufacturer().getName() : null, entity.getDistributorId(),
                entity.getDistributor() != null ? entity.getDistributor().getName() : null, entity.getTradeName(),
                entity.getSupplierCode(), entity.getReachStatusId(),
                entity.getReachStatus() != null ? entity.getReachStatus().getCode() : null, entity.getPackSize(),
                entity.getMoq(), entity.getUnitId(), entity.getUnit() != null ? entity.getUnit().getCode() : null,
                entity.getAveragePrice(), entity.getPriceUpdateDate(), entity.getDossierUpdated(),
                entity.getLeadTimeDays(), entity.getStatus(), entity.getCsarCode(), entity.getChinaManufacturer(),
                entity.getChinaRmName(), entity.getCreatedDate(), entity.getCreatedBy(), entity.getModifiedDate(),
                entity.getModifiedBy());
    }

    /**
     * Converts a list of AlternativeSupplier entities to response DTOs.
     *
     * @param entities the entities to convert
     * @return a list of response DTOs
     */
    public static List<AlternativeSupplierResponse> toResponseList(List<AlternativeSupplier> entities) {
        return entities.stream().map(AlternativeSupplierMapper::toResponse).toList();
    }

    /**
     * Applies updates from an update request to an entity.
     *
     * <p>
     * All provided fields will be applied. The rawMaterialId and siteId cannot be updated.
     * </p>
     *
     * @param entity the entity to update
     * @param request the update request
     * @return the updated entity
     */
    public static AlternativeSupplier updateEntity(AlternativeSupplier entity,
            UpdateAlternativeSupplierRequest request) {
        entity.setSupplierId(request.supplierId());
        entity.setManufacturerId(request.manufacturerId());
        entity.setDistributorId(request.distributorId());
        entity.setTradeName(request.tradeName());
        entity.setSupplierCode(request.supplierCode());
        entity.setReachStatusId(request.reachStatusId());
        entity.setPackSize(request.packSize());
        entity.setMoq(request.moq());
        entity.setUnitId(request.unitId());
        entity.setAveragePrice(request.averagePrice());
        entity.setPriceUpdateDate(request.priceUpdateDate());
        entity.setDossierUpdated(request.dossierUpdated());
        entity.setLeadTimeDays(request.leadTimeDays());
        entity.setStatus(request.status());
        entity.setCsarCode(request.csarCode());
        entity.setChinaManufacturer(request.chinaManufacturer());
        entity.setChinaRmName(request.chinaRmName());
        return entity;
    }
}
