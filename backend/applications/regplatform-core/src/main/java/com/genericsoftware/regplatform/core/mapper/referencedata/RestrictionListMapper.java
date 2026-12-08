package com.genericsoftware.regplatform.core.mapper.referencedata;

import com.genericsoftware.regplatform.core.domain.referencedata.impurity.RestrictionList;
import com.genericsoftware.regplatform.core.dto.referencedata.impurity.CreateRestrictionListRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.impurity.RestrictionListResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.impurity.UpdateRestrictionListRequest;

/**
 * Static utility mapper for RestrictionList entity.
 *
 * @since 1.0
 */
public final class RestrictionListMapper {

    private RestrictionListMapper() {
        // Prevent instantiation
    }

    public static RestrictionList toEntity(CreateRestrictionListRequest request) {
        return RestrictionList.builder().name(request.name()).description(request.description()).build();
    }

    public static RestrictionListResponse toResponse(RestrictionList entity) {
        return new RestrictionListResponse(entity.getId(), entity.getName(), entity.getDescription(),
                entity.getActive(), entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(),
                entity.getModifiedBy());
    }

    public static void updateEntity(RestrictionList entity, UpdateRestrictionListRequest request) {
        request.name().ifPresent(entity::setName);
        request.description().ifPresent(entity::setDescription);
        request.active().ifPresent(entity::setActive);
    }
}
