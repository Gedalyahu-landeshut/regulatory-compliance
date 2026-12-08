// src/domains/formulation/features/formulas/description/hooks/use-premix-expansion.ts
"use client"

import * as React from "react"
import { PREMIX_MAX_DEPTH } from "../../lib/premix-rules"

export interface UsePremixExpansionResult {
  isExpanded: (path: string) => boolean
  toggle: (path: string) => void
  /** Clears every open path. Used when the formula's site changes. */
  collapseAll: () => void
}

/**
 * Which (+) detail paths of the composition grid are open (MP-691 §5.2).
 *
 * DISPLAY-ONLY STATE, held OUTSIDE `useFormulaComposition` on purpose: that hook
 * is the owner of the composition's DATA, and this is the same kind of thing as
 * the INCI name selector and the column widths — what the grid is showing, not
 * what the formula contains. It is not persisted either: an expansion is a
 * glance, not a preference.
 *
 * A PATH is a line id followed by the node ids of the nesting path, joined by
 * `|` (`PremixDetailRow.path`). Keying on the whole path rather than on the node
 * id is what keeps the same nested pre-mix closed under one line while it is
 * open under another — the same pre-mix can legitimately appear twice in a
 * composition.
 *
 * CAPPED AT `PREMIX_MAX_DEPTH`: a path with more segments than that cannot be
 * opened. That is the display half of the 5-level limit; the data half is
 * `premixDetailRows`' own cap, and the authoritative half is the backend's at
 * MP-691's backend stage.
 */
export function usePremixExpansion(): UsePremixExpansionResult {
  const [open, setOpen] = React.useState<ReadonlySet<string>>(() => new Set())

  const isExpanded = React.useCallback((path: string) => open.has(path), [open])

  const toggle = React.useCallback((path: string) => {
    // `path` is "<lineId>|<nodeId>|…", so the number of separators IS the
    // nesting level the path reaches.
    if (path.split("|").length - 1 > PREMIX_MAX_DEPTH) return
    setOpen((previous) => {
      // A NEW Set every time, never a mutation: the Set is state, and React
      // compares by identity.
      const next = new Set(previous)
      if (next.has(path)) next.delete(path)
      else next.add(path)
      return next
    })
  }, [])

  const collapseAll = React.useCallback(() => {
    setOpen((previous) => (previous.size === 0 ? previous : new Set()))
  }, [])

  return { isExpanded, toggle, collapseAll }
}
