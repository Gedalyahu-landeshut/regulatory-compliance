package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialGhsLabeling;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsHCode;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsPpe;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialGhsLabelingResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialGhsLabelingRequest;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.GhsHCodeMapper;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.GhsPpeMapper;

import java.util.Set;

public final class RawMaterialGhsLabelingMapper {

    private RawMaterialGhsLabelingMapper() {
    }

    public static RawMaterialGhsLabelingResponse toResponse(RawMaterialGhsLabeling entity) {
        return new RawMaterialGhsLabelingResponse(entity.getRawMaterialId(),
                entity.getHCodes().stream().map(GhsHCodeMapper::toResponse).toList(),
                entity.getPpe().stream().map(GhsPpeMapper::toResponse).toList(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static void updateEntity(RawMaterialGhsLabeling entity, UpdateRawMaterialGhsLabelingRequest request,
            Set<GhsHCode> hCodes, Set<GhsPpe> ppe) {
        request.hCodeIds().ifPresent(ids -> entity.setHCodes(hCodes));
        request.ppeIds().ifPresent(ids -> entity.setPpe(ppe));
    }
}
