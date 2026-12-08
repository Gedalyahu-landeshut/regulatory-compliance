package com.genericsoftware.regplatform.core.dto.formula;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Request DTO for creating a Formula (MP-612 §3.2).
 *
 * <p>
 * The status is <strong>not</strong> accepted from the client: §3.2 fixes a new formula's status to {@code DEVELOPMENT}
 * regardless of how it was created, so the service initialises it and ignores any client opinion. The same applies to
 * {@code duplicatedFromCode}, which the service derives from {@code sourceFormulaId}, and to {@code isPremix}, which
 * starts {@code false} and is turned on later through the update endpoint.
 *
 * <p>
 * When {@code source} is either duplicate mode, {@code sourceFormulaId} is required; for {@code BLANK} it must be
 * omitted or {@code null}. The service enforces that pairing, records the provenance and, when duplicating, copies the
 * source's composition in the same transaction - phases and lines, but never a lot nor a batch (MP-690 AC10).
 *
 * @param variantId the parent Variant (required)
 * @param code the globally unique formula code (required)
 * @param externalCode an optional ERP / industrial-system code
 * @param name an optional free-text name
 * @param industrialSiteId the manufacturing site, a {@code site} reference row (required)
 * @param formulatorId the responsible formulator, a {@code team_member} reference row (required)
 * @param versionReason optional one-line statement of why this version exists, rendered as MP-687's "Reason for this
 * version" column; capped at 255 characters because it is a single history-table cell
 * @param notes optional free-length lab notebook, accumulated over the whole life of the formula and deliberately
 * uncapped
 * @param source how the formula is initialised (required)
 * @param sourceFormulaId the formula being duplicated; required for both duplicate modes, {@code null} for
 * {@code BLANK}
 * @since 1.0
 */
public record CreateFormulaRequest(@NotNull(message = "{validation.formula.variant.id.required}") UUID variantId,
        @NotBlank(message = "{validation.formula.code.required}") @Size(max = 100,
                message = "{validation.formula.code.size}") String code,
        @Size(max = 100, message = "{validation.formula.external.code.size}") String externalCode,
        @Size(max = 255, message = "{validation.formula.name.size}") String name,
        @NotNull(message = "{validation.formula.industrial.site.id.required}") UUID industrialSiteId,
        @NotNull(message = "{validation.formula.formulator.id.required}") UUID formulatorId,
        @Size(max = 255, message = "{validation.formula.version.reason.size}") String versionReason, String notes,
        @NotNull(message = "{validation.formula.source.required}") FormulaCreationSource source, UUID sourceFormulaId) {
}
