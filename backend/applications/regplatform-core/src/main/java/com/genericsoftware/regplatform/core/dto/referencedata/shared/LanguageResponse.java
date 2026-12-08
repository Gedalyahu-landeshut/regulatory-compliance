package com.genericsoftware.regplatform.core.dto.referencedata.shared;

import java.time.ZonedDateTime;

/**
 * Response DTO for language.
 *
 * @param code the language code (ISO 639-1)
 * @param name the name of the language in English
 * @param nativeName the name of the language in its native script
 * @param createdDate the timestamp when the record was created
 * @param modifiedDate the timestamp of the last modification
 * @param createdBy the username who created the record
 * @param modifiedBy the username who last modified the record
 * @since 1.0
 */
public record LanguageResponse(String code, String name, String nativeName, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
