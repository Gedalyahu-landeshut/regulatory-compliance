package com.genericsoftware.regplatform.core.mapper.referencedata.brand;

import com.genericsoftware.regplatform.core.domain.referencedata.brand.BrandStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.BrandStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.CreateBrandStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.UpdateBrandStatusRequest;

import java.util.List;

/**
 * Static utility mapper for BrandStatus entity.
 *
 * @since 1.0
 */
public final class BrandStatusMapper {

    private BrandStatusMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    public static BrandStatus toEntity(CreateBrandStatusRequest request) {
        return BrandStatus.builder().name(request.name()).build();
    }

    public static BrandStatusResponse toResponse(BrandStatus entity) {
        return new BrandStatusResponse(entity.getId(), entity.getName(), entity.getActive(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static List<BrandStatusResponse> toResponseList(List<BrandStatus> entities) {
        return entities.stream().map(BrandStatusMapper::toResponse).toList();
    }

    public static void updateEntity(UpdateBrandStatusRequest request, BrandStatus entity) {
        request.name().ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
    }
}
