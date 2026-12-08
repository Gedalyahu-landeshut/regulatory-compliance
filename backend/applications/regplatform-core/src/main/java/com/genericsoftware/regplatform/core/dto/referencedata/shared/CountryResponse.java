package com.genericsoftware.regplatform.core.dto.referencedata.shared;

import java.time.ZonedDateTime;

/**
 * Response DTO for Country reference data.
 *
 * <p>
 * Contains country or geographic area information used in regulatory restrictions.
 *
 * @param code the country or area code (e.g., "ASEAN", "EU", "USA")
 * @param name the full name of the country or area
 * @param region the geographic region (e.g., "Europe", "Asia-Pacific")
 * @param active whether this country record is active and available for selection
 * @param createdDate the timestamp when the record was created
 * @param modifiedDate the timestamp of the last modification
 * @param createdBy the username who created the record
 * @param modifiedBy the username who last modified the record
 * @since 1.0
 */
public record CountryResponse(String code, String name, String region, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
