package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsPCode;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateGhsPCodeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsPCodeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateGhsPCodeRequest;

import java.util.List;

public final class GhsPCodeMapper {

    private GhsPCodeMapper() {
    }

    public static GhsPCode toEntity(CreateGhsPCodeRequest request) {
        return GhsPCode.builder().code(request.code()).safetyPhrase(request.safetyPhrase()).build();
    }

    public static GhsPCodeResponse toResponse(GhsPCode entity) {
        return new GhsPCodeResponse(entity.getId(), entity.getCode(), entity.getSafetyPhrase(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static List<GhsPCodeResponse> toResponseList(List<GhsPCode> entities) {
        return entities.stream().map(GhsPCodeMapper::toResponse).toList();
    }

    public static void updateEntity(GhsPCode entity, UpdateGhsPCodeRequest request) {
        request.code().ifPresent(entity::setCode);
        request.safetyPhrase().ifPresent(entity::setSafetyPhrase);
        request.active().ifPresent(entity::setActive);
    }
}
