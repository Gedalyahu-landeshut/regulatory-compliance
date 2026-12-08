// src/domains/formulation/features/variants/components/variants-table.tsx
"use client"

import * as React from "react"
import { SortingState } from "@tanstack/react-table"
import { ExpandableDataTable, type ExpandableResponsiveColumn } from "@/shared/components"
import type { Project } from "@/domains/formulation/features/projects/types"
import type { FormulaStatusRef } from "@/domains/formulation/features/formulas/types"
import { buildVariantColumns } from "../lib/variants-columns"
import { VariantExpandedPanel } from "./variant-expanded-panel"
import type { Variant } from "../types"

interface Props {
  variants: Variant[]
  projectsById: Map<string, Project>
  /** Fetched status reference rows for the Latest-formula pill. */
  statuses: readonly FormulaStatusRef[]
  onEdit: (v: Variant) => void
  onDelete: (v: Variant) => void
  loading?: boolean
  // Sorting (controlled — the page sorts the full result set before slicing a page)
  sorting: SortingState
  onSortingChange: (updater: React.SetStateAction<SortingState>) => void
  // Client-side pagination
  currentPage: number
  totalPages: number
  pageSize: number
  totalElements: number
  onNextPage: () => void
  onPreviousPage: () => void
  onPageSizeChange: (size: number) => void
}

const RESPONSIVE_COLUMNS: ExpandableResponsiveColumn[] = [
  { id: "brand", breakpoint: 1100 },
  { id: "team", breakpoint: 900 },
]

export function VariantsTable({
  variants,
  projectsById,
  statuses,
  onEdit,
  onDelete,
  loading = false,
  sorting,
  onSortingChange,
  currentPage,
  totalPages,
  pageSize,
  totalElements,
  onNextPage,
  onPreviousPage,
  onPageSizeChange,
}: Props) {
  const columns = React.useMemo(
    () => buildVariantColumns({ projectsById, statuses, onEdit, onDelete }),
    [projectsById, statuses, onEdit, onDelete],
  )

  return (
    <ExpandableDataTable
      columns={columns}
      data={variants}
      loading={loading}
      emptyMessage="No variants match the current filters."
      responsiveColumns={RESPONSIVE_COLUMNS}
      sorting={sorting}
      onSortingChange={onSortingChange}
      getRowCanExpand={() => true}
      renderSubRow={(v) => <VariantExpandedPanel variant={v} statuses={statuses} />}
      currentPage={currentPage}
      totalPages={totalPages}
      pageSize={pageSize}
      totalElements={totalElements}
      onNextPage={onNextPage}
      onPreviousPage={onPreviousPage}
      onPageSizeChange={onPageSizeChange}
    />
  )
}
