package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Supplier;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateSupplierRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.SupplierResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateSupplierRequest;

import java.util.List;

/**
 * Static utility mapper for Supplier entity conversions.
 *
 * <p>
 * Provides methods to convert between Supplier entities and DTOs (Create/Update/Response).
 * </p>
 *
 * @since 3.1.1
 */
public final class SupplierMapper {

    private SupplierMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateSupplierRequest to a Supplier entity.
     *
     * @param request the create request DTO
     * @return a new Supplier entity
     */
    public static Supplier toEntity(CreateSupplierRequest request) {
        return Supplier.builder().code(request.code()).name(request.name()).build();
    }

    /**
     * Converts a Supplier entity to a SupplierResponse DTO.
     *
     * @param entity the supplier entity
     * @return the response DTO
     */
    public static SupplierResponse toResponse(Supplier entity) {
        return new SupplierResponse(entity.getId(), entity.getCode(), entity.getName(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of Supplier entities to a list of SupplierResponse DTOs.
     *
     * @param entities the list of supplier entities
     * @return a list of response DTOs
     */
    public static List<SupplierResponse> toResponseList(List<Supplier> entities) {
        return entities.stream().map(SupplierMapper::toResponse).toList();
    }

    /**
     * Updates a Supplier entity with values from an UpdateSupplierRequest.
     *
     * <p>
     * Only non-empty Optional fields are applied to the entity.
     * </p>
     *
     * @param request the update request DTO
     * @param entity the supplier entity to update
     */
    public static void updateEntity(UpdateSupplierRequest request, Supplier entity) {
        request.code().ifPresent(entity::setCode);
        request.name().ifPresent(entity::setName);
    }
}
