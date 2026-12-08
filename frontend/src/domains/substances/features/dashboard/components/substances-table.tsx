"use client"

import * as React from "react"
import {
  ColumnDef,
  ColumnFiltersState,
  VisibilityState,
} from "@tanstack/react-table"
import { SimpleDataTable, ResponsiveColumn } from "@/shared/components"

interface DataTableProps<TData, TValue> {
  columns: ColumnDef<TData, TValue>[]
  data: TData[]
  columnFilters?: ColumnFiltersState
  columnVisibility?: VisibilityState
  onColumnVisibilityChange?: (updater: any) => void
  loading?: boolean
  onRowDoubleClick?: (row: TData) => void
  // Server-side pagination props
  currentPage?: number
  totalPages?: number
  pageSize?: number
  totalElements?: number
  onPreviousPage?: () => void
  onNextPage?: () => void
  onPageSizeChange?: (size: number) => void
}

/**
 * Responsive column configuration for Substances table
 * EU INCI, US INCI, and CAS/EINECS are always visible (most important)
 * Progressive hiding: modifiedDate → functions → class → families
 */
const SUBSTANCES_RESPONSIVE_COLUMNS: ResponsiveColumn[] = [
  { id: "families", breakpoint: 900 },        // Hide below 900px
  { id: "class", breakpoint: 1000 },          // Hide below 1000px
  { id: "functions", breakpoint: 1200 },      // Hide below 1200px
  { id: "modifiedDate", breakpoint: 1400 },   // Hide below 1400px
]

export function SubstancesTable<TData, TValue>({
  columns,
  data,
  columnFilters = [],
  columnVisibility,
  onColumnVisibilityChange,
  loading = false,
  onRowDoubleClick,
  currentPage,
  totalPages,
  pageSize,
  totalElements,
  onPreviousPage,
  onNextPage,
  onPageSizeChange,
}: DataTableProps<TData, TValue>) {
  return (
    <SimpleDataTable
      columns={columns}
      data={data}
      columnFilters={columnFilters}
      columnVisibility={columnVisibility}
      onColumnVisibilityChange={onColumnVisibilityChange}
      responsiveColumns={SUBSTANCES_RESPONSIVE_COLUMNS}
      loading={loading}
      emptyMessage="No results."
      onRowDoubleClick={onRowDoubleClick}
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
