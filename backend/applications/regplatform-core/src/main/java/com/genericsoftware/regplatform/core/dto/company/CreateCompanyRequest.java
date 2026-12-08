package com.genericsoftware.regplatform.core.dto.company;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;
import java.util.UUID;

/**
 * Request DTO for creating a Company.
 *
 * @param name the company name (required, max 255 characters)
 * @param web the company website URL (optional)
 * @param totalRevenue the total revenue (optional)
 * @param worldwideWorkforce the worldwide workforce (optional)
 * @param companyCode the company code (optional, unique)
 * @param isSubsidiary whether the company is a subsidiary
 * @param subsidiaryOfId the parent company ID (optional)
 * @param companyTypeIds the set of company type IDs (required, at least 1)
 * @param comment the comment (optional)
 * @since 1.0
 */
public record CreateCompanyRequest(
        @NotBlank(message = "{validation.company.name.required}") @Size(max = 255,
                message = "{validation.company.name.size}") String name,
        String web, String totalRevenue, String worldwideWorkforce, String companyCode, boolean isSubsidiary,
        UUID subsidiaryOfId, @NotNull(message = "{validation.company.types.required}") @Size(min = 1,
                message = "{validation.company.types.min}") Set<UUID> companyTypeIds,
        String comment) {
}
