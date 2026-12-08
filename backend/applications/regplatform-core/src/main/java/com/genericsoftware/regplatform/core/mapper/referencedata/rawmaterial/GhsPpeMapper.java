package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsPpe;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateGhsPpeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsPpeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateGhsPpeRequest;

import java.util.List;
import java.util.UUID;

public final class GhsPpeMapper {

    private GhsPpeMapper() {
    }

    public static GhsPpe toEntity(CreateGhsPpeRequest request) {
        return GhsPpe.builder().description(request.description()).build();
    }

    public static GhsPpeResponse toResponse(GhsPpe entity) {
        return new GhsPpeResponse(entity.getId(), entity.getDescription(), buildPictogramUrl(entity),
                entity.getActive(), entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(),
                entity.getModifiedBy());
    }

    public static List<GhsPpeResponse> toResponseList(List<GhsPpe> entities) {
        return entities.stream().map(GhsPpeMapper::toResponse).toList();
    }

    public static void updateEntity(GhsPpe entity, UpdateGhsPpeRequest request) {
        request.description().ifPresent(entity::setDescription);
        request.active().ifPresent(entity::setActive);
    }

    private static String buildPictogramUrl(GhsPpe entity) {
        UUID docId = entity.getPictogramDocumentId();
        return docId == null ? null : "/api/v1/reference-data/raw-materials/ghs-ppe/" + entity.getId() + "/pictogram";
    }
}
