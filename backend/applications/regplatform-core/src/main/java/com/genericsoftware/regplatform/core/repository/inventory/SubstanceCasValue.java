package com.genericsoftware.regplatform.core.repository.inventory;

import java.util.UUID;

/**
 * Flat projection of one CAS number carried by one of a substance's identifiers (MP-690). Loaded for a whole set of
 * substances in one query.
 *
 * @param substanceId the substance
 * @param casNumber the CAS number
 * @since 1.0
 */
public record SubstanceCasValue(UUID substanceId, String casNumber) {
}
