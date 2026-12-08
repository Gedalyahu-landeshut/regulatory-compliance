// src/domains/formulation/features/formulas/pages/formulas-dashboard-page.tsx
"use client"

import * as React from "react"
import { useRouter } from "next/navigation"
import { Plus } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { CreateFormulaDialog } from "../components/create-formula-dialog"
import { FormulasFilters } from "../components/formulas-filters"
import { FormulasTable } from "../components/formulas-table"
import { useFormulasList } from "../hooks/use-formulas-list"
import { formulaHref } from "../lib/formula-routes"
import type { FormulaColumnContext } from "../lib/formulas-columns"
import type { Formula } from "../types"

/**
 * Formulas list page.
 *
 * Pure orchestration: the hook owns the searched page plus the filter, sort and
 * pagination state that produced it, so the page holds no row data and derives
 * nothing from it. Sorting and paging are server-side — there is no local sort
 * comparator or `.slice()` here.
 */
export function FormulasDashboardPage() {
  const router = useRouter()
  const list = useFormulasList()
  const [createOpen, setCreateOpen] = React.useState(false)

  const columnContext = React.useMemo<FormulaColumnContext>(
    () => ({
      variantsById: list.variantsById,
      projectsById: list.projectsById,
      sitesById: list.sitesById,
      teamMembersById: list.teamMembersById,
      statuses: list.statuses,
    }),
    [
      list.variantsById,
      list.projectsById,
      list.sitesById,
      list.teamMembersById,
      list.statuses,
    ],
  )

  const handleRowClick = React.useCallback(
    (formula: Formula) => router.push(formulaHref(formula.id)),
    [router],
  )

  return (
    <div className="flex flex-1 flex-col bg-slate-50">
      <div className="flex items-center justify-between gap-2 border-b border-slate-200 bg-white px-7 py-4">
        <h1 className="text-xl font-bold tracking-tight text-slate-900">Formulas</h1>
        <Button size="sm" onClick={() => setCreateOpen(true)} className="gap-1.5">
          <Plus className="h-3.5 w-3.5" /> Create
        </Button>
      </div>

      <FormulasFilters
        filters={list.filters}
        onChange={list.setFilters}
        onReset={list.resetFilters}
        variants={list.variants}
        projects={list.projects}
        brands={list.brands}
        sites={list.sites}
        teamMembers={list.teamMembers}
        statuses={list.statuses}
        totalLabel={
          list.loading
            ? "Loading…"
            : `${list.totalElements} formula${list.totalElements === 1 ? "" : "s"}`
        }
      />

      <div className="flex min-h-0 flex-1 flex-col bg-white p-4">
        {list.error ? (
          <div className="p-8 text-sm text-red-600">
            Couldn&apos;t load formulas: {list.error.message}
          </div>
        ) : (
          <FormulasTable
            formulas={list.formulas}
            loading={list.loading}
            sorting={list.sorting}
            onSortingChange={list.setSorting}
            onRowClick={handleRowClick}
            variantsById={columnContext.variantsById}
            projectsById={columnContext.projectsById}
            sitesById={columnContext.sitesById}
            teamMembersById={columnContext.teamMembersById}
            statuses={columnContext.statuses}
            currentPage={list.currentPage}
            totalPages={list.totalPages}
            pageSize={list.pageSize}
            totalElements={list.totalElements}
            onNextPage={list.nextPage}
            onPreviousPage={list.previousPage}
            onPageSizeChange={list.setPageSize}
          />
        )}
      </div>

      <CreateFormulaDialog
        open={createOpen}
        onOpenChange={setCreateOpen}
        variants={list.variants}
        projects={list.projects}
        sites={list.sites}
        teamMembers={list.teamMembers}
        statuses={list.statuses}
        defaultFormulatorId={list.currentFormulatorId}
        onVariantCreated={list.addVariant}
        onCreate={list.create}
      />
    </div>
  )
}
