// src/domains/formulation/features/variants/hooks/use-variants-list.ts
"use client"

import * as React from "react"
import { toast } from "sonner"
import { getProjectById, listBrands, listProductTypes, searchProjects } from
  "@/domains/formulation/features/projects/api/projects"
import { EMPTY_PROJECT_FILTERS } from "@/domains/formulation/features/projects/types"
import type { Brand, ProductType, Project, ProjectSummary } from
  "@/domains/formulation/features/projects/types"
import { listFormulaStatuses } from "@/domains/formulation/features/formulas/api/formulas"
import type { FormulaStatusRef } from "@/domains/formulation/features/formulas/types"
import { listVariants, createVariant, deleteVariant, updateVariant as updateVariantApi } from "../api/variants"
import { filterVariants } from "../lib/variant-filters"
import { EMPTY_VARIANT_FILTERS } from "../types"
import type { CreateVariantInput, UpdateVariantInput, Variant, VariantFilters } from "../types"

export interface UseVariantsListOptions {
  /** When provided, the hook filters to the given project at load time and
   *  exposes a `lockedProjectId` for the create dialog. */
  projectId?: string
}

export function useVariantsList(opts: UseVariantsListOptions = {}) {
  const [all, setAll] = React.useState<Variant[]>([])
  // Lightweight project catalog (id/code/name — all `ProjectSummary` carries)
  // for the create-dialog and filter-bar project comboboxes, which must
  // offer every project (including ones with zero variants yet), not just
  // projects already referenced by a loaded variant.
  const [projectSummaries, setProjectSummaries] = React.useState<ProjectSummary[]>([])
  // Full Project objects, keyed by id, for only the projects referenced by
  // the loaded variants — used to join brand/team/product-type onto table
  // columns and the detail header. There is no bulk `GET /v1/projects` (the
  // real list endpoint returns the thinner `ProjectSummary` — no `team`/
  // `formulationProductTypeId`/`rinseStatusName` — see projects/types), so
  // this resolves full projects per-id via `getProjectById` instead of
  // inventing a new backend endpoint. Bounded by the number of *distinct*
  // projects with variants, not the whole project catalog.
  const [projectsById, setProjectsById] = React.useState<Map<string, Project>>(new Map())
  const [brands, setBrands] = React.useState<Brand[]>([])
  const [productTypes, setProductTypes] = React.useState<ProductType[]>([])
  // No team-member catalog: its only consumer was the filter bar's formulator
  // combobox, deleted with the hard-stubbed `Variant.formulatorId` it filtered
  // on (MP-693). `listTeamMembers()` is no longer fetched on list mount.
  // Admin-managed formula-status reference rows (MP-693): the Latest-formula
  // pill resolves its label and colour against them.
  const [statuses, setStatuses] = React.useState<FormulaStatusRef[]>([])
  const [filters, setFilters] = React.useState<VariantFilters>(
    opts.projectId
      ? { ...EMPTY_VARIANT_FILTERS, projectId: opts.projectId }
      : EMPTY_VARIANT_FILTERS,
  )
  const [loading, setLoading] = React.useState(true)
  const [error, setError] = React.useState<Error | null>(null)

  React.useEffect(() => {
    let cancelled = false
    setLoading(true)
    Promise.all([
      listVariants(),
      searchProjects(EMPTY_PROJECT_FILTERS, 0, 500),
      listBrands(),
      listProductTypes(),
      // Decorative (pill label + colour): an empty list degrades to the
      // neutral raw-code pill (AC16), while a rejection would blank a loaded
      // list. Never in the all-or-nothing set.
      listFormulaStatuses().catch(() => []),
    ])
      .then(async ([v, projectSearch, b, pt, st]) => {
        if (cancelled) return
        const uniqueProjectIds = [...new Set(v.map((variant) => variant.projectId))]
        const projectResults = await Promise.all(uniqueProjectIds.map((id) => getProjectById(id)))
        if (cancelled) return
        const projectMap = new Map<string, Project>()
        projectResults.forEach((p, idx) => { if (p) projectMap.set(uniqueProjectIds[idx], p) })
        setAll(v)
        setProjectSummaries(projectSearch.items)
        setProjectsById(projectMap)
        setBrands(b); setProductTypes(pt); setStatuses(st)
        setError(null)
      })
      .catch((e: unknown) => { if (!cancelled) setError(e instanceof Error ? e : new Error("Load failed")) })
      .finally(() => { if (!cancelled) setLoading(false) })
    return () => { cancelled = true }
  }, [])

  const variants = React.useMemo(
    () => filterVariants(all, projectsById, filters),
    [all, projectsById, filters],
  )

  const resetFilters = React.useCallback(
    () => setFilters(opts.projectId
      ? { ...EMPTY_VARIANT_FILTERS, projectId: opts.projectId }
      : EMPTY_VARIANT_FILTERS),
    [opts.projectId],
  )

  const create = React.useCallback(async (input: CreateVariantInput) => {
    const created = await createVariant(input)
    setAll((prev) => [created, ...prev])
    toast.success(`Variant ${created.code} created`)
    return created
  }, [])

  const remove = React.useCallback(async (id: string) => {
    // apiClient's interceptor already toasts on a real error (ApiError); this
    // catch only removes the local row on success and rethrows otherwise so
    // the caller (dialog) knows the delete failed. No manual toast here.
    await deleteVariant(id)
    setAll((prev) => prev.filter((v) => v.id !== id))
    toast.success("Variant deleted")
  }, [])

  const update = React.useCallback(async (id: string, input: UpdateVariantInput) => {
    const updated = await updateVariantApi(id, input)
    if (updated) {
      setAll((prev) => prev.map((v) => (v.id === id ? updated : v)))
      toast.success(`Variant ${updated.code} updated`)
    }
    return updated
  }, [])

  return {
    // data
    variants, allVariants: all,
    // `projects` is the lightweight ProjectSummary catalog (every project,
    // for comboboxes); `projectsById` is the full-Project join map, scoped
    // to projects that actually have a loaded variant (see comments above).
    projects: projectSummaries, projectsById, brands, productTypes, statuses,
    // meta
    total: variants.length, loading, error,
    // filter state
    filters, setFilters, resetFilters,
    lockedProjectId: opts.projectId ?? null,
    // mutations
    create, update, remove,
  }
}
