// src/domains/formulation/features/formulas/description/hooks/use-formula-screening.ts
"use client"

import * as React from "react"
import { getFormulaScreeningRawMaterials } from "../../api/formula-screening"
import type {
  ScreeningAlertLabel,
  ScreeningCell,
  ScreeningRawMaterialRow,
} from "../../types/screening"

export interface UseFormulaScreeningResult {
  /** One row per raw material of the formula, sorted by share descending (AC2). */
  rows: ScreeningRawMaterialRow[]
  /** The ACTIVE alert labels, sorted by name (AC5) — as served. */
  alertLabels: ScreeningAlertLabel[]
  /** The alerts whose columns are shown. Starts as every active one (AC5). */
  selectedAlertIds: readonly string[]
  /** Adds or removes one alert from the selection. */
  toggleAlert: (alertLabelId: string) => void
  /**
   * The matrix: raw material id → alert label id → cell.
   *
   * A MISSING ENTRY IS THE `NOT_ENTERED` STATE, and the caller must read it that
   * way rather than expecting a cell for every pair: the server sends no
   * warning for a raw material nobody has assessed against an alert, and
   * inventing a cell per pair would be `rows × alerts` objects to say the same
   * thing.
   */
  cellsByRawMaterial: ReadonlyMap<string, ReadonlyMap<string, ScreeningCell>>
  loading: boolean
  error: Error | null
  refetch: () => Promise<void>
}

/**
 * Owns the whole Screening view's data (MP-727): the aggregated raw materials,
 * the alert labels, the alert selection and the warning behind every cell.
 *
 * ONE REQUEST per load: `getFormulaScreeningRawMaterials` serves the rows, the
 * active alert labels and every row's warnings together, so there is nothing
 * else to fetch and no partial failure to contain — the request either
 * succeeds and the whole view renders, or it fails, `error` is set and the tab
 * offers a retry.
 *
 * IT IS READ-ONLY — there is no mutation here and no toast. Alerts are edited on
 * the raw material's own page, never from this tab, so the hook has no CRUD and
 * the usual list-hook contract (`createEntry`/`updateEntry`/…) does not apply.
 * The api call is `suppressToast`, so this hook is the single error surface for
 * the view.
 */
export function useFormulaScreening(formulaId: string): UseFormulaScreeningResult {
  const [rows, setRows] = React.useState<ScreeningRawMaterialRow[]>([])
  const [alertLabels, setAlertLabels] = React.useState<ScreeningAlertLabel[]>([])
  const [selectedAlertIds, setSelectedAlertIds] = React.useState<readonly string[]>([])
  const [loading, setLoading] = React.useState(true)
  const [error, setError] = React.useState<Error | null>(null)

  /**
   * Which load is allowed to write state.
   *
   * Incremented as the FIRST statement of every run, before anything is
   * awaited, so a retry issued while an earlier load is still in flight wins
   * whichever order the two responses arrive in — and a run whose component has
   * unmounted writes nothing.
   */
  const loadIdRef = React.useRef(0)

  const load = React.useCallback(async (): Promise<void> => {
    loadIdRef.current += 1
    const loadId = loadIdRef.current
    setLoading(true)
    setError(null)

    try {
      const screening = await getFormulaScreeningRawMaterials(formulaId)

      if (loadIdRef.current !== loadId) return

      setRows(screening.rows)
      setAlertLabels(screening.alertLabels)
      // THE SELECTION IS SEEDED BY THE LOAD, not by an effect watching the
      // labels: everything is selected when the view opens (AC5), and deriving
      // that in an effect would either fight the user's first deselection or
      // need a "has the user touched it" flag to avoid doing so.
      setSelectedAlertIds(screening.alertLabels.map((label) => label.id))
    } catch (err) {
      if (loadIdRef.current !== loadId) return
      setError(err instanceof Error ? err : new Error("Couldn't load the screening"))
    } finally {
      if (loadIdRef.current === loadId) setLoading(false)
    }
  }, [formulaId])

  React.useEffect(() => {
    void load()
  }, [load])

  const toggleAlert = React.useCallback((alertLabelId: string) => {
    setSelectedAlertIds((current) =>
      current.includes(alertLabelId)
        ? current.filter((id) => id !== alertLabelId)
        : [...current, alertLabelId],
    )
  }, [])

  /**
   * The cells, DERIVED from the rows' served warnings — not a further piece of
   * state.
   *
   * Each row carries its own warnings keyed by alert label, so the matrix is a
   * regroup of what was already fetched; holding it in state as well would be a
   * copy that can disagree with its source. Status, notes and the last-update
   * date are taken as served.
   */
  const cellsByRawMaterial = React.useMemo<
    ReadonlyMap<string, ReadonlyMap<string, ScreeningCell>>
  >(() => {
    const matrix = new Map<string, ReadonlyMap<string, ScreeningCell>>()
    for (const row of rows) {
      const byAlert = new Map<string, ScreeningCell>()
      for (const warning of row.warnings) {
        byAlert.set(warning.alertLabelId, {
          rawMaterialId: row.rawMaterialId,
          alertLabelId: warning.alertLabelId,
          status: warning.pictogram,
          notes: warning.notes,
          lastUpdatedAt: warning.lastUpdatedAt,
        })
      }
      matrix.set(row.rawMaterialId, byAlert)
    }
    return matrix
  }, [rows])

  return {
    rows,
    alertLabels,
    selectedAlertIds,
    toggleAlert,
    cellsByRawMaterial,
    loading,
    error,
    refetch: load,
  }
}
