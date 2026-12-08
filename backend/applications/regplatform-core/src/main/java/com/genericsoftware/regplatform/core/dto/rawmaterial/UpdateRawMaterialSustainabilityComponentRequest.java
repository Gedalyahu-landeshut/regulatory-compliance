package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.util.Optional;

/**
 * Request DTO for updating an existing RawMaterialSustainabilityComponent.
 *
 * <p>
 * All fields are optional to support partial updates. Validation of field content (when present) is performed in the
 * service layer to avoid conflicts with Optional type constraints.
 *
 * @param component the plant species or natural origin (optional, max 500 chars when provided)
 * @param certification sustainability certification (optional, max 500 chars when provided)
 * @param certificationNumber the official reference number (optional, max 200 chars when provided)
 * @param geographicOriginCode the country code (optional)
 * @param displayOrder the display order (optional)
 * @since 4.1.1
 */
public record UpdateRawMaterialSustainabilityComponentRequest(Optional<String> component,
        Optional<String> certification, Optional<String> certificationNumber, Optional<String> geographicOriginCode,
        Optional<Integer> displayOrder) {
}
