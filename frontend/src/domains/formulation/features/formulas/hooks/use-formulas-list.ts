// src/domains/formulation/features/formulas/hooks/use-formulas-list.ts
"use client"

import * as React from "react"
import { useSession } from "next-auth/react"
import type { SortingState } from "@tanstack/react-table"
import { toast } from "sonner"
import { listBrands, listTeamMembers, searchProjects } from
  "@/domains/formulation/features/projects/api/projects"
import { EMPTY_PROJECT_FILTERS } from "@/domains/formulation/features/projects/types"
import type { Brand, ProjectSummary, TeamMember } from
  "@/domains/formulation/features/projects/types"
import { listVariants } from "@/domains/formulation/features/variants/api/variants"
import type { Variant } from "@/domains/formulation/features/variants/types"
import {
  createFormula,
  listFormulaStatuses,
  listIndustrialSites,
  searchFormulas,
} from "../api/formulas"
import { resolveCurrentFormulatorId } from "../lib/current-formulator"
import { EMPTY_FORMULA_FILTERS } from "../types"
import type {
  CreateFormulaInput,
  CreateFormulaResult,
  Formula,
  FormulaFilters,
  FormulaStatusRef,
  IndustrialSite,
} from "../types"

const DEFAULT_PAGE_SIZE = 20

/** The endpoint's own default ordering, used until the user sorts a column. */
const DEFAULT_SORT = "createdDate,DESC"

/**
 * Translates the table's `SortingState` into the `sort` request param.
 *
 * The server's sort vocabulary IS the table's column ids (`code`, `variant`,
 * `status`, …) — `FormulaSortKey` maps each one to its entity path server-side,
 * so no column accessor knowledge lives on the client, and an id the server does
 * not recognise degrades to the default ordering rather than failing.
 */
function toSortParam(sorting: SortingState): string {
  if (sorting.length === 0) return DEFAULT_SORT
  const { id, desc } = sorting[0]
  return `${id},${desc ? "DESC" : "ASC"}`
}

/**
 * Formulas list page hook (MP-682).
 *
 * Filtering, sorting and pagination all happen SERVER-SIDE: `filters`, `page`,
 * `pageSize` and `sort` are pushed into `GET /v1/formulas/search`, and `formulas`
 * is one page of results — never a whole table the browser then narrows. The
 * reference catalogs (variants, projects, brands, sites, team members, statuses)
 * are still loaded once on mount, because the filter dropdowns and the create
 * dialog need the full option lists.
 */
