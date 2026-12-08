package com.genericsoftware.regplatform.core.dto.company;

import java.util.Optional;

/**
 * Request DTO for updating a Company Site (partial update support).
 *
 * @param siteName the site name (optional)
 * @param countryCode the country code referencing the country table (optional)
 * @param city the city (optional)
 * @param address the address (optional)
 * @param zipCode the zip code (optional)
 * @param stateRegion the state or region (optional)
 * @param phoneNumber the phone number (optional)
 * @param email the email (optional)
 * @param chinaManufacturer the China manufacturer info (optional)
 * @since 1.0
 */
public record UpdateCompanySiteRequest(Optional<String> siteName, Optional<String> countryCode, Optional<String> city,
        Optional<String> address, Optional<String> zipCode, Optional<String> stateRegion, Optional<String> phoneNumber,
        Optional<String> email, Optional<String> chinaManufacturer) {
}
