package com.genericsoftware.regplatform.core.dto.company;

import com.genericsoftware.regplatform.core.dto.referencedata.company.CompanyTypeResponse;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for Company.
 *
 * @param id the unique identifier
 * @param name the company name
 * @param web the company website URL
 * @param totalRevenue the total revenue
 * @param worldwideWorkforce the worldwide workforce
 * @param companyCode the company code
 * @param isSubsidiary whether the company is a subsidiary
 * @param subsidiaryOfId the parent company ID
 * @param subsidiaryOfName the parent company name (denormalized)
 * @param companyTypes the list of company type responses
 * @param comment the comment
 * @param active whether the company is active
 * @param createdDate when the company was created
 * @param modifiedDate when the company was last modified
 * @param createdBy the user who created the company
 * @param modifiedBy the user who last modified the company
 * @since 1.0
 */
public record CompanyResponse(UUID id, String name, String web, String totalRevenue, String worldwideWorkforce,
        String companyCode, boolean isSubsidiary, UUID subsidiaryOfId, String subsidiaryOfName,
        List<CompanyTypeResponse> companyTypes, String comment, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