export function useFormulasList() {
  const { data: session } = useSession()
  const [formulas, setFormulas] = React.useState<Formula[]>([])
  const [totalElements, setTotalElements] = React.useState(0)
  const [totalPages, setTotalPages] = React.useState(0)
  const [variants, setVariants] = React.useState<Variant[]>([])
  const [projects, setProjects] = React.useState<ProjectSummary[]>([])
  const [brands, setBrands] = React.useState<Brand[]>([])
  const [sites, setSites] = React.useState<IndustrialSite[]>([])
  const [teamMembers, setTeamMembers] = React.useState<TeamMember[]>([])
  const [statuses, setStatuses] = React.useState<FormulaStatusRef[]>([])
  const [filters, setFilters] = React.useState<FormulaFilters>(EMPTY_FORMULA_FILTERS)
  const [page, setPage] = React.useState(0)
  const [pageSize, setPageSize] = React.useState(DEFAULT_PAGE_SIZE)
  /**
   * The table's own sort state, held here rather than on the page so the `sort`
   * request param is DERIVED from it during render. Keeping both a
   * `SortingState` and a `sort` string would need an effect to hold them in
   * step, which is the derived-state-in-an-effect trap.
   */
  const [sorting, setSorting] = React.useState<SortingState>([])
  const [referenceLoading, setReferenceLoading] = React.useState(true)
  const [formulasLoading, setFormulasLoading] = React.useState(true)
  const [error, setError] = React.useState<Error | null>(null)

  // Reference catalogs: loaded once, independent of the searched page.
  React.useEffect(() => {
    let cancelled = false
    setReferenceLoading(true)
    Promise.all([
      listVariants(),
      searchProjects(EMPTY_PROJECT_FILTERS, 0, 500),
      listBrands(),
      listTeamMembers(),
      listIndustrialSites(),
      listFormulaStatuses(),
    ])
      .then(([v, projectSearch, b, tm, s, st]) => {
        if (cancelled) return
        setVariants(v)
        setProjects(projectSearch.items)
        setBrands(b)
        setTeamMembers(tm)
        setSites(s)
        setStatuses(st)
        setError(null)
      })
      .catch((e: unknown) => {
        if (!cancelled) setError(e instanceof Error ? e : new Error("Load failed"))
      })
      .finally(() => {
        if (!cancelled) setReferenceLoading(false)
      })
    return () => { cancelled = true }
  }, [])

  /**
   * The free-text term is debounced so typing does not fire a request per
   * keystroke; every other filter applies immediately. Same 300ms idiom as
   * `projects/hooks/use-projects-list.ts`.
   */
  const [debouncedSearch, setDebouncedSearch] = React.useState(filters.search)
  React.useEffect(() => {
    const handle = setTimeout(() => setDebouncedSearch(filters.search), 300)
    return () => clearTimeout(handle)
  }, [filters.search])

  const effectiveFilters = React.useMemo(
    () => ({ ...filters, search: debouncedSearch }),
    [filters, debouncedSearch],
  )

  const sort = React.useMemo(() => toSortParam(sorting), [sorting])

  /** Bumped by a mutation to re-pull the current page without touching filters. */
  const [nonce, setNonce] = React.useState(0)

  React.useEffect(() => {
    let cancelled = false
    setFormulasLoading(true)
    searchFormulas(effectiveFilters, page, pageSize, sort)
      .then((result) => {
        if (cancelled) return
        setFormulas(result.items)
        setTotalElements(result.totalElements)
        setTotalPages(result.totalPages)
        setError(null)
      })
      .catch((e: unknown) => {
        if (!cancelled) setError(e instanceof Error ? e : new Error("Load failed"))
      })
      .finally(() => {
        if (!cancelled) setFormulasLoading(false)
      })
    return () => { cancelled = true }
  }, [effectiveFilters, page, pageSize, sort, nonce])

  const refetch = React.useCallback(() => setNonce((n) => n + 1), [])

  /** The connected user as a `TeamMember.id`, pre-filling the Formulator field (§2.1). */
  const currentFormulatorId = React.useMemo(
    () => resolveCurrentFormulatorId(session?.user?.preferredUsername, teamMembers),
    [session?.user?.preferredUsername, teamMembers],
  )

  /**
   * Filter setter that returns to the first page and also drops a variant
   * selection the newly-picked project does not contain. Without the latter a
   * stale `variantId` narrows the list to zero rows with no visible cause, since
   * both criteria stay applied server-side.
   */
  const applyFilters = React.useCallback(
    (next: FormulaFilters) => {
      setPage(0)
      if (next.projectId && next.variantId) {
        const variant = variants.find((v) => v.id === next.variantId)
        if (variant && variant.projectId !== next.projectId) {
          setFilters({ ...next, variantId: null })
          return
        }
      }
      setFilters(next)
    },
    [variants],
  )

  const resetFilters = React.useCallback(() => {
    setPage(0)
    setFilters(EMPTY_FORMULA_FILTERS)
  }, [])

  /**
   * Sort handler for the table. Takes TanStack's updater shape (a value or a
   * function of the previous state) and returns to the first page, since a
   * re-sorted result set makes the current page number meaningless.
   */
  const changeSorting = React.useCallback((updater: React.SetStateAction<SortingState>) => {
    setPage(0)
    setSorting(updater)
  }, [])

  const changePageSize = React.useCallback((size: number) => {
    setPage(0)
    setPageSize(size)
  }, [])

  const nextPage = React.useCallback(() => setPage((p) => p + 1), [])
  const previousPage = React.useCallback(() => setPage((p) => Math.max(p - 1, 0)), [])

  /**
   * Creates a formula and REFETCHES the current page.
   *
   * There is deliberately no optimistic local prepend: the list is one
   * server-filtered, server-sorted page now, so a created formula may well not
   * belong on it (a filter it fails, a sort that places it elsewhere, or simply a
   * later page), and `totalElements` / `totalPages` would go stale either way.
   *
   * A duplicate code is returned, not toasted, so the dialog can render it on the
   * `code` field.
   */
  const create = React.useCallback(
    async (input: CreateFormulaInput): Promise<CreateFormulaResult> => {
      const result = await createFormula(input)
      if (result.outcome === "created") {
        refetch()
        toast.success(`Formula ${result.formula.code} created`)
      }
      return result
    },
    [refetch],
  )

  /**
   * Adds a Variant created inline from the formula creation modal (§3.4) to the
   * loaded catalog, so the modal's Variant dropdown and the filter bar can offer
   * it without a full reference reload. The formulas page itself is unaffected —
   * a brand-new Variant has no formulas yet.
   */
  const addVariant = React.useCallback((variant: Variant) => {
    setVariants((prev) => (prev.some((v) => v.id === variant.id) ? prev : [variant, ...prev]))
  }, [])

  const variantsById = React.useMemo(
    () => new Map(variants.map((v) => [v.id, v])),
    [variants],
  )
  const projectsById = React.useMemo(
    () => new Map(projects.map((p) => [p.id, p])),
    [projects],
  )
  const sitesById = React.useMemo(() => new Map(sites.map((s) => [s.id, s])), [sites])
  const teamMembersById = React.useMemo(
    () => new Map(teamMembers.map((m) => [m.id, m])),
    [teamMembers],
  )

  return {
    formulas,
    variants,
    variantsById,
    projects,
    projectsById,
    brands,
    sites,
    sitesById,
    teamMembers,
    teamMembersById,
    statuses,
    totalElements,
    totalPages,
    currentPage: page,
    pageSize,
    sorting,
    setSorting: changeSorting,
    setPageSize: changePageSize,
    nextPage,
    previousPage,
    // The table's rows come from the search; the filter dropdowns come from the
    // reference catalogs. Either still in flight means the page is not settled.
    loading: referenceLoading || formulasLoading,
    error,
    filters,
    setFilters: applyFilters,
    resetFilters,
    currentFormulatorId,
    create,
    addVariant,
    refetch,
  }
}
