package com.genericsoftware.regplatform.core.dto.referencedata.shared;

/**
 * Response DTO for substance identifier validation (CAS or EINECS numbers).
 *
 * <p>
 * Contains validation results used by validation endpoints to provide feedback about whether a substance identifier
 * (CAS or EINECS number) is valid for use in the system.
 * </p>
 *
 * <p>
 * Validation logic: checks format first (regex), then checks database existence for invalid formats to support legacy
 * data. If format is valid OR exists in database, the identifier is considered valid.
 * </p>
 *
 * @param value the substance identifier value that was validated (trimmed)
 * @param valid overall validation result (true if acceptable, false if rejected)
 * @param message localized message describing the validation result
 * @since 1.0
 */
public record SubstanceIdentifierValidationResponse(String value, boolean valid, String message) {
}
