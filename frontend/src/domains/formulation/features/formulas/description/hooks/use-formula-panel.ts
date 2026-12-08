// src/domains/formulation/features/formulas/description/hooks/use-formula-panel.ts
"use client"

import * as React from "react"
import { getFormulaComposition } from "../../api/formula-composition"
import { getFormulaById } from "../../api/formulas"
import { apiError } from "../../lib/api-error"
import type { Formula, FormulaComposition } from "../../types"

/**
 * The two reads behind the read-only FORMULA side panel (MP-691 AC14).
 *
 * THEY EXIST BECAUSE A COMPONENT MAY NOT CALL THE API LAYER (`frontend/CLAUDE.md`
 * — "Never: call the API directly inside a component"). Nothing new is fetched
 * and nothing is mocked here: both functions are the EXISTING reads, already on
 * the real backend, called with the panel's formula id. There is no new endpoint
 * and no second representation of a formula.
 *
 * TWO HOOKS, NOT ONE, and that is deliberate. The header has to render while the
 * composition is still in flight, and a failed composition read must leave the
 * header alone — one combined `loading` / `error` pair could do neither. They are
 * also read by two different components, which is the shape that lets the panel's
 * body own its own retry.
 *
 * NEITHER TOASTS. `getFormulaById` suppresses the interceptor's toast and maps
 * 404 to null, which is this feature's "not created / not there any more" tier
 * rather than an error (`frontend/CLAUDE.md`'s three-tier rule); the composition
 * read's failure is rendered as the panel's error state with a retry. A panel
 * opened on a formula that has been deleted must not shout at the formulator
 * reading the formula they are actually working on.
 *
 * WHICH IS WHY BOTH FAILURES GO THROUGH `apiError`. With the toast suppressed,
 * the `Error` these hooks hand up is the ONLY place the server's localized
 * reason can still be read. `apiClient` rejects with a plain `ApiError` object
 * and not with an `Error`, so a bare `err instanceof Error ? err : new
 * Error("…")` would take the hardcoded branch every single time and throw
 * `problemDetail.detail` away — the mistake `lib/api-error.ts` exists to stop.
 *
 * BOTH TAKE THE GRID'S INVALIDATION COUNTER, and that is what keeps the panel
 * and the grid telling the same story. `useFormulaComposition` bumps
 * `premixTreeRefreshes` when this window comes back from a long enough absence,
 * because the round trip it is built for is the panel's OWN "Open full page"
 * link: the formulator opens the pre-mix in a new tab, types the percentage and
 * comes back. The grid then re-reads the tree, so its price, its total and its
 * AC15 cause note move; a panel subscribed to nothing kept its first response,
 * so the warning the panel exists to help clear disappeared from the line while
 * the panel still showed the composition that caused it. The counter is a
 * DEPENDENCY of both reads rather than part of the panel's `key`, so the panel
 * re-reads in place instead of remounting and replaying its entrance animation.
 */
export interface UseFormulaPanelFormulaResult {
  /** Null while loading, and for a formula that no longer resolves (404 → null). */
  formula: Formula | null
  loading: boolean
  /** A real failure only. A 404 is not one — it resolves as `formula: null`. */
  error: Error | null
}

export function useFormulaPanelFormula(
  formulaId: string,
  /**
   * The grid's `premixTreeRefreshes`. Every bump re-reads the SAME formula — see
   * the file header for the round trip that makes that necessary.
   */
  refreshes: number,
): UseFormulaPanelFormulaResult {
  const [formula, setFormula] = React.useState<Formula | null>(null)
  const [loading, setLoading] = React.useState(true)
  const [error, setError] = React.useState<Error | null>(null)

  /**
   * Reading a formula when the id changes — or when the grid invalidates its
   * pre-mix trees — is synchronising with something outside React, which is what
   * an effect is for. The `cancelled` guard is what keeps a superseded read from
   * writing state — a panel switched to another formula, a re-read triggered
   * while the first is still in flight, an unmount mid-flight, and StrictMode's
   * double invocation in development are all the same case.
   */
  React.useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError(null)
    // `refreshes` is a dependency of this READ and not of the request: its only
    // job is to make the effect run again for the same formula id.
    void refreshes
    getFormulaById(formulaId)
      .then((loaded) => {
        if (cancelled) return
        setFormula(loaded)
        setLoading(false)
      })
      .catch((err: unknown) => {
        if (cancelled) return
        setFormula(null)
        setError(apiError(err, "Couldn't load this formula"))
        setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [formulaId, refreshes])

  return { formula, loading, error }
}

export interface UseFormulaPanelCompositionResult {
  composition: FormulaComposition | null
  loading: boolean
  error: Error | null
  /** Wired to the panel's error state — the composition read is the retryable one. */
  refetch: () => Promise<void>
}

export function useFormulaPanelComposition(
  formulaId: string,
  /**
   * The grid's `premixTreeRefreshes`. Every bump re-reads the SAME composition —
   * this is the read that shows the percentage the formulator has just gone and
   * typed in the other tab.
   */
  refreshes: number,
): UseFormulaPanelCompositionResult {
  const [composition, setComposition] = React.useState<FormulaComposition | null>(null)
  const [loading, setLoading] = React.useState(true)
  const [error, setError] = React.useState<Error | null>(null)
  /**
   * Every load is guarded by a RUN ID rather than by a `cancelled` boolean, the
   * same guard `useFormulaComposition` applies to its own loads and for the same
   * reason: the retry button can issue a load while an effect-issued one is
   * still in flight, and only a monotonic id can tell the superseded one from
   * the current one.
   */
  const runRef = React.useRef(0)

  const load = React.useCallback(async () => {
    const run = runRef.current + 1
    runRef.current = run
    setLoading(true)
    setError(null)
    try {
      const loaded = await getFormulaComposition(formulaId)
      if (runRef.current !== run) return
      setComposition(loaded)
    } catch (err: unknown) {
      if (runRef.current !== run) return
      setComposition(null)
      setError(apiError(err, "Couldn't load this composition"))
    } finally {
      if (runRef.current === run) setLoading(false)
    }
  }, [formulaId])

  React.useEffect(() => {
    // `refreshes` is a dependency of this READ and not of `load` itself: the
    // retry button must keep one stable identity, and what a bump has to do is
    // run this effect again for the same formula id.
    void refreshes
    void load()
  }, [load, refreshes])

  return { composition, loading, error, refetch: load }
}
