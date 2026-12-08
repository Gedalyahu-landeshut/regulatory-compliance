package com.genericsoftware.regplatform.core.dto.formula;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for one entry of a Formula's History trail (MP-612 §6.2).
 *
 * <p>
 * Every user-facing string in this record is <strong>display-ready</strong>: the client renders {@code by},
 * {@code previousValue} and {@code newValue} verbatim and performs no identifier resolution of its own. That resolution
 * happens server-side when the entry is written, which also means an entry keeps showing the name that was current at
 * the time of the change even if the site or formulator is renamed later - the correct behaviour for an append-only
 * regulatory trail.
 *
 * <p>
 * {@code attribute} is the one deliberate exception: it carries the request field KEY (one of {@code code},
 * {@code externalCode}, {@code name}, {@code industrialSiteId}, {@code formulatorId}, {@code notes}, {@code isPremix}),
 * not a human label. The client maps the key to a localized label at render time, so a stored key never silently
 * changes meaning.
 *
 * @param by the acting username, or the literal {@code System} for automatically triggered events (§6.3)
 * @param attribute the changed attribute's field key for {@code ATTRIBUTE_MODIFIED} events, otherwise {@code null}
 * @param previousValue the pre-change DISPLAY value (site name, formulator display name, or {@code Yes}/{@code No} for
 * the pre-mix flag), otherwise {@code null}
 * @param newValue the post-change DISPLAY value, resolved the same way as {@code previousValue}
 * @since 1.0
 */
public record FormulaAuditEventResponse(UUID id, UUID formulaId, String type, String typeLabel, ZonedDateTime at,
        String by, String fromStatus, String toStatus, String attribute, String previousValue, String newValue,
        String reason, String detail) {
}
