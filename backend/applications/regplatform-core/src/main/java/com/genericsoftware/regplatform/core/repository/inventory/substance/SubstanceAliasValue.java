package com.genericsoftware.regplatform.core.repository.inventory.substance;

import java.util.UUID;

/**
 * Flat projection of one substance alias: which substance, which alias type, and the alias INCI name (MP-690 Delta 1
 * item 4a). Loaded for a whole set of substances in one query.
 *
 * @param substanceId the substance
 * @param aliasTypeId the alias type (admin-managed reference data)
 * @param value the alias INCI name
 * @since 1.0
 */
public record SubstanceAliasValue(UUID substanceId, UUID aliasTypeId, String value) {
}
