package com.genericsoftware.regplatform.core.dto.variant;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for Variant, backing both the Variant detail page and the Variants list under a Project.
 *
 * <p>
 * Besides the Variant's own fields and its {@code projectId}, this carries two formula-derived values -
 * {@code totalFormulas} and {@code latestFormula} - computed at read time from the {@code formula} table and backed by
 * no column (MP-693 &sect;10). They are served by the server rather than composed client-side precisely because a
 * client-side join reads a capped page: past that cap a Variant wrongly reads as having no formulas, which silently
 * unblocks the delete guard. A per-Variant computation has no page to truncate.
 *
 * <p>
 * "Team" (project team members) remains out of scope for this DTO - the frontend composes it from the Project endpoint.
 *
 * @param color the colour-swatch hex code (e.g. {@code #1a1a1a}), or {@code null} if no colour is set - distinct from
 * the free-text {@code shade} descriptor
 * @param totalFormulas the exact number of formulas under this Variant, derived at read time - never stored. Zero when
 * the Variant has none
 * @param latestFormula the Variant's formula with the greatest {@code createdDate}, whatever its status, or
 * {@code null} when it has none - derived at read time, never stored
 * @param estCostPerKg the estimated cost per kilogram of {@code latestFormula}, derived at read time (MP-729 AC4) by
 * {@code FormulaCostService} with the formula editor's cost-footer rules: only lines priced per kilogram in the
 * currency most priced lines use count, and nothing is converted. {@code null} when there is no latest formula or none
 * of its lines can be priced; non-null exactly when {@code estCostCurrencyCode} is
 * @param estCostCurrencyCode the currency {@code estCostPerKg} is expressed in, {@code null} exactly when
 * {@code estCostPerKg} is
 * @see LatestFormulaResponse
 * @since 1.0
 */
public record VariantResponse(UUID id, UUID projectId, String name, String code, String shade, String description,
        String texture, String fragrance, String color, int totalFormulas, LatestFormulaResponse latestFormula,
        BigDecimal estCostPerKg, String estCostCurrencyCode, ZonedDateTime createdDate, ZonedDateTime modifiedDate,
        String createdBy, String modifiedBy) {
}
