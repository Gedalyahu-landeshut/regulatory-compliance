"use client"

/**
 * useAllGroups — the All groups catalog's list (MP-701, AC-E4 … AC-E6)
 *
 * Every group the system holds, **active and inactive, with members or none**, one page at a time.
 * This is the consultation/edit view, deliberately separate from the join-candidate list:
 *
 *  - `useCompatibleGroups` answers *"which groups may this raw material join"* — identical
 *    composition, active, not already holding it. AC4 governs that list alone, and it stays
 *    untouched by this one.
 *  - `useAllGroups` answers *"which groups exist"*. It takes no raw material id and no
 *    eligibility, because the catalog does not depend on the material being viewed, and it applies
 *    no filter of its own — the only narrowing is the user's own search.
 *
 * Widening `useCompatibleGroups` instead would have put both answers behind one filter chain, which
 * is exactly how an inactive or incompatible group would eventually leak into the assign dialog.
 *
 * **Paging is server-side (AC-E6)**, as it is everywhere else in this application: the hook holds
 * `currentPage` and `pageSize`, the data layer answers one page plus the totals, and nothing is
 * sliced in the browser. Two consequences worth stating, because both have been got wrong before:
 *
 *  - **the first page is fetched on mount even while the catalog section is collapsed** (AC-E5): the
 *    section's title counts `totalElements`, so the count is not available until a page has been
 *    read. The section is closed when the tab opens, and it still has to say "All groups (12)".
 *  - **a new search term returns to page 0.** Page 3 of the previous term describes nothing in the
 *    new result set; keeping the offset is how a user searching from page 3 lands on an empty
 *    table. The reset is tied to **the term a request is issued with**, not to the keystroke: the
 *    `setSearch` wrapper clears the offset as well, but the read is keyed on `debouncedSearch`, so
 *    the wrapper alone leaves a 300 ms window in which the new term can still be paired with the
 *    old term's offset (see `lastIssuedSearch`). The correction is made **during render**, not in
 *    an effect — an effect would let one request out with the stale offset first, and deriving
 *    state in an effect is also how this repo gets stale values and render loops.
 *
 * Everything else is the sibling's contract on purpose — the same 300 ms debounce, the same
 * monotonic request guard, and the same **one surface per failure** rule: a failed load is stored
 * and rendered inline by `all-groups-card.tsx` as an `ErrorState` with a retry, ahead of its empty
 * branch (a failed load is also `[]`, and "no groups yet" would be a positive claim about data that
 * never arrived). Nothing here toasts, and `listAllGroups` passes `suppressToast: true` so the
 * interceptor does not add a second surface to the same failure.
 */

import { useCallback, useEffect, useRef, useState } from "react"

import { listAllGroups } from "@/domains/raw-materials/api/multisourcing-groups"
import { ALL_GROUPS_DEFAULT_PAGE_SIZE } from "@/domains/raw-materials/lib/multisourcing-catalog"
import { toError } from "@/domains/raw-materials/lib/multisourcing-rule-error"
import type { MultisourcingGroupCatalogEntry } from "@/domains/raw-materials/types/multisourcing"

const SEARCH_DEBOUNCE_MS = 300

export interface UseAllGroupsReturn {
  /** One page of rows, in the data layer's order (Group Code ascending, case-insensitive). */
  groups: MultisourcingGroupCatalogEntry[]
  loading: boolean
  error: Error | null
  search: string
  /** Sets the search term **and** returns to page 0 — see the module comment. */
  setSearch: (value: string) => void
  /** 0-indexed, as the shared pagination control expects. */
  currentPage: number
  pageSize: number
  totalPages: number
  /**
   * Every group matching the current search, across all pages. This — never `groups.length` — is
   * what the catalog section's title counts (AC-E5).
   */
  totalElements: number
  nextPage: () => void
  previousPage: () => void
  setPageSize: (size: number) => void
  refetch: () => Promise<void>
}

/**
 * @param enabled - defaults to `true`. `multisourcing-container.tsx` passes `false` for an unsaved
 *                  raw material (`/raw-materials/new`), where the catalog section is not rendered
 *                  either, so nothing is requested for a page that shows no catalog.
 */
