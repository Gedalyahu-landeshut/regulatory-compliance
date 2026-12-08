package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsRiskCode;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateGhsRiskCodeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsRiskCodeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateGhsRiskCodeRequest;

import java.util.List;
import java.util.UUID;

public final class GhsRiskCodeMapper {

    private GhsRiskCodeMapper() {
    }

    public static GhsRiskCode toEntity(CreateGhsRiskCodeRequest request) {
        return GhsRiskCode.builder().code(request.code()).name(request.name()).build();
    }

    public static GhsRiskCodeResponse toResponse(GhsRiskCode entity) {
        return new GhsRiskCodeResponse(entity.getId(), entity.getCode(), entity.getName(), buildPictogramUrl(entity),
                entity.getActive(), entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(),
                entity.getModifiedBy());
    }

    public static List<GhsRiskCodeResponse> toResponseList(List<GhsRiskCode> entities) {
        return entities.stream().map(GhsRiskCodeMapper::toResponse).toList();
    }

    public static void updateEntity(GhsRiskCode entity, UpdateGhsRiskCodeRequest request) {
        request.code().ifPresent(entity::setCode);
        request.name().ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
    }

    private static String buildPictogramUrl(GhsRiskCode entity) {
        UUID docId = entity.getPictogramDocumentId();
        return docId == null ? null
                : "/api/v1/reference-data/raw-materials/ghs-risk-codes/" + entity.getId() + "/pictogram";
    }
}
