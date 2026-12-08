package com.genericsoftware.regplatform.core.dto.rawmaterial;

import com.genericsoftware.regplatform.core.dto.referencedata.shared.CountryResponse;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for RawMaterialCountryOrigin.
 *
 * @param id the unique identifier
 * @param rawMaterialId the raw material this country origin belongs to
 * @param country the country information
 * @param percentage the percentage contribution
 * @param displayOrder the display order
 * @param createdDate when the country origin was created
 * @param modifiedDate when the country origin was last modified
 * @param createdBy the user who created the country origin
 * @param modifiedBy the user who last modified the country origin
 * @since 4.1.1
 */
public record RawMaterialCountryOriginResponse(UUID id, UUID rawMaterialId, CountryResponse country,
        BigDecimal percentage, Integer displayOrder, ZonedDateTime createdDate, ZonedDateTime modifiedDate,
        String createdBy, String modifiedBy) {
}
