package com.genericsoftware.regplatform.core.dto.inventory.substance.restriction;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceRestrictionType;

import java.util.Optional;

/**
 * Search criteria for filtering regulatory restrictions.
 *
 * <p>
 * All fields are optional. Empty criteria fields are ignored in the search, allowing selective filtering.
 *
 * @param countryCode optional country code filter
 * @param substanceRestrictionType optional restriction type filter
 * @since 1.0
 */
public record SubstanceRestrictionSearchCriteria(Optional<String> countryCode,
        Optional<SubstanceRestrictionType> substanceRestrictionType) {
}
