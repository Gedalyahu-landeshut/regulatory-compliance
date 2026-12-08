package com.genericsoftware.regplatform.core.dto.rawmaterial;

import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.OriginTypeResponse;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for RawMaterialOriginType.
 *
 * @param id the unique identifier
 * @param rawMaterialId the raw material this origin type belongs to
 * @param originType the origin type information
 * @param percentage the percentage contribution
 * @param displayOrder the display order
 * @param createdDate when the origin type was created
 * @param modifiedDate when the origin type was last modified
 * @param createdBy the user who created the origin type
 * @param modifiedBy the user who last modified the origin type
 * @since 4.2.0
 */
public record RawMaterialOriginTypeResponse(UUID id, UUID rawMaterialId, OriginTypeResponse originType,
        BigDecimal percentage, Integer displayOrder, ZonedDateTime createdDate, ZonedDateTime modifiedDate,
        String createdBy, String modifiedBy) {
}
