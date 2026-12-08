package com.genericsoftware.regplatform.core.dto.referencedata.shared;

import java.util.Optional;

/**
 * Request DTO for updating an existing Country.
 *
 * <p>
 * Contains optional fields for partial updates. Code cannot be updated as it is the primary key.
 *
 * <p>
 * <strong>Note on Validation:</strong> Validation annotations inside {@code Optional<>} are not supported due to
 * limitations in the Bean Validation + Jackson ecosystem. Validation is performed in the service layer when Optional
 * values are unwrapped. This is the recommended pattern for partial update DTOs.
 *
 * @param name the full name of the country or area - optional, max 255 chars
 * @param region the geographic region (e.g., "Europe", "Asia-Pacific") - optional, max 255 chars
 * @param active whether this country record is active and available for selection
 * @since 1.0
 */
public record UpdateCountryRequest(Optional<String> name, Optional<String> region, Optional<Boolean> active) {
}
