package com.genericsoftware.regplatform.core.dto.formula;

import java.util.List;
import java.util.UUID;

/**
 * A formula's Screening tab in one answer (MP-727): its aggregated raw materials, the active alert labels and, on each
 * row, that raw material's warnings for those labels.
 *
 * <p>
 * <strong>Deliberately not paginated.</strong> The verdict per alert and the single-alert summary are computed by the
 * client over EVERY row, so a page of rows would make both wrong. The alert labels are not capped either.
 *
 * <pre>
 * GET /v1/formulas/{formulaId}/screening/raw-materials
 * </pre>
 *
 * @param formulaId the screened formula
 * @param isPremix whether the screened formula is itself a pre-mix, which decides which "Not included" lines are left
 * out (a pre-mix keeps its {@code FINAL_FORMULA} lines, an ordinary formula drops every marked line)
 * @param alertLabels the ACTIVE alert labels (a label whose {@code active} flag is {@code null} counts as active),
 * sorted by name ignoring case
 * @param rows one row per raw material, sorted by total percentage descending, then by commercial name
 * @see ScreeningRawMaterialRowResponse
 * @since 1.0
 */
public record FormulaScreeningResponse(UUID formulaId, Boolean isPremix, List<ScreeningAlertLabelResponse> alertLabels,
        List<ScreeningRawMaterialRowResponse> rows) {
}
