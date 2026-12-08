package com.genericsoftware.regplatform.core.dto.company;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for Company Site.
 *
 * @param id the unique identifier
 * @param companyId the owning company ID
 * @param siteName the site name
 * @param countryCode the country code (FK to country table)
 * @param countryName the country name (denormalized from country table)
 * @param city the city
 * @param address the address
 * @param zipCode the zip code
 * @param stateRegion the state or region
 * @param phoneNumber the phone number
 * @param email the email
 * @param chinaManufacturer the China manufacturer info
 * @param createdDate when the site was created
 * @param modifiedDate when the site was last modified
 * @param createdBy the user who created the site
 * @param modifiedBy the user who last modified the site
 * @since 1.0
 */
public record CompanySiteResponse(UUID id, UUID companyId, String siteName, String countryCode, String countryName,
        String city, String address, String zipCode, String stateRegion, String phoneNumber, String email,
        String chinaManufacturer, ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy,
        String modifiedBy) {
}
