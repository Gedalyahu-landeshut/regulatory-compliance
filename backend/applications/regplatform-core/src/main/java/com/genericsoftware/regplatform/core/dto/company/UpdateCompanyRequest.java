package com.genericsoftware.regplatform.core.dto.company;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Request DTO for updating a Company (partial update support).
 *
 * @param name the company name (optional)
 * @param web the company website URL (optional)
 * @param totalRevenue the total revenue (optional)
 * @param worldwideWorkforce the worldwide workforce (optional)
 * @param companyCode the company code (optional)
 * @param isSubsidiary whether the company is a subsidiary (optional)
 * @param subsidiaryOfId the parent company ID (optional)
 * @param companyTypeIds the set of company type IDs (optional)
 * @param comment the comment (optional)
 * @param active whether the company is active (optional)
 * @since 1.0
 */
public record UpdateCompanyRequest(Optional<String> name, Optional<String> web, Optional<String> totalRevenue,
        Optional<String> worldwideWorkforce, Optional<String> companyCode, Optional<Boolean> isSubsidiary,
        Optional<UUID> subsidiaryOfId, Optional<Set<UUID>> companyTypeIds, Optional<String> comment,
        Optional<Boolean> active) {
}
