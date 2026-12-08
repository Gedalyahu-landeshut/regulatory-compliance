// src/domains/formulation/features/formulas/components/formulas-table.tsx
"use client"

import * as React from "react"
import type { SortingState } from "@tanstack/react-table"
import { SimpleDataTable } from "@/shared/components"
import { buildFormulaColumns } from "../lib/formulas-columns"
import type { FormulaColumnContext } from "../lib/formulas-columns"
import type { Formula } from "../types"

interface FormulasTableProps extends FormulaColumnContext {
  formulas: Formula[]
  loading: boolean
  sorting: SortingState
  onSortingChange: (updater: React.SetStateAction<SortingState>) => void
  onRowClick: (formula: Formula) => void
  currentPage: number
  totalPages: number
  pageSize: number
  totalElements: number
  onNextPage: () => void
  onPreviousPage: () => void
  onPageSizeChange: (size: number) => void
}

export function FormulasTable({
  formulas, loading, sorting, onSortingChange, onRowClick,
  variantsById, projectsById, sitesById, teamMembersById, statuses,
  currentPage, totalPages, pageSize, totalElements,
  onNextPage, onPreviousPage, onPageSizeChange,
}: FormulasTableProps) {
  const columns = React.useMemo(
    () =>
      buildFormulaColumns({
        variantsById, projectsById, sitesById, teamMembersById, statuses,
      }),
    [variantsById, projectsById, sitesById, teamMembersById, statuses],
  )

  return (
    <SimpleDataTable
      columns={columns}
      data={formulas}
      loading={loading}
      onRowClick={onRowClick}
      sorting={sorting}
      onSortingChange={onSortingChange}
      emptyMessage="No formulas found."
      currentPage={currentPage}
      totalPages={totalPages}
      pageSize={pageSize}
      totalElements={totalElements}
      onNextPage={onNextPage}
      onPreviousPage={onPreviousPage}
      onPageSizeChange={onPageSizeChange}
      responsiveColumns={[
        { id: "externalCode", breakpoint: 1280 },
        { id: "brand", breakpoint: 1220 },
        { id: "project", breakpoint: 1150 },
        { id: "site", breakpoint: 1050 },
        { id: "formulator", breakpoint: 980 },
      ]}
    />
  )
}
