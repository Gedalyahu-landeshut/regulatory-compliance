"use client"

import * as React from "react"
import { useRouter } from "next/navigation"
import {
  SortingState,
  VisibilityState,
} from "@tanstack/react-table"

import type { Impurity } from "../../../types"
import { createImpuritiesColumns } from "./impurities-columns"
import { SimpleDataTable, ResponsiveColumn } from "@/shared/components"

interface ImpuritiesTableProps {
  impurities: Impurity[]
  searchTerm?: string
  onRowClick?: (impurity: Impurity) => void
  onDeleteClick?: (impurity: Impurity) => void
  onSortChange?: (sort: { field: string; direction: "asc" | "desc" } | undefined) => void
  loading?: boolean
  // Server-side pagination props
  totalElements?: number
  currentPage?: number
  totalPages?: number
  pageSize?: number
  onPreviousPage?: () => void
  onNextPage?: () => void
  onPageSizeChange?: (size: number) => void
  // Column visibility props
  columnVisibility?: VisibilityState
  onColumnVisibilityChange?: (updater: any) => void
}

/**
 * Responsive column configuration for Impurities table
 * Progressive hiding: modifiedDate → comment → restrictionLists → casNumbers
 */
const IMPURITIES_RESPONSIVE_COLUMNS: ResponsiveColumn[] = [
  { id: "casNumbers", breakpoint: 620 },
  { id: "restrictionLists", breakpoint: 870 },
  { id: "comment", breakpoint: 1170 },
  { id: "modifiedDate", breakpoint: 1350 },
]

export function ImpuritiesTable({
  impurities,
  searchTerm = "",
  onRowClick,
  onDeleteClick,
  onSortChange,
  loading = false,
  totalElements = 0,
  currentPage = 0,
  totalPages = 0,
  pageSize = 20,
  onPreviousPage,
  onNextPage,
  onPageSizeChange,
  columnVisibility,
  onColumnVisibilityChange,
}: ImpuritiesTableProps) {
  const router = useRouter()
  const [sorting, setSorting] = React.useState<SortingState>([])

  const handleRowClick = React.useCallback(
    (impurity: Impurity) => {
      if (onRowClick) {
        onRowClick(impurity)
      } else {
        router.push(`/impurities/${impurity.id}`)
      }
    },
    [onRowClick, router]
  )

  const handleDelete = React.useCallback(
    (impurity: Impurity) => {
      if (onDeleteClick) {
        onDeleteClick(impurity)
      }
    },
    [onDeleteClick]
  )

  const handleSortingChange = React.useCallback(
    (updater: any) => {
      const newSorting =
        typeof updater === "function" ? updater(sorting) : updater
      setSorting(newSorting)

      // Notify parent of sort change
      if (onSortChange && newSorting.length > 0) {
        onSortChange({
          field: newSorting[0].id,
          direction: newSorting[0].desc ? "desc" : "asc",
        })
      } else if (onSortChange) {
        onSortChange(undefined)
      }
    },
    [sorting, onSortChange]
  )

  // Define columns using shared helper
  const columns = React.useMemo(
    () =>
      createImpuritiesColumns({
        onView: handleRowClick,
        onDelete: handleDelete,
        searchTerm,
      }),
    [handleRowClick, handleDelete, searchTerm]
  )

  return (
    <SimpleDataTable
      columns={columns}
      data={impurities}
      onRowClick={handleRowClick}
      sorting={sorting}
      onSortingChange={handleSortingChange}
      columnVisibility={columnVisibility}
      onColumnVisibilityChange={onColumnVisibilityChange}
      responsiveColumns={IMPURITIES_RESPONSIVE_COLUMNS}
      loading={loading}
      emptyMessage="No impurities found. Click &quot;Create New Impurity&quot; to add one."
      currentPage={currentPage}
      totalPages={totalPages}
      pageSize={pageSize}
      totalElements={totalElements}
      onPreviousPage={onPreviousPage}
      onNextPage={onNextPage}
      onPageSizeChange={onPageSizeChange}
    />
  )
}
