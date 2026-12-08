package com.genericsoftware.regplatform.core.mapper.referencedata.brand;

import com.genericsoftware.regplatform.core.domain.referencedata.brand.BrandType;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.BrandTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.CreateBrandTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.UpdateBrandTypeRequest;

import java.util.List;

/**
 * Static utility mapper for BrandType entity.
 *
 * @since 1.0
 */
public final class BrandTypeMapper {

    private BrandTypeMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    public static BrandType toEntity(CreateBrandTypeRequest request) {
        return BrandType.builder().name(request.name()).build();
    }

    public static BrandTypeResponse toResponse(BrandType entity) {
        return new BrandTypeResponse(entity.getId(), entity.getName(), entity.getActive(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static List<BrandTypeResponse> toResponseList(List<BrandType> entities) {
        return entities.stream().map(BrandTypeMapper::toResponse).toList();
    }

    public static void updateEntity(UpdateBrandTypeRequest request, BrandType entity) {
        request.name().ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
    }
}
