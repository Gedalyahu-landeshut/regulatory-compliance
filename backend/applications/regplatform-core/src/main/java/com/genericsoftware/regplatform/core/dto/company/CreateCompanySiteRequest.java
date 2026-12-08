package com.genericsoftware.regplatform.core.dto.company;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for creating a Company Site.
 *
 * @param siteName the site name (optional)
 * @param countryCode the country code referencing the country table (required)
 * @param city the city (required)
 * @param address the address (optional)
 * @param zipCode the zip code (optional)
 * @param stateRegion the state or region (optional)
 * @param phoneNumber the phone number (optional)
 * @param email the email (optional)
 * @param chinaManufacturer the China manufacturer info (optional)
 * @since 1.0
 */
public record CreateCompanySiteRequest(String siteName,
        @NotBlank(message = "{validation.company.site.country.required}") String countryCode,
        @NotBlank(message = "{validation.company.site.city.required}") String city, String address, String zipCode,
        String stateRegion, String phoneNumber, String email, String chinaManufacturer) {
}
