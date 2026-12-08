// src/domains/formulation/features/variants/description/hooks/use-variant-formulas.ts
"use client"

import * as React from "react"
import { searchFormulas } from "@/domains/formulation/features/formulas/api/formulas"
import { EMPTY_FORMULA_FILTERS } from "@/domains/formulation/features/formulas/types"
import type { Formula } from "@/domains/formulation/features/formulas/types"

/**
 * Newest created first (MP-687 AC1). A module constant, not hook state: this tab
 * has no sort control — the ticket fixes the order and forbids moving the
 * production formula out of its chronological position — so a `SortingState`
 * here would be state nothing could change.
 *
 * It is also the endpoint's own default ordering.
 */
const SORT = "createdDate,DESC"

const DEFAULT_PAGE_SIZE = 20

export interface UseVariantFormulasResult {
  /** One page of the variant's formulas, most recently created first. */
  formulas: Formula[]
  loading: boolean
  error: Error | null
  totalElements: number
  totalPages: number
  currentPage: number
  pageSize: number
  refetch: () => void
  nextPage: () => void
  previousPage: () => void
  setPageSize: (size: number) => void
}

/**
 * The variant's formula history, for the Formulas tab (MP-687).
 *
 * REUSES the existing variant-scoped listing rather than adding an endpoint
 * (AC7): `searchFormulas` pushes `filters.variantId` into
 * `GET /v1/formulas/search` as a request param, and filtering, sorting and
 * paging all happen server-side. Nothing is narrowed in the browser.
 *
 * There is no `enabled` option: Radix's `Tabs.Content` mounts conditionally
 * (staying mounted while inactive is the opt-in `forceMount` prop, which
 * `@/shared/ui/tabs` does not set), so this hook does not exist while the
 * Overview tab is showing and issues no request.
 *
 * A variant with no formula is NOT an error: the endpoint returns an empty page,
 * which the tab renders as an empty state. Only a genuine failure sets `error`,
 * and `apiClient`'s interceptor has already toasted it — the hook does not toast
 * a second time.
 */
export function useVariantFormulas(variantId: string): UseVariantFormulasResult {
  const [formulas, setFormulas] = React.useState<Formula[]>([])
  const [loading, setLoading] = React.useState(true)
  const [error, setError] = React.useState<Error | null>(null)
  const [totalElements, setTotalElements] = React.useState(0)
  const [totalPages, setTotalPages] = React.useState(0)
  const [currentPage, setCurrentPage] = React.useState(0)
  const [pageSize, setPageSizeState] = React.useState(DEFAULT_PAGE_SIZE)
  // Bumped by `refetch` to re-run the effect below without duplicating the
  // request logic in a second callback.
  const [reloadToken, setReloadToken] = React.useState(0)

  React.useEffect(() => {
    if (!variantId) return
    let cancelled = false
    setLoading(true)
    searchFormulas({ ...EMPTY_FORMULA_FILTERS, variantId }, currentPage, pageSize, SORT)
      .then((result) => {
        if (cancelled) return
        setFormulas(result.items)
        setTotalElements(result.totalElements)
        setTotalPages(result.totalPages)
        setError(null)
      })
      .catch((err: unknown) => {
        if (cancelled) return
        // apiClient's interceptor already showed the toast. Keep the rows from
        // the failed read out of the table: a failure must render as an error
        // with a retry, never as "this variant has no formulas".
        setFormulas([])
        setTotalElements(0)
        setTotalPages(0)
        setError(
          err instanceof Error ? err : new Error("Couldn't load the variant's formulas"),
        )
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [variantId, currentPage, pageSize, reloadToken])

  const refetch = React.useCallback(() => setReloadToken((token) => token + 1), [])

  const nextPage = React.useCallback(
    () => setCurrentPage((page) => (page + 1 < totalPages ? page + 1 : page)),
    [totalPages],
  )

  const previousPage = React.useCallback(
    () => setCurrentPage((page) => (page > 0 ? page - 1 : page)),
    [],
  )

  /** A page number is meaningless against a different page size, so reset to 0. */
  const setPageSize = React.useCallback((size: number) => {
    setPageSizeState(size)
    setCurrentPage(0)
  }, [])

  return {
    formulas,
    loading,
    error,
    totalElements,
    totalPages,
    currentPage,
    pageSize,
    refetch,
    nextPage,
    previousPage,
    setPageSize,
  }
}
