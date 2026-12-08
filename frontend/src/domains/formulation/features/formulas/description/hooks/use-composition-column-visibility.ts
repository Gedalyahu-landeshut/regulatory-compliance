// src/domains/formulation/features/formulas/description/hooks/use-composition-column-visibility.ts
"use client"

import * as React from "react"
import {
  DEFAULT_COMPOSITION_COLUMN_VISIBILITY,
  clampCompositionColumnVisibility,
  visibleCompositionColumns,
  type CompositionColumn,
  type CompositionColumnId,
  type CompositionColumnVisibility,
} from "../../lib/composition-columns"

/**
 * Where the user's CHOICE OF COLUMNS lives (MP-733 AC5).
 *
 * A SIBLING OF `use-composition-column-widths.ts`, and deliberately NOT a use of
 * the shared `shared/hooks/use-column-visibility.ts`. Three differences, each of
 * which an acceptance criterion depends on:
 *   * the shared hook writes storage from a MOUNT EFFECT, so every user who
 *     never opened the control would be given a key — AC3 says a user who does
 *     nothing keeps today's columns, and a key written on mount is exactly how
 *     that promise gets broken by the next change to the defaults;
 *   * it has no reset-to-defaults, which AC5 asks for;
 *   * it has no notion of a column that cannot be hidden (AC2).
 *
 * ONE KEY FOR THE WHOLE GRID, not one per formula, for the widths hook's own
 * reason: it is the same columns on every formula, so a per-formula key would
 * make the preference feel forgotten the moment the formulator opened the next
 * version. It is a display preference, so it is kept across sign-outs like the
 * widths and the INCI name type.
 */
const STORAGE_KEY = "formula-composition-column-visibility"

export interface UseCompositionColumnVisibilityResult {
  visibility: CompositionColumnVisibility
  /**
   * The visible columns in table order — the grid's ONE list.
   *
   * `CompositionGrid` renders its `<colgroup>`, its header row and every
   * full-width `colSpan` from exactly this array; it is derived here rather than
   * in the grid so that the list and the `isVisible` the cells read cannot be
   * two derivations of the same choice.
   */
  visibleColumns: CompositionColumn[]
  isVisible: (id: CompositionColumnId) => boolean
  /**
   * Applies a WHOLE visibility object, clamped.
   *
   * This is what the shared `ColumnVisibilityControl`'s Show All / Hide All hand
   * back: a fresh object naming only the HIDEABLE columns. Clamping on the way in
   * is what keeps the four always-shown columns on through a Hide All — and it is
   * the same function that guards the stored blob, so the rule lives in one
   * place rather than in two.
   */
  setVisibility: (next: Record<string, boolean>) => void
  /** Back to the defaults, and the stored preference is forgotten (AC5). */
  reset: () => void
}

/**
 * NO `isCustomised` HERE, unlike `useCompositionColumnWidths`, and no per-column
 * `toggle`. The widths hook reports `isCustomised` because its Reset is a button
 * on the toolbar row that appears only once a column has been dragged; this
 * Reset lives inside the Columns dropdown, costs no permanent chrome and is
 * offered unconditionally (AC5 asks for a Reset, not a conditional one), so
 * nothing would read it. The shared `ColumnVisibilityControl` likewise hands
 * back a WHOLE visibility object for a checkbox, a Show All and a Hide All
 * alike, so `setVisibility` is the only writer a toggle could have had.
 */

/**
 * Reads the stored choice, falling back to the defaults for anything missing,
 * unparseable or unknown.
 *
 * EVERYTHING GOES THROUGH `clampCompositionColumnVisibility`, so a column removed
 * from `COMPOSITION_COLUMNS`, a hand-edited entry or a `null` from an older shape
 * all degrade to a grid that renders correctly — and a non-hideable column can
 * never arrive hidden.
 */
function readStoredVisibility(): CompositionColumnVisibility {
  if (typeof window === "undefined") return { ...DEFAULT_COMPOSITION_COLUMN_VISIBILITY }
  try {
    const stored = window.localStorage.getItem(STORAGE_KEY)
    if (stored === null) return { ...DEFAULT_COMPOSITION_COLUMN_VISIBILITY }
    return clampCompositionColumnVisibility(JSON.parse(stored))
  } catch {
    // Storage disabled by policy, or the entry is not JSON. The defaults are
    // still a correct grid.
    return { ...DEFAULT_COMPOSITION_COLUMN_VISIBILITY }
  }
}

/**
 * Owns which composition columns are shown: the defaults, the user's choice, and
 * the per-user persistence of it.
 *
 * SSR / HYDRATION. The lazy initialiser reads `localStorage`, which the server
 * cannot, so this hook's first client value may differ from its first server
 * value — and that is safe **only because nothing renders it on that first
 * pass**. The choice reaches the DOM exclusively through `CompositionGrid` and
 * the toolbar row above it, both of which `CompositionTab` renders behind its
 * loading gate, and `useFormulaComposition` starts with `loading: true`: the
 * server render and React's hydration pass both produce
 * `FormulaDescriptionSkeleton`, which draws the DEFAULT columns. This is the
 * argument `use-composition-column-widths.ts` records for its own storage read,
 * re-checked rather than inherited. Move the grid out from behind that gate and
 * this has to become a mount effect.
 *
 * STORAGE IS WRITTEN FROM THE HANDLERS, NOT FROM AN EFFECT — and, unlike the
 * widths, NOT DEBOUNCED: a toggle is one click, where a drag fires a pointermove
 * per frame. An effect keyed on `visibility` would also write on mount, giving a
 * key to every user who never touched the control, which is precisely what AC3
 * forbids.
 */
export function useCompositionColumnVisibility(): UseCompositionColumnVisibilityResult {
  const [visibility, setVisibilityState] =
    React.useState<CompositionColumnVisibility>(readStoredVisibility)

  /** Writes the choice, or REMOVES the key when `next` is null (the reset). */
  const persist = React.useCallback((next: CompositionColumnVisibility | null) => {
    try {
      if (next === null) window.localStorage.removeItem(STORAGE_KEY)
      else window.localStorage.setItem(STORAGE_KEY, JSON.stringify(next))
    } catch {
      // Storage disabled or over quota: the choice still applies to this session.
    }
  }, [])

  const apply = React.useCallback(
    (raw: unknown) => {
      const next = clampCompositionColumnVisibility(raw)
      setVisibilityState(next)
      persist(next)
    },
    [persist],
  )

  const setVisibility = React.useCallback(
    (next: Record<string, boolean>) => apply(next),
    [apply],
  )

  const reset = React.useCallback(() => {
    setVisibilityState({ ...DEFAULT_COMPOSITION_COLUMN_VISIBILITY })
    // The KEY IS REMOVED rather than overwritten with the defaults, so a later
    // change to a `defaultVisible` is picked up instead of being masked by a
    // stored copy of the old one. Same reasoning as the widths' Reset.
    persist(null)
  }, [persist])

  const isVisible = React.useCallback((id: CompositionColumnId) => visibility[id], [visibility])

  // Derived during render, never in an effect: a pure function of `visibility`.
  // The grid consumes THIS array rather than calling
  // `visibleCompositionColumns` itself, so there is one derivation of the list.
  const visibleColumns = React.useMemo(() => visibleCompositionColumns(visibility), [visibility])

  return { visibility, visibleColumns, isVisible, setVisibility, reset }
}
