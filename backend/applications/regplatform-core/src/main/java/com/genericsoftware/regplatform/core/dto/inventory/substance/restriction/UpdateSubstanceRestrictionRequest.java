package com.genericsoftware.regplatform.core.dto.inventory.substance.restriction;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceRestrictionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for updating an existing regulatory restriction.
 *
 * <p>
 * All fields are optional to support partial updates. Only provided fields will be updated.
 *
 * @param countryCode optional new country code
 * @param substanceRestrictionType optional new restriction type
 * @param maximumPercentage optional new maximum percentage
 * @param applicationIds optional new list of application IDs
 * @param applicationAndUseNotes optional new application and use notes
 * @param observations optional new observations
 * @param internalComment optional new internal comment
 * @param labelingRequirements optional new labeling requirements
 * @param regulatoryReference optional new regulatory reference
 * @param dateOfRevision optional new date of revision
 * @param source optional new source
 * @param regulatoryCategory optional new regulatory category
 * @param safetyConcern optional new safety consent
 * @param initialListingDate optional new initial listing date
 * @param allowedUntil optional new allowed until date
 * @since 1.0
 */
public record UpdateSubstanceRestrictionRequest(Optional<String> countryCode,
        Optional<SubstanceRestrictionType> substanceRestrictionType, Optional<BigDecimal> maximumPercentage,
        Optional<List<UUID>> applicationIds, Optional<String> applicationAndUseNotes, Optional<String> observations,
        Optional<String> internalComment, Optional<String> labelingRequirements, Optional<String> regulatoryReference,
        Optional<LocalDate> dateOfRevision, Optional<String> source, Optional<String> regulatoryCategory,
        Optional<String> safetyConcern, Optional<LocalDate> initialListingDate, Optional<LocalDate> allowedUntil) {
}
