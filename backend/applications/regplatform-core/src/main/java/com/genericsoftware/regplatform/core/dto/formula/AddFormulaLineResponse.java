package com.genericsoftware.regplatform.core.dto.formula;

import java.util.UUID;

/**
 * Response of {@code POST /v1/formulas/{formulaId}/lines} (MP-690): the id of the empty line just created, plus the
 * whole composition, since inserting a line renumbers the lines after it.
 *
 * @param createdLineId the id of the new line
 * @param composition the formula's composition after the insert
 * @since 1.0
 */
public record AddFormulaLineResponse(UUID createdLineId, FormulaCompositionResponse composition) {
}
