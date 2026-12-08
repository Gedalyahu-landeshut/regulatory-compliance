package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for raw material descriptions.
 *
 * @since 1.0
 */
public record RawMaterialDescriptionResponse(UUID rawMaterialId, String description, UUID productTypeId,
        String productTypeName, LocalDate launchDate, ZonedDateTime createdDate, ZonedDateTime modifiedDate,
        String createdBy, String modifiedBy) {
}
