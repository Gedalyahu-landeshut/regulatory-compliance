package com.genericsoftware.regplatform.core.dto.rawmaterial;

import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsHCodeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsPpeResponse;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

public record RawMaterialGhsLabelingResponse(UUID rawMaterialId, List<GhsHCodeResponse> hCodes,
        List<GhsPpeResponse> ppe, ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy,
        String modifiedBy) {
}
