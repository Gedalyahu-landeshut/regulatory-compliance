// src/domains/formulation/features/formulas/hooks/use-formula-search.ts
"use client"

import * as React from "react"
import { searchFormulas } from "../api/formulas"
import { EMPTY_FORMULA_FILTERS } from "../types"
import type { Formula, FormulaStatus } from "../types"

/** Debounce before querying, matching the list's search debounce. */
const DEBOUNCE_MS = 300

interface UseFormulaSearchOptions {
  /** Free-text term. Debounced, so a search box does not query per keystroke. */
  search?: string
  /** Restrict to one Variant. */
  variantId?: string | null
  /** Restrict to one status, by its stable `code`. */
  status?: FormulaStatus | null
  /** How many rows to ask for. */
  size: number
  /** Sort param — a frontend column id, as `searchFormulas` documents. */
  sort?: string
  /** False fetches nothing, so a closed dialog is silent. Defaults to true. */
  enabled?: boolean
}

/**
 * A small, SCOPED formula query for the places that need a handful of formulas
 * rather than a page of the list — the §3.2 duplicate-source picker, the
 * "last formula of this Variant" lookup, and the Variant's active sibling.
 *
 * Each of those used to read a filtered slice of a whole-table snapshot; every
 * one is now a narrow server query (MP-682).
 *
 * The options are deliberately PRIMITIVES rather than a `FormulaFilters` object:
 * a caller passing an inline object would build a new identity every render and
 * re-fire the fetch, and the three call sites only ever need these three
 * criteria. Add a parameter here rather than widening it back to an object.
 */
export function useFormulaSearch({
  search = "",
  variantId = null,
  status = null,
  size,
  sort,
  enabled = true,
}: UseFormulaSearchOptions) {
  const [formulas, setFormulas] = React.useState<Formula[]>([])
  const [loading, setLoading] = React.useState(false)

  const [debouncedSearch, setDebouncedSearch] = React.useState(search)
  React.useEffect(() => {
    const handle = setTimeout(() => setDebouncedSearch(search), DEBOUNCE_MS)
    return () => clearTimeout(handle)
  }, [search])

  React.useEffect(() => {
    if (!enabled) {
      setFormulas([])
      return
    }
    let cancelled = false
    setLoading(true)
    searchFormulas(
      { ...EMPTY_FORMULA_FILTERS, search: debouncedSearch, variantId, status },
      0,
      size,
      sort,
    )
      .then((result) => {
        if (!cancelled) setFormulas(result.items)
      })
      .catch(() => {
        // apiClient already toasted. These are all optional lookups — a picker
        // with no results, or an unnamed sibling — so the caller stays usable.
        if (!cancelled) setFormulas([])
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => { cancelled = true }
  }, [enabled, debouncedSearch, variantId, status, size, sort])

  return { formulas, loading }
}
