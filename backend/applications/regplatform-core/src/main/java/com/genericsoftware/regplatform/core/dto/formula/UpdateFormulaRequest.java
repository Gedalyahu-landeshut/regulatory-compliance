package com.genericsoftware.regplatform.core.dto.formula;

import jakarta.validation.constraints.Size;

import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for updating a Formula's eight audited attributes (MP-612 §2.1, §6.2).
 *
 * <p>
 * These eight fields are exactly the set §6.2 records as "Formula attribute modified"; the service writes one audit
 * entry per field whose value actually changes, and none for a field submitted with its current value.
 *
 * <p>
 * <strong>Partial-update contract.</strong> As with every {@code Optional}-field update record in this codebase, an
 * omitted key and an explicit {@code null} are both deserialized as {@link Optional#empty()} and leave the field
 * untouched. There is therefore <strong>no way to clear</strong> {@code externalCode}, {@code name},
 * {@code versionReason} or {@code notes} through this endpoint - only to leave them as they are or replace them with a
 * new value. Sending an empty string sets the field to an empty string, which is a stored value and not the same as
 * {@code null}.
 *
 * <p>
 * <strong>§2.1 lock rule.</strong> A change to {@code industrialSiteId} is refused with HTTP 409 while the formula's
 * composition is locked, because the site determines the site-specific raw material codes and prices of that
 * composition. The refusal aborts the whole update: nothing is written and no audit entry is recorded, so a refused
 * field can never leave a half-applied edit behind. Submitting the site's current value is not a change and is always
 * accepted. Every other attribute stays editable in every status.
 *
 * @param code the globally unique formula code
 * @param externalCode the ERP / industrial-system code
 * @param name the free-text name
 * @param industrialSiteId the manufacturing site; changeable only while the composition is unlocked (§2.1)
 * @param formulatorId the responsible formulator
 * @param versionReason the one-line statement of why this version exists, rendered as MP-687's "Reason for this
 * version" column; capped at 255 characters because it is a single history-table cell
 * @param notes the formulator's free-length lab notebook, deliberately uncapped
 * @param isPremix whether this formula may be consumed as an ingredient by others; turning it off is refused while
 * daughter formulas still reference it (§4.5)
 * @since 1.0
 */
public record UpdateFormulaRequest(Optional<@Size(max = 100, message = "{validation.formula.code.size}") String> code,
        Optional<@Size(max = 100, message = "{validation.formula.external.code.size}") String> externalCode,
        Optional<@Size(max = 255, message = "{validation.formula.name.size}") String> name,
        Optional<UUID> industrialSiteId, Optional<UUID> formulatorId,
        Optional<@Size(max = 255, message = "{validation.formula.version.reason.size}") String> versionReason,
        Optional<String> notes, Optional<Boolean> isPremix) {
}
