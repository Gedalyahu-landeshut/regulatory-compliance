package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

public record GhsHCodeResponse(UUID id, String code, String hazardStatement, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
