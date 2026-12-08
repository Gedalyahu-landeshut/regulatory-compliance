package com.genericsoftware.regplatform.core.dto.brand;

import com.genericsoftware.regplatform.core.dto.referencedata.brand.BrandStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.BrandTypeResponse;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for Brand.
 *
 * @param id the unique identifier
 * @param name the brand name
 * @param brandCode the brand code
 * @param brandType the brand type
 * @param status the brand status
 * @param addressStreet the street address
 * @param addressCity the city
 * @param addressPostcode the postcode
 * @param addressCountry the country
 * @param comment the comment
 * @param logoUrl the URL to fetch the brand logo, or null when no logo is set
 * @param companies linked companies (many-to-many)
 * @param contacts brand contacts
 * @param createdDate when the brand was created
 * @param modifiedDate when the brand was last modified
 * @param createdBy the user who created the brand
 * @param modifiedBy the user who last modified the brand
 * @since 1.0
 */
public record BrandResponse(UUID id, String name, String brandCode, BrandTypeResponse brandType,
        BrandStatusResponse status, String addressStreet, String addressCity, String addressPostcode,
        String addressCountry, String comment, String logoUrl, List<BrandCompanyRef> companies,
        List<BrandContactResponse> contacts, ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy,
        String modifiedBy) {

    /**
     * Minimal company reference embedded in a brand response.
     *
     * @param id the company id
     * @param name the company name
     */
    public record BrandCompanyRef(UUID id, String name) {
    }
}
