package com.genericsoftware.regplatform.core.dto.formula;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for a Formula (MP-612 §2.1).
 *
 * <p>
 * The status is served as both {@code statusId} and {@code statusCode} so the client can key its own presentation
 * metadata off the stable code without a second lookup, and {@code locksComposition} is carried alongside it so the UI
 * never has to infer the §4.4 lock from a hardcoded list of status codes - the flag is read from the status reference
 * row.
 *
 * <p>
 * {@code premixParentIds} is deliberately absent: the dedicated {@code GET /v1/formulas/&#123;id&#125;/daughters}
 * endpoint answers the §4.5 question this list existed for, and no consumer reads the raw list.
 *
 * @param statusCode the stable status code (e.g. {@code VALIDATED_ACTIVE}), for client-side presentation lookup
 * @param locksComposition whether the composition is locked in the formula's current status (§4.4), read from the
 * status reference row rather than inferred from {@code statusCode}
 * @param versionReason the one-line statement of why this version exists, {@code null} when none was recorded - the
 * value MP-687's version-history table renders in its "Reason for this version" column
 * @param notes the formulator's free-length lab notebook, distinct from {@code versionReason}
 * @param duplicatedFromCode the source formula's code when created by duplication, otherwise {@code null} (§3.2)
 * @since 1.0
 */
public record FormulaResponse(UUID id, UUID variantId, String variantCode, String code, String externalCode,
        String name, UUID industrialSiteId, String industrialSiteName, UUID formulatorId, String formulatorName,
        UUID statusId, String statusCode, String statusLabel, Boolean locksComposition, BigDecimal referenceWeightG,
        String versionReason, String notes, Boolean isPremix, String duplicatedFromCode, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
