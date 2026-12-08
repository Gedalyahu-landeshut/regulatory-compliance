package com.genericsoftware.regplatform.core.dto.referencedata.company;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a CompanyType.
 *
 * @param name the company type name (required, max 100 characters)
 * @since 1.0
 */
public record CreateCompanyTypeRequest(@NotBlank(message = "{validation.company.type.name.required}") @Size(max = 100,
        message = "{validation.company.type.name.size}") String name) {
}
