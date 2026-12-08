package com.genericsoftware.regplatform.core.dto.referencedata.company;

import java.util.Optional;

/**
 * Request DTO for updating a CompanyType (partial update support).
 *
 * @param name the company type name (optional)
 * @param active whether the company type is active (optional)
 * @since 1.0
 */
public record UpdateCompanyTypeRequest(Optional<String> name, Optional<Boolean> active) {
}
