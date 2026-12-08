package com.genericsoftware.regplatform.core.dto.variant;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * The single formula a Variant is currently identified by on the Variants list, the Project Overview tab and the
 * Variant detail page (MP-693 &sect;10).
 *
 * <p>
 * "Latest" is purely chronological: the Variant's formula with the greatest {@code createdDate}, <em>whatever its
 * status</em>. A {@code VALIDATED_ACTIVE} formula never outranks a newer {@code DEVELOPMENT} one - "which formula is in
 * production" is a different question, answered by the Variant's Formulas tab and deliberately nowhere else.
 *
 * <p>
 * Computed at read time from the {@code formula} table - never stored, and backed by no column. See
 * {@code FormulaRepository#findLatestByVariantIdIn} for the ordering, including the tie-break and the NULL-date rule.
 *
 * @param id the formula id, required so the surfaces can link to {@code /formulation/formulas/{id}}
 * @param code the globally unique formula code, e.g. {@code PRJ5234MA-1.06}
 * @param name the optional free-text formula name, or {@code null} when unset
 * @param status the {@code formula_status.code} string, e.g. {@code VALIDATED_ACTIVE}. Carried verbatim for display;
 * behaviour is never inferred from it - see {@code FormulaStatus}
 * @param createdDate the FORMULA's creation timestamp - not the Variant's - or {@code null} when the row was written by
 * a system operation (audit columns are nullable by design)
 * @since 1.0
 */
public record LatestFormulaResponse(UUID id, String code, String name, String status, ZonedDateTime createdDate) {
}
