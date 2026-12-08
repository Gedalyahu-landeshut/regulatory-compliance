// src/domains/formulation/features/formulas/types/screening.ts
//
// The Screening tab's model (MP-727).
//
// `ScreeningRawMaterials` and everything it carries is the response of
// `GET /v1/formulas/{formulaId}/screening/raw-materials`, exactly as served:
// the aggregated raw materials of the formula, the active alert labels and
// every row's warnings for those labels. The aggregation rules themselves
// (pre-mix expansion, "Not included" removal, renormalisation, merge, rounding,
// sort) are the backend's and are not represented here.
//
// The cell types at the bottom are CLIENT-ONLY: the hook derives them from the
// served warnings, adding the `NOT_ENTERED` state for a (row, label) pair the
// server sent no warning for.

import type { Pictogram } from "@/domains/raw-materials/api/raw-material-warnings"

/** One ACTIVE alert label, as the screening endpoint serves it. */
export interface ScreeningAlertLabel {
  id: string
  name: string
}

/** One raw material's warning for one active alert label. */
export interface ScreeningWarning {
  alertLabelId: string
  pictogram: Pictogram
  /** The warning's notes, or `""` when there are none. Never null. */
  notes: string
  /**
   * ISO-8601: the warning's modified date, or its created date if never edited.
   * Null when the warning has neither audit date (possible for a system write).
   */
  lastUpdatedAt: string | null
}

/** One screened raw material: exactly one row per material (AC2). */
export interface ScreeningRawMaterialRow {
  rawMaterialId: string
  commercialName: string
  /**
   * The material's total share of the formula, in percent, rounded to two
   * decimals by the server.
   *
   * Every contribution is summed BEFORE rounding, so the unrounded shares total
   * 100 after renormalisation (AC4); the two-decimal figures shown can drift by
   * a cent or two from 100, exactly as the composition footer's rounded
   * subtotals do.
   */
  totalPercentage: number
  /** Every phase the material appears in, in first-appearance order ("A", "C"). */
  phases: string[]
  /**
   * The codes of the pre-mixes the material reached the formula through, in
   * outermost-first order. Empty when it is used directly only. A material
   * nested two levels deep carries BOTH codes, so the row can say the whole
   * route rather than just its last leg.
   */
  viaPremixCodes: string[]
  /**
   * The material's warnings for the ACTIVE alert labels only. Never null. A
   * label with no entry here means nobody has entered a warning for it.
   */
  warnings: ScreeningWarning[]
}

/** What `GET /v1/formulas/{formulaId}/screening/raw-materials` serves. */
export interface ScreeningRawMaterials {
  formulaId: string
  /**
   * Whether the formula being screened is itself a pre-mix, which selects which
   * of AC4's two exclusion rules the server applied.
   */
  isPremix: boolean
  /** The ACTIVE alert labels, sorted by name (AC5). */
  alertLabels: ScreeningAlertLabel[]
  /** One row per raw material, sorted by `totalPercentage` descending (AC2). */
  rows: ScreeningRawMaterialRow[]
}

/**
 * What a cell of the matrix can show (AC6).
 *
 * `NOT_ENTERED` IS A CLIENT-ONLY STATE and is never written: it means "no
 * warning row exists for this raw material and this alert". It is NOT the same
 * thing as `QUESTION` (a status someone chose) and must not look like it — "not
 * entered" is not "OK" either, which is why AC7 counts it as orange.
 */
export type ScreeningCellStatus = Pictogram | "NOT_ENTERED"

/** One raw material's status for one alert. */
export interface ScreeningCell {
  rawMaterialId: string
  alertLabelId: string
  status: ScreeningCellStatus
  /** The warning's notes, or `""` when there are none. */
  notes: string
  /** The warning's `lastUpdatedAt` as served. Null when nothing was entered, or when the warning has no audit date. */
  lastUpdatedAt: string | null
}
