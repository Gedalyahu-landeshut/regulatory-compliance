package com.genericsoftware.regplatform.core.repository.formula;

import java.util.UUID;

/**
 * Flat projection of one pre-mix formula offered by the composition grid's ingredient search (MP-691 AC1): everything
 * the picker renders except the pre-mix's own total, which is derived from its composition lines by a separate batched
 * query.
 *
 * @param premixFormulaId the pre-mix formula id
 * @param code the formula code
 * @param name the formula name, {@code null} when it has none
 * @param statusCode the status's stable code
 * @param statusLabel the status's display label
 * @param statusColor the status's admin-settable hex colour
 * @since 1.0
 */
public record PremixCandidateRow(UUID premixFormulaId, String code, String name, String statusCode, String statusLabel,
        String statusColor) {
}
