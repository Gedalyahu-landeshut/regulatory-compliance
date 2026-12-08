package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

public record GhsRiskCodeResponse(UUID id, String code, String name, String pictogramUrl, Boolean active,
        ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
