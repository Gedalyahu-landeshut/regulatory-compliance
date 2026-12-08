package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/**
 * One substance of a raw material's aggregated ACTIVE composition, as shown in the formula grid's INCI column (MP-690
 * AC17/AC18).
 *
 * <p>
 * {@code namesByType} holds every name OTHER than the EU one: key {@code "US"} for the US INCI name, plus one key per
 * substance alias TYPE id (a UUID string) for that alias's INCI name. Blank values are omitted, so a missing key means
 * "no name of that type" and the client falls back to {@code euName}.
 *
 * @param substanceId the substance
 * @param euName the EU INCI name, always present
 * @param namesByType the other names by type identifier
 * @param percentageUsed the concentration in the raw material - the sort key, not for display
 * @since 1.0
 */
public record InciEntryResponse(UUID substanceId, String euName, Map<String, String> namesByType,
        BigDecimal percentageUsed) {
}
