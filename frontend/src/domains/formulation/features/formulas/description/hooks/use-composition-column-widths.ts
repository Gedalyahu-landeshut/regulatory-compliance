// src/domains/formulation/features/formulas/description/hooks/use-composition-column-widths.ts
"use client"

import * as React from "react"
import {
  COMPOSITION_COLUMNS,
  DEFAULT_COMPOSITION_COLUMN_WIDTHS,
  clampCompositionColumnWidth,
  hasCustomCompositionColumnWidths,
  type CompositionColumnId,
  type CompositionColumnWidths,
} from "../../lib/composition-columns"

/**
 * Where the user's column widths live.
 *
 * ONE KEY FOR THE WHOLE GRID, not one per formula: it is the same ten columns on
 * every formula, so a per-formula key would make the preference feel forgotten
 * the moment the formulator opened the next version. Same reasoning, and the same
 * `localStorage` idiom, as `use-inci-name-type.ts` and `shared/hooks/use-column-visibility.ts`.
 * It is a display preference, so it is kept across sign-outs like those.
 */
const STORAGE_KEY = "formula-composition-column-widths"

/** How long after the last drag movement the widths are written to storage. */
const PERSIST_DELAY_MS = 250

export interface UseCompositionColumnWidthsResult {
  widths: CompositionColumnWidths
  /** Sets one column's width, clamped to its bounds. A no-op for a non-resizable column. */
  setWidth: (id: CompositionColumnId, width: number) => void
  /** Puts every column back to its default and forgets the stored preference. */
  reset: () => void
  /** True when at least one column differs from its default — what the Reset affordance keys on. */
  isCustomised: boolean
}

/**
 * Reads the stored widths, falling back to the defaults for anything missing,
 * unparseable or out of bounds.
 *
 * EVERY VALUE IS RE-CLAMPED on the way in, and unknown keys are ignored. The
 * stored blob is user-writable and outlives this build: a column removed from
 * `COMPOSITION_COLUMNS`, a hand-edited `0`, or a `null` from an older shape must
 * all degrade to a grid that renders correctly rather than to a column nobody can
 * grab again.
 */
function readStoredWidths(): CompositionColumnWidths {
  if (typeof window === "undefined") return { ...DEFAULT_COMPOSITION_COLUMN_WIDTHS }
  let parsed: unknown
  try {
    const stored = window.localStorage.getItem(STORAGE_KEY)
    if (stored === null) return { ...DEFAULT_COMPOSITION_COLUMN_WIDTHS }
    parsed = JSON.parse(stored)
  } catch {
    // Storage disabled by policy, or the entry is not JSON. The defaults are
    // still a correct grid.
    return { ...DEFAULT_COMPOSITION_COLUMN_WIDTHS }
  }
  if (typeof parsed !== "object" || parsed === null) {
    return { ...DEFAULT_COMPOSITION_COLUMN_WIDTHS }
  }
  const stored = parsed as Record<string, unknown>
  const widths = { ...DEFAULT_COMPOSITION_COLUMN_WIDTHS }
  for (const column of COMPOSITION_COLUMNS) {
    const value = stored[column.id]
    if (typeof value !== "number") continue
    widths[column.id] = clampCompositionColumnWidth(column, value)
  }
  return widths
}

/**
 * Owns the composition grid's column widths: the defaults, the user's drags, and
 * the per-user persistence of them.
 *
 * SSR / HYDRATION. The lazy initialiser reads `localStorage`, which the server
 * cannot, so this hook's first client value may differ from its first server
 * value — and that is safe **only because nothing renders it on that first
 * pass**. The widths reach the DOM exclusively through `CompositionGrid`, which
 * `CompositionTab` renders behind its loading gate, and
 * `useFormulaComposition` starts with `loading: true` — so the server render and
 * React's hydration pass both produce the skeleton, and the grid first mounts on
 * a client-only render. This is the same argument `use-inci-name-type.ts` relies
 * on for its own selector (also inside the grid), re-checked rather than
 * inherited. Move the grid out from behind that gate and this has to become a
 * mount effect.
 *
 * STORAGE IS WRITTEN FROM THE HANDLERS, DEBOUNCED — not from an effect keyed on
 * `widths`. A drag fires a pointermove per frame, so an effect would issue a
 * synchronous `setItem` sixty times a second; and an effect would also write on
 * mount, giving a key to every user who never touched a column. The pending
 * write is flushed on unmount so a drag followed immediately by a tab switch is
 * not lost.
 */
export function useCompositionColumnWidths(): UseCompositionColumnWidthsResult {
  const [widths, setWidths] = React.useState<CompositionColumnWidths>(readStoredWidths)

  const timerRef = React.useRef<number | null>(null)
  const pendingRef = React.useRef<CompositionColumnWidths | null>(null)
  /** Set by `reset`: the pending operation is a REMOVAL, not a write. */
  const pendingClearRef = React.useRef(false)

  const flush = React.useCallback(() => {
    if (timerRef.current !== null) {
      window.clearTimeout(timerRef.current)
      timerRef.current = null
    }
    const pending = pendingRef.current
    const clearing = pendingClearRef.current
    pendingRef.current = null
    pendingClearRef.current = false
    if (!clearing && pending === null) return
    try {
      if (clearing) window.localStorage.removeItem(STORAGE_KEY)
      else if (pending !== null) window.localStorage.setItem(STORAGE_KEY, JSON.stringify(pending))
    } catch {
      // Storage disabled or over quota: the widths still apply to this session.
    }
  }, [])

  // Flushing a pending write when the tab unmounts is synchronising with
  // something outside React, which is what an effect is for. `flush` is
  // `useCallback([])`-stable and only touches refs, so this runs exactly once
  // per mount and its StrictMode double-invoke is a no-op (nothing is pending).
  React.useEffect(() => flush, [flush])

  const schedule = (next: CompositionColumnWidths | null) => {
    pendingRef.current = next
    pendingClearRef.current = next === null
    if (timerRef.current !== null) window.clearTimeout(timerRef.current)
    timerRef.current = window.setTimeout(flush, PERSIST_DELAY_MS)
  }

  const setWidth = (id: CompositionColumnId, width: number) => {
    const column = COMPOSITION_COLUMNS.find((candidate) => candidate.id === id)
    // A non-resizable column has no handle, so this is unreachable from the UI —
    // it is here so the rule lives with the column table rather than only in the
    // markup that happens to honour it.
    if (column === undefined || !column.resizable) return
    const clamped = clampCompositionColumnWidth(column, width)
    if (clamped === widths[id]) return
    const next = { ...widths, [id]: clamped }
    setWidths(next)
    schedule(next)
  }

  const reset = () => {
    setWidths({ ...DEFAULT_COMPOSITION_COLUMN_WIDTHS })
    // The KEY IS REMOVED rather than overwritten with the defaults, so a later
    // change to a default is picked up instead of being masked by a stored copy
    // of the old one.
    schedule(null)
  }

  return {
    widths,
    setWidth,
    reset,
    // Derived during render, never an effect: it is a pure function of `widths`.
    isCustomised: hasCustomCompositionColumnWidths(widths),
  }
}
