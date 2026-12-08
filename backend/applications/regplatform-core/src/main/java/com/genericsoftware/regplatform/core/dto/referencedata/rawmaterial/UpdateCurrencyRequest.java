package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.Optional;

/**
 * Request DTO for updating a Currency reference data entry (partial update support).
 *
 * @param name the currency display name (optional)
 * @param active whether the currency is active (optional)
 * @since 1.0
 */
public record UpdateCurrencyRequest(Optional<String> name, Optional<Boolean> active) {
}