export function useAllGroups(enabled: boolean = true): UseAllGroupsReturn {
  const [groups, setGroups] = useState<MultisourcingGroupCatalogEntry[]>([])
  const [loading, setLoading] = useState(enabled)
  const [error, setError] = useState<Error | null>(null)
  const [search, setSearchTerm] = useState("")
  const [debouncedSearch, setDebouncedSearch] = useState("")
  const [currentPage, setCurrentPage] = useState(0)
  const [pageSize, setPageSizeState] = useState(ALL_GROUPS_DEFAULT_PAGE_SIZE)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)

  /**
   * Monotonic request id — only the newest request may write state, so a slow earlier response can
   * never overwrite a newer one. A page change landing on top of a debounced search read is two
   * requests in flight, which is exactly what this guard orders.
   */
  const requestSeq = useRef(0)

  // Synchronising a value with a timer is what an effect is for; the cleanup makes it Strict-Mode
  // safe. An **emptied** box takes effect immediately rather than 300 ms later: the debounce exists
  // to spare the server a request per keystroke, and a cleared term is not a keystroke.
  useEffect(() => {
    if (search === "") {
      setDebouncedSearch("")
      return
    }
    const timeout = setTimeout(() => setDebouncedSearch(search), SEARCH_DEBOUNCE_MS)
    return () => clearTimeout(timeout)
  }, [search])

  /**
   * The search term the newest request was actually **issued** with — the only reliable witness of
   * which term the current offset belongs to.
   *
   * `setSearch` below clears the offset on the keystroke, but `fetchGroups` keys on
   * `debouncedSearch` 300 ms later, and `nextPage` clamps against a `totalPages` that still
   * describes the previous term for that whole window. Without this ref the sequence "type a
   * narrower term, click Next inside 300 ms" issues `{ search: <new term>, page: 1 }`, which
   * the server answers — correctly, as any Spring `Pageable` does — with empty `content` and the real
   * totals: an empty table under a non-zero count, beside a "Page 2 of 1" bar, recoverable only
   * with Previous. AC4/AC-E6 requires a search to filter the whole list **and** return to the first
   * page, so the reset below keys on the term, which no keystroke/click interleaving can outrun.
   */
  const lastIssuedSearch = useRef("")

  // Adjusted during render rather than in an effect: React re-renders before committing, so the
  // read below is issued once and already on page 0. An effect would run after the commit, letting
  // a request out with the stale offset first — the exact pairing this prevents. The same
  // render-phase pattern guards the identity card's abandoned edit session.
  if (lastIssuedSearch.current !== debouncedSearch && currentPage !== 0) {
    setCurrentPage(0)
  }

  /**
   * A new term re-queries the whole catalog, so the offset goes with it here too. Both updates are
   * batched into one render; the only request this can add is one page-0 read of the *previous*
   * term, and only for a user who was past page 0 when they started typing — which the debounced
   * read supersedes a moment later, under the monotonic guard.
   */
  const setSearch = useCallback((value: string) => {
    setSearchTerm(value)
    setCurrentPage(0)
  }, [])

  const fetchGroups = useCallback(async () => {
    // Recorded before the await, so the render-phase reset above sees the term of the request that
    // is actually in flight.
    lastIssuedSearch.current = debouncedSearch
    const requestId = (requestSeq.current += 1)
    setLoading(true)
    setError(null)
    try {
      const response = await listAllGroups({
        search: debouncedSearch,
        page: currentPage,
        size: pageSize,
      })
      if (requestId !== requestSeq.current) return
      setGroups(response.content)
      setTotalPages(response.page.totalPages)
      setTotalElements(response.page.totalElements)
    } catch (err) {
      if (requestId !== requestSeq.current) return
      // `toError`, not `err instanceof Error`: the shared client rejects with a plain object, so an
      // instanceof test would discard the server's message on every HTTP failure.
      setError(toError(err, "Failed to load Multisourcing groups"))
    } finally {
      if (requestId === requestSeq.current) setLoading(false)
    }
  }, [debouncedSearch, currentPage, pageSize])

  useEffect(() => {
    if (!enabled) {
      // Bumping the sequence discards whatever was in flight; `error` and `loading` are cleared too
      // so a disabled catalog cannot be re-enabled onto a stale failure.
      requestSeq.current += 1
      setGroups([])
      setError(null)
      setLoading(false)
      setTotalPages(0)
      setTotalElements(0)
      return
    }
    fetchGroups()
  }, [enabled, fetchGroups])

  // Clamped against `totalPages` rather than trusted: the buttons the control renders are already
  // disabled at both ends, but a page beyond the last one would answer an empty table (the data
  // server answers an out-of-range page with empty content and the real totals, not the last page).
  const nextPage = useCallback(() => {
    setCurrentPage((page) => (page + 1 < totalPages ? page + 1 : page))
  }, [totalPages])

  const previousPage = useCallback(() => {
    setCurrentPage((page) => Math.max(0, page - 1))
  }, [])

  /** A different page size re-cuts the list from the start, so the offset goes back to 0. */
  const setPageSize = useCallback((size: number) => {
    setPageSizeState(size)
    setCurrentPage(0)
  }, [])

  return {
    groups,
    loading,
    error,
    search,
    setSearch,
    currentPage,
    pageSize,
    totalPages,
    totalElements,
    nextPage,
    previousPage,
    setPageSize,
    refetch: fetchGroups,
  }
}
