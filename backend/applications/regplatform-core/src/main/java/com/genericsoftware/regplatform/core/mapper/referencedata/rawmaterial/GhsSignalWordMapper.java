package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsSignalWord;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateGhsSignalWordRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsSignalWordResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateGhsSignalWordRequest;

import java.util.List;

public final class GhsSignalWordMapper {

    private GhsSignalWordMapper() {
    }

    public static GhsSignalWord toEntity(CreateGhsSignalWordRequest request) {
        return GhsSignalWord.builder().name(request.name()).build();
    }

    public static GhsSignalWordResponse toResponse(GhsSignalWord entity) {
        return new GhsSignalWordResponse(entity.getId(), entity.getName(), entity.getActive(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static List<GhsSignalWordResponse> toResponseList(List<GhsSignalWord> entities) {
        return entities.stream().map(GhsSignalWordMapper::toResponse).toList();
    }

    public static void updateEntity(GhsSignalWord entity, UpdateGhsSignalWordRequest request) {
        request.name().ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
    }
}
