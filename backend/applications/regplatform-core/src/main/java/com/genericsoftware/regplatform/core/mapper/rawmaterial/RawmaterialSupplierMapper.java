package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSupplier;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialSupplierRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSupplierResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialSupplierRequest;

import java.util.List;

/**
 * Static utility mapper for RawmaterialSupplier entity conversions.
 *
 * <p>
 * Provides methods to convert between RawmaterialSupplier entities and DTOs (Create/Update/Response).
 * </p>
 *
 * @since 3.1.1
 */
public final class RawmaterialSupplierMapper {

    private RawmaterialSupplierMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateRawmaterialSupplierRequest to a RawmaterialSupplier entity.
     *
     * @param request the create request DTO
     * @return a new RawmaterialSupplier entity
     */
    public static RawmaterialSupplier toEntity(CreateRawmaterialSupplierRequest request) {
        return RawmaterialSupplier.builder().rawmaterialId(request.rawmaterialId()).supplierId(request.supplierId())
                .build();
    }

    /**
     * Converts a RawmaterialSupplier entity to a RawmaterialSupplierResponse DTO.
     *
     * @param entity the raw material supplier entity
     * @return the response DTO
     */
    public static RawmaterialSupplierResponse toResponse(RawmaterialSupplier entity) {
        String supplierCode = entity.getSupplier() != null ? entity.getSupplier().getCode() : null;
        String supplierName = entity.getSupplier() != null ? entity.getSupplier().getName() : null;

        return new RawmaterialSupplierResponse(entity.getId(), entity.getRawmaterialId(), entity.getSupplierId(),
                supplierCode, supplierName, entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(),
                entity.getModifiedBy());
    }

    /**
     * Converts a list of RawmaterialSupplier entities to a list of RawmaterialSupplierResponse DTOs.
     *
     * @param entities the list of raw material supplier entities
     * @return a list of response DTOs
     */
    public static List<RawmaterialSupplierResponse> toResponseList(List<RawmaterialSupplier> entities) {
        return entities.stream().map(RawmaterialSupplierMapper::toResponse).toList();
    }

    /**
     * Updates a RawmaterialSupplier entity with values from an UpdateRawmaterialSupplierRequest.
     *
     * <p>
     * Only non-empty Optional fields are applied to the entity.
     * </p>
     *
     * @param request the update request DTO
     * @param entity the raw material supplier entity to update
     */
    public static void updateEntity(UpdateRawmaterialSupplierRequest request, RawmaterialSupplier entity) {
        request.supplierId().ifPresent(entity::setSupplierId);
    }
}
