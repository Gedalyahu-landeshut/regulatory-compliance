package com.genericsoftware.regplatform.core.dto.rawmaterial;

import com.genericsoftware.regplatform.core.dto.referencedata.shared.CountryResponse;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for RawMaterialSustainabilityComponent.
 *
 * @param id the unique identifier
 * @param rawMaterialId the raw material this component belongs to
 * @param component the plant species or natural origin
 * @param certification the sustainability certification
 * @param certificationNumber the official reference number of the certification
 * @param geographicOrigin the country information of the component's origin
 * @param displayOrder the display order
 * @param createdDate when the component was created
 * @param modifiedDate when the component was last modified
 * @param createdBy the user who created the component
 * @param modifiedBy the user who last modified the component
 * @since 4.1.1
 */
public record RawMaterialSustainabilityComponentResponse(UUID id, UUID rawMaterialId, String component,
        String certification, String certificationNumber, CountryResponse geographicOrigin, Integer displayOrder,
        ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
