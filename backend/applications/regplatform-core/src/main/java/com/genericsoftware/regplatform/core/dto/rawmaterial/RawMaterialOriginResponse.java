package com.genericsoftware.regplatform.core.dto.rawmaterial;

import com.genericsoftware.regplatform.core.dto.referencedata.shared.MainOriginResponse;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for RawMaterialOrigin.
 *
 * @param id the unique identifier
 * @param rawMaterialId the raw material this origin belongs to
 * @param mainOrigin the main origin information
 * @param percentage the percentage contribution
 * @param displayOrder the display order
 * @param createdDate when the origin was created
 * @param modifiedDate when the origin was last modified
 * @param createdBy the user who created the origin
 * @param modifiedBy the user who last modified the origin
 * @since 4.1.1
 */
public record RawMaterialOriginResponse(UUID id, UUID rawMaterialId, MainOriginResponse mainOrigin,
        BigDecimal percentage, Integer displayOrder, ZonedDateTime createdDate, ZonedDateTime modifiedDate,
        String createdBy, String modifiedBy) {
}
