package com.genericsoftware.regplatform.core.repository.formula;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * One candidate formula row of the "latest formula per Variant" computation (MP-693 &sect;10), carrying its parent
 * Variant id so a batch of rows can be grouped without a second query.
 *
 * <p>
 * Deliberately a flat projection rather than the {@code Formula} entity: the four fields below are everything the
 * response needs, so the query never loads the entity graph (site, formulator, status row) it would otherwise have to
 * initialise.
 *
 * @param variantId the parent Variant id, the grouping key
 * @param id the formula id
 * @param code the globally unique formula code
 * @param name the optional free-text formula name, or {@code null}
 * @param statusCode the {@code formula_status.code} string
 * @param createdDate the formula's creation timestamp, nullable - audit columns are left NULL for system writes
 * @since 1.0
 */
public record VariantFormulaSummary(UUID variantId, UUID id, String code, String name, String statusCode,
        ZonedDateTime createdDate) {
}
