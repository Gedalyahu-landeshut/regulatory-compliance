package com.genericsoftware.regplatform.core.dto.formula;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * Request DTO for rewriting the order of a formula's lines (MP-690 AC11, the up/down buttons).
 *
 * <p>
 * The phase order becomes the order in which each phase first appears in the list, and the line order within a phase
 * becomes the list order. Lines not listed keep their relative order after the listed ones, so a stale client order
 * never drops a line; ids that are not lines of the formula are ignored. Phases never interleave.
 *
 * @param orderedLineIds the line ids in the wanted order
 * @since 1.0
 */
public record ReorderFormulaLinesRequest(
        @NotNull(message = "{validation.formula.line.order.ids.required}") List<UUID> orderedLineIds) {
}
