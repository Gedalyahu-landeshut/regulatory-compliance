package com.genericsoftware.regplatform.core.dto.inventory.substance.restriction;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceRestrictionType;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.CountryResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceApplicationAndUseResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for Regulatory Restriction entities.
 *
 * <p>
 * Contains complete regulatory restriction information including substance reference, country, restriction type,
 * limits, substanceApplicationsAndUses, and audit trail.
 *
 * @param id the unique identifier
 * @param substanceId the substance ID this restriction applies to
 * @param substanceName the substance name (for display)
 * @param country the country response data
 * @param substanceRestrictionType the type of restriction
 * @param maximumPercentage maximum allowed percentage
 * @param applications list of applicable uses/applications-and-uses
 * @param applicationAndUseNotes free-text notes about application and use
 * @param observations observations about this restriction
 * @param internalComment internal team comment
 * @param labelingRequirements specific labeling requirements
 * @param regulatoryReference reference to regulatory document
 * @param dateOfRevision date of revision
 * @param source source of regulatory information
 * @param regulatoryCategory category of regulation
 * @param safetyConcern safety consent information
 * @param initialListingDate initial listing date
 * @param allowedUntil date until which substance is allowed
 * @param createdDate the timestamp when the record was created
 * @param modifiedDate the timestamp of the last modification
 * @param createdBy the username who created the record
 * @param modifiedBy the username who last modified the record
 * @since 1.0
 */
public record SubstanceRestrictionResponse(UUID id, UUID substanceId, String substanceName, CountryResponse country,
        SubstanceRestrictionType substanceRestrictionType, BigDecimal maximumPercentage,
        List<SubstanceApplicationAndUseResponse> applications, String applicationAndUseNotes, String observations,
        String internalComment, String labelingRequirements, String regulatoryReference, LocalDate dateOfRevision,
        String source, String regulatoryCategory, String safetyConcern, LocalDate initialListingDate,
        LocalDate allowedUntil, ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy,
        String modifiedBy) {
}
