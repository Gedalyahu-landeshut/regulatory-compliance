package com.genericsoftware.regplatform.core.dto.inventory.substance.restriction;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceRestrictionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * DTO containing details of a duplicate restriction.
 *
 * <p>
 * Used to provide comprehensive information about existing restrictions that conflict with a new or updated
 * restriction. Includes all non-audit fields to help users identify the exact duplicate.
 *
 * <p>
 * Example:
 *
 * <pre>
 * DuplicateRestrictionDetail duplicate = new DuplicateRestrictionDetail(restrictionId, substanceId, "EU",
 *         SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"), List.of(appId1, appId2), "Test observation",
 *         "Internal note", null, "Ref-123", LocalDate.now(), "Source", "Category", "Safety note", LocalDate.now(),
 *         LocalDate.now().plusYears(1), ZonedDateTime.now(), "sysadmin");
 * </pre>
 *
 * @param id the restriction ID
 * @param substanceId the substance ID
 * @param countryCode the country code
 * @param substanceRestrictionType the restriction type
 * @param maximumPercentage the maximum percentage allowed (nullable)
 * @param applicationIds list of application/use IDs (many-to-many relationship)
 * @param observations observations text (nullable)
 * @param internalComment internal comment (nullable)
 * @param labelingRequirements labeling requirements (nullable)
 * @param regulatoryReference regulatory reference (nullable)
 * @param dateOfRevision date of revision (nullable)
 * @param source source information (nullable)
 * @param regulatoryCategory regulatory category (nullable)
 * @param safetyConcern safety consent information (nullable)
 * @param initialListingDate initial listing date (nullable)
 * @param allowedUntil allowed until date (nullable)
 * @param createdDate when the restriction was created
 * @param createdBy who created the restriction
 * @since 1.0
 */
public record DuplicateRestrictionDetail(UUID id, UUID substanceId, String countryCode,
        SubstanceRestrictionType substanceRestrictionType, BigDecimal maximumPercentage, List<UUID> applicationIds,
        String observations, String internalComment, String labelingRequirements, String regulatoryReference,
        LocalDate dateOfRevision, String source, String regulatoryCategory, String safetyConcern,
        LocalDate initialListingDate, LocalDate allowedUntil, ZonedDateTime createdDate, String createdBy) {
}
