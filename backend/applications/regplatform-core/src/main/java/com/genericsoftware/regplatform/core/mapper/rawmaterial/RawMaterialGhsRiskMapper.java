package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialGhsRisk;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsClassification;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsEuhCode;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsPCode;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsRiskCode;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsSignalWord;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialGhsRiskResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialGhsRiskRequest;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.GhsClassificationMapper;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.GhsEuhCodeMapper;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.GhsPCodeMapper;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.GhsRiskCodeMapper;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.GhsSignalWordMapper;

import java.util.Set;

public final class RawMaterialGhsRiskMapper {

    private RawMaterialGhsRiskMapper() {
    }

    public static RawMaterialGhsRiskResponse toResponse(RawMaterialGhsRisk entity) {
        return new RawMaterialGhsRiskResponse(entity.getRawMaterialId(),
                entity.getSignalWord() != null ? GhsSignalWordMapper.toResponse(entity.getSignalWord()) : null,
                entity.getComment(),
                entity.getClassifications().stream().map(GhsClassificationMapper::toResponse).toList(),
                entity.getRiskCodes().stream().map(GhsRiskCodeMapper::toResponse).toList(),
                entity.getEuhCodes().stream().map(GhsEuhCodeMapper::toResponse).toList(),
                entity.getPCodes().stream().map(GhsPCodeMapper::toResponse).toList(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static void updateEntity(RawMaterialGhsRisk entity, UpdateRawMaterialGhsRiskRequest request,
            GhsSignalWord signalWord, Set<GhsClassification> classifications, Set<GhsRiskCode> riskCodes,
            Set<GhsEuhCode> euhCodes, Set<GhsPCode> pCodes) {
        request.signalWordId().ifPresent(id -> entity.setSignalWord(signalWord));
        request.comment().ifPresent(entity::setComment);
        request.classificationIds().ifPresent(ids -> entity.setClassifications(classifications));
        request.riskCodeIds().ifPresent(ids -> entity.setRiskCodes(riskCodes));
        request.euhCodeIds().ifPresent(ids -> entity.setEuhCodes(euhCodes));
        request.pCodeIds().ifPresent(ids -> entity.setPCodes(pCodes));
    }
}
