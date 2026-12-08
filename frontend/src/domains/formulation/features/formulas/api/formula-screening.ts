// src/domains/formulation/features/formulas/api/formula-screening.ts
//
// The Screening tab's data access (MP-727), on the real backend.
//
// ONE READ for the whole view: `GET /v1/formulas/{formulaId}/screening/raw-materials`.
// It serves the aggregated raw materials, the active alert labels and every
// row's warnings for those labels, so the tab makes no other request.
//
// The server owns every screening rule — empty lines dropped, the QSP share
// derived, pre-mixes expanded at every nesting level, "Not included" lines
// removed according to whether the screened formula is itself a pre-mix, the
// survivors renormalised to 100 %, one row per raw material, two-decimal
// rounding, the sort by share descending, the active-only label filter sorted by
// name — so the response is returned AS SERVED, with no mapping and no
// client-side re-aggregation.
//
// ERROR CONTRACT: `{ suppressToast: true }`, because `useFormulaScreening` is
// the view's single error surface — a failure rejects as the shared `ApiError`,
// the hook sets `error` and the tab offers a retry. Without the flag the
// `apiClient` interceptor would toast beside it.

import apiClient from "@/shared/lib/api-client"
import type { ScreeningRawMaterials } from "../types/screening"

/**
 * The screening of a formula: its aggregated raw materials (one row per raw
 * material, pre-mixes expanded, "Not included" lines removed, renormalised to
 * 100 %, sorted by share descending — AC2-AC4), the active alert labels (AC5)
 * and each row's warnings for them (AC6).
 *
 * IT IS DELIBERATELY NOT PAGINATED: the verdict per alert (AC7) and the
 * single-alert summary (AC8) are computed over the WHOLE set, so a page of rows
 * would make both of them report something that is not true of the formula.
 */
export async function getFormulaScreeningRawMaterials(
  formulaId: string,
): Promise<ScreeningRawMaterials> {
  const response = await apiClient.get<ScreeningRawMaterials>(
    `/v1/formulas/${formulaId}/screening/raw-materials`,
    { suppressToast: true },
  )
  return response.data
}
