package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsEuhCode;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateGhsEuhCodeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsEuhCodeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateGhsEuhCodeRequest;

import java.util.List;

public final class GhsEuhCodeMapper {

    private GhsEuhCodeMapper() {
    }

    public static GhsEuhCode toEntity(CreateGhsEuhCodeRequest request) {
        return GhsEuhCode.builder().code(request.code()).legalText(request.legalText()).build();
    }

    public static GhsEuhCodeResponse toResponse(GhsEuhCode entity) {
        return new GhsEuhCodeResponse(entity.getId(), entity.getCode(), entity.getLegalText(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static List<GhsEuhCodeResponse> toResponseList(List<GhsEuhCode> entities) {
        return entities.stream().map(GhsEuhCodeMapper::toResponse).toList();
    }

    public static void updateEntity(GhsEuhCode entity, UpdateGhsEuhCodeRequest request) {
        request.code().ifPresent(entity::setCode);
        request.legalText().ifPresent(entity::setLegalText);
        request.active().ifPresent(entity::setActive);
    }
}
