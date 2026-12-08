package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsClassification;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateGhsClassificationRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsClassificationResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateGhsClassificationRequest;

import java.util.List;

public final class GhsClassificationMapper {

    private GhsClassificationMapper() {
    }

    public static GhsClassification toEntity(CreateGhsClassificationRequest request) {
        return GhsClassification.builder().name(request.name()).build();
    }

    public static GhsClassificationResponse toResponse(GhsClassification entity) {
        return new GhsClassificationResponse(entity.getId(), entity.getName(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static List<GhsClassificationResponse> toResponseList(List<GhsClassification> entities) {
        return entities.stream().map(GhsClassificationMapper::toResponse).toList();
    }

    public static void updateEntity(GhsClassification entity, UpdateGhsClassificationRequest request) {
        request.name().ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
    }
}
