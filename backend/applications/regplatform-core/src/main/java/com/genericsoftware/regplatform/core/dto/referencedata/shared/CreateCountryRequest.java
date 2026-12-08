package com.genericsoftware.regplatform.core.dto.referencedata.shared;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new Country.
 *
 * <p>
 * Contains country or geographic area information used in regulatory restrictions.
 *
 * @param code the country or area code (e.g., "ASEAN", "EU", "USA") - required, max 100 chars
 * @param name the full name of the country or area - required, max 255 chars
 * @param region the geographic region (e.g., "Europe", "Asia-Pacific") - optional, max 255 chars
 * @since 1.0
 */
public record CreateCountryRequest(
        @NotBlank(message = "{validation.country.code.required}") @Size(max = 100,
                message = "{validation.country.code.size}") String code,

        @NotBlank(message = "{validation.country.name.required}") @Size(max = 255,
                message = "{validation.country.name.size}") String name,

        @Size(max = 255, message = "{validation.country.region.size}") String region) {
}
