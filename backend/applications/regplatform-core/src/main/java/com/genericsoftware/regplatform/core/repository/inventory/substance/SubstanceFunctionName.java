package com.genericsoftware.regplatform.core.repository.inventory.substance;

import java.util.UUID;

/**
 * Flat projection of one Function Inventory entry assigned to one substance (MP-733). Loaded for a whole set of
 * substances in one query.
 *
 * @param substanceId the substance
 * @param functionName the Function Inventory entry's name, never {@code null}
 * @since 1.0
 */
public record SubstanceFunctionName(UUID substanceId, String functionName) {
}
