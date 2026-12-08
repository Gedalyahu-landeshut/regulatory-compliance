package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ProductType;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateProductTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.ProductTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateProductTypeRequest;

import java.util.List;

/**
 * Mapper for ProductType entities and DTOs.
 *
 * <p>
 * Provides static utility methods to convert between ProductType domain entities and their corresponding DTOs (Create,
 * Update, Response).
 *
 * @since 1.0
 */
public final class ProductTypeMapper {

    private ProductTypeMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a CreateProductTypeRequest to a ProductType entity.
     *
     * @param request the creation request
     * @return the new ProductType entity (not persisted)
     */
    public static ProductType toEntity(CreateProductTypeRequest request) {
        return ProductType.builder().name(request.name()).build();
    }

    /**
     * Converts a ProductType entity to a ProductTypeResponse.
     *
     * @param entity the entity to convert
     * @return the response DTO
     */
    public static ProductTypeResponse toResponse(ProductType entity) {
        return new ProductTypeResponse(entity.getId(), entity.getName(), entity.getActive(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of ProductType entities to a list of ProductTypeResponse DTOs.
     *
     * @param entities the entities to convert
     * @return the response DTOs
     */
    public static List<ProductTypeResponse> toResponseList(List<ProductType> entities) {
        return entities.stream().map(ProductTypeMapper::toResponse).toList();
    }

    /**
     * Updates a ProductType entity with values from an UpdateProductTypeRequest.
     *
     * <p>
     * Only fields present in the request are updated.
     *
     * @param entity the entity to update
     * @param request the update request
     * @return the updated entity (still requires persistence)
     */
    public static ProductType updateEntity(ProductType entity, UpdateProductTypeRequest request) {
        request.name().ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
        return entity;
    }
}
