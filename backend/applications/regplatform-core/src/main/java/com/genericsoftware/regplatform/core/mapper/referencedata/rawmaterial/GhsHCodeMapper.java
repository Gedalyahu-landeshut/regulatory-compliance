package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsHCode;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateGhsHCodeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsHCodeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateGhsHCodeRequest;

import java.util.List;

public final class GhsHCodeMapper {

    private GhsHCodeMapper() {
    }

    public static GhsHCode toEntity(CreateGhsHCodeRequest request) {
        return GhsHCode.builder().code(request.code()).hazardStatement(request.hazardStatement()).build();
    }

    public static GhsHCodeResponse toResponse(GhsHCode entity) {
        return new GhsHCodeResponse(entity.getId(), entity.getCode(), entity.getHazardStatement(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static List<GhsHCodeResponse> toResponseList(List<GhsHCode> entities) {
        return entities.stream().map(GhsHCodeMapper::toResponse).toList();
    }

    public static void updateEntity(GhsHCode entity, UpdateGhsHCodeRequest request) {
        request.code().ifPresent(entity::setCode);
        request.hazardStatement().ifPresent(entity::setHazardStatement);
        request.active().ifPresent(entity::setActive);
    }
}
