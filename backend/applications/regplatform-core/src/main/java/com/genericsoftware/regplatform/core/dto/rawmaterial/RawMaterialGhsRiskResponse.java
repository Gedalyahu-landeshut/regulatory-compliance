package com.genericsoftware.regplatform.core.dto.rawmaterial;

import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsClassificationResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsEuhCodeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsPCodeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsRiskCodeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsSignalWordResponse;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

public record RawMaterialGhsRiskResponse(UUID rawMaterialId, GhsSignalWordResponse signalWord, String comment,
        List<GhsClassificationResponse> classifications, List<GhsRiskCodeResponse> riskCodes,
        List<GhsEuhCodeResponse> euhCodes, List<GhsPCodeResponse> pCodes, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
