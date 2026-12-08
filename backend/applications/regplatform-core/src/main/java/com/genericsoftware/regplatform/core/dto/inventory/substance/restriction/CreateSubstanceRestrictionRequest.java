package com.genericsoftware.regplatform.core.dto.inventory.substance.restriction;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceRestrictionType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Request DTO for creating a new regulatory restriction.
 *
 * <p>
 * Contains all required and optional fields for creating a restriction. Country code and restriction type are mandatory
 * fields.
 *
 * @param countryCode the country or geographic area code (required)
 * @param substanceRestrictionType the type of restriction (required)
 * @param maximumPercentage maximum allowed percentage (0-100 with 6 decimals)
 * @param applicationIds list of application IDs to associate with this restriction
 * @param applicationAndUseNotes free-text notes about application and use
 * @param observations observations about the restriction
 * @param internalComment internal team comment
 * @param labelingRequirements specific labeling requirements
 * @param regulatoryReference reference to regulatory document
 * @param dateOfRevision date of revision
 * @param source source of regulatory information
 * @param regulatoryCategory category of regulation
 * @param safetyConcern safety consent information
 * @param initialListingDate initial listing date
 * @param allowedUntil date until which substance is allowed
 * @since 1.0
 */
public record CreateSubstanceRestrictionRequest(
        @NotBlank(message = "{validation.country.code.required}") @Size(max = 100,
                message = "Country code must not exceed 100 characters") String countryCode,

        @NotNull(message = "{validation.restriction.type.required}") SubstanceRestrictionType substanceRestrictionType,

        @DecimalMin(value = "0.0", message = "Maximum percentage must be at least 0") @DecimalMax(value = "100.0",
                message = "Maximum percentage must not exceed 100") BigDecimal maximumPercentage,

        List<UUID> applicationIds,

        String applicationAndUseNotes,

        @Size(max = 5000, message = "{validation.observations.max.size}") String observations,

        @Size(max = 5000, message = "{validation.internal.comment.max.size}") String internalComment,

        @Size(max = 5000, message = "{validation.labeling.requirements.max.size}") String labelingRequirements,

        @Size(max = 2000, message = "{validation.regulatory.reference.max.size}") String regulatoryReference,

        LocalDate dateOfRevision,

        @Size(max = 1000, message = "{validation.source.max.size}") String source,

        @Size(max = 500, message = "{validation.regulatory.category.max.size}") String regulatoryCategory,

        @Size(max = 1000, message = "{validation.safety.consent.max.size}") String safetyConcern,

        LocalDate initialListingDate,

        LocalDate allowedUntil) {
}
