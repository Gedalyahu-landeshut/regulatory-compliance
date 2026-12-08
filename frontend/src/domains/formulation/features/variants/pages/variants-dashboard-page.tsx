// src/domains/formulation/features/variants/pages/variants-dashboard-page.tsx
"use client"

import * as React from "react"
import { Plus, Search } from "lucide-react"
import { SortingState } from "@tanstack/react-table"
import { Button } from "@/shared/ui/button"
import { useVariantsList } from "../hooks/use-variants-list"
import { VariantsFilters } from "../components/variants-filters"
import { VariantsTable } from "../components/variants-table"
import { CreateVariantDialog } from "../components/create-variant-dialog"
import { EditVariantDialog } from "../components/edit-variant-dialog"
import { DeleteVariantDialog } from "../components/delete-variant-dialog"
import type { Variant } from "../types"
import type { Project } from "@/domains/formulation/features/projects/types"

/** Sort key resolver — mirrors the column factory's accessors so sorting is
 *  applied across the whole filtered set (not just the visible page). */
function sortValue(
  v: Variant,
  columnId: string,
  projectsById: Map<string, Project>,
): string | number {
  switch (columnId) {
    case "code": return v.code
    case "name": return v.name
    case "project": return projectsById.get(v.projectId)?.code ?? ""
    case "brand": return projectsById.get(v.projectId)?.brandName ?? ""
    case "team": return projectsById.get(v.projectId)?.team[0]?.displayName ?? ""
    case "totalFormulas": return v.totalFormulas
    case "updatedAt": return new Date(v.updatedAt).getTime()
    default: return ""
  }
}

export function VariantsDashboardPage() {
  const list = useVariantsList()
  const [createOpen, setCreateOpen] = React.useState(false)
  const [editing, setEditing] = React.useState<Variant | null>(null)
  const [deleting, setDeleting] = React.useState<Variant | null>(null)
  const [sorting, setSorting] = React.useState<SortingState>([])
  const [page, setPage] = React.useState(0)
  const [pageSize, setPageSize] = React.useState(20)

  // Sort the full filtered set, then paginate a slice from it.
  const sorted = React.useMemo(() => {
    if (sorting.length === 0) return list.variants
    const { id, desc } = sorting[0]
    return [...list.variants].sort((a, b) => {
      const av = sortValue(a, id, list.projectsById)
      const bv = sortValue(b, id, list.projectsById)
      if (av < bv) return desc ? 1 : -1
      if (av > bv) return desc ? -1 : 1
      return 0
    })
  }, [list.variants, list.projectsById, sorting])

  const totalElements = sorted.length
  const totalPages = Math.max(1, Math.ceil(totalElements / pageSize))
  const clampedPage = Math.min(page, totalPages - 1)
  const pageData = React.useMemo(
    () => sorted.slice(clampedPage * pageSize, clampedPage * pageSize + pageSize),
    [sorted, clampedPage, pageSize],
  )

  // Return to the first page whenever the filtered set changes.
  React.useEffect(() => { setPage(0) }, [list.filters])

  const onEdit = React.useCallback((v: Variant) => setEditing(v), [])
  const onDelete = React.useCallback((v: Variant) => setDeleting(v), [])

  return (
    <div className="flex flex-1 flex-col bg-slate-50">
      <div className="flex items-center justify-between gap-2 border-b border-slate-200 bg-white px-7 py-4">
        <h1 className="text-xl font-bold tracking-tight text-slate-900">Variants</h1>
        <div className="flex gap-2">
          <Button variant="outline" size="sm" disabled className="gap-1.5">
            <Search className="h-3.5 w-3.5" /> Search
          </Button>
          <Button size="sm" onClick={() => setCreateOpen(true)} className="gap-1.5">
            <Plus className="h-3.5 w-3.5" /> Create
          </Button>
        </div>
      </div>

      <VariantsFilters
        filters={list.filters}
        onChange={list.setFilters}
        onReset={list.resetFilters}
        projects={list.projects}
        brands={list.brands}
        productTypes={list.productTypes}
        totalLabel={list.loading ? "Loading…" : `${list.total} variant${list.total === 1 ? "" : "s"}`}
      />

      <div className="flex min-h-0 flex-1 flex-col bg-white p-4">
        {list.error ? (
          <div className="p-8 text-sm text-red-600">Couldn&apos;t load variants: {list.error.message}</div>
        ) : (
          <VariantsTable
            variants={pageData}
            projectsById={list.projectsById}
            statuses={list.statuses}
            onEdit={onEdit}
            onDelete={onDelete}
            loading={list.loading}
            sorting={sorting}
            onSortingChange={setSorting}
            currentPage={clampedPage}
            totalPages={totalPages}
            pageSize={pageSize}
            totalElements={totalElements}
            onNextPage={() => setPage((p) => Math.min(p + 1, totalPages - 1))}
            onPreviousPage={() => setPage((p) => Math.max(p - 1, 0))}
            onPageSizeChange={(s) => { setPageSize(s); setPage(0) }}
          />
        )}
      </div>

      <CreateVariantDialog
        open={createOpen}
        onOpenChange={setCreateOpen}
        projects={list.projects}
        existing={list.allVariants}
        onCreate={list.create}
        navigateOnSuccess
      />
      {editing ? (
        <EditVariantDialog
          open
          onOpenChange={(o) => { if (!o) setEditing(null) }}
          variant={editing}
          existing={list.allVariants}
          onSubmit={async (input) => { await list.update(editing.id, input) }}
        />
      ) : null}
      <DeleteVariantDialog
        open={deleting !== null}
        onOpenChange={(o) => { if (!o) setDeleting(null) }}
        variant={deleting}
        onConfirm={async (v) => { await list.remove(v.id) }}
      />
    </div>
  )
}
