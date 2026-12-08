package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

public record GhsPpeResponse(UUID id, String description, String pictogramUrl, Boolean active,
        ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
