package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.time.ZonedDateTime;

/**
 * Response DTO for Currency reference data.
 *
 * @param code the ISO 4217 currency code (primary key, e.g. "EUR")
 * @param name the currency display name (e.g. "Euro")
 * @param active whether the currency is active
 * @param createdDate the creation timestamp
 * @param modifiedDate the last modification timestamp
 * @param createdBy the user who created the entry
 * @param modifiedBy the user who last modified the entry
 * @since 1.0
 */
public record CurrencyResponse(String code, String name, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
