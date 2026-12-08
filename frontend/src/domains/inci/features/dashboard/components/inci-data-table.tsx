"use client"

import * as React from "react"
import {
  ColumnDef,
  ColumnFiltersState,
  SortingState,
  VisibilityState,
} from "@tanstack/react-table"
import { SimpleDataTable, ResponsiveColumn } from "@/shared/components"

interface DataTableProps<TData, TValue> {
  columns: ColumnDef<TData, TValue>[]
  data: TData[]
  onRowClick?: (row: TData) => void
  columnFilters?: ColumnFiltersState
  globalFilter?: string
  sorting?: SortingState
  onSortingChange?: (updater: any) => void
  columnVisibility?: VisibilityState
  onColumnVisibilityChange?: (updater: any) => void
  loading?: boolean
  // Server-side pagination props
  currentPage?: number
  totalPages?: number
  pageSize?: number
  totalElements?: number
  onNextPage?: () => void
  onPreviousPage?: () => void
  onPageSizeChange?: (size: number) => void
}

/**
 * Responsive column configuration for INCI table
 * Progressive hiding: comment → modifiedDate → usInventorySource → euInventorySource → usMonograph → annexReference
 */
const INCI_RESPONSIVE_COLUMNS: ResponsiveColumn[] = [
  { id: "annexReference", breakpoint: 620 },
  { id: "usMonograph", breakpoint: 820 },
  { id: "euInventorySource", breakpoint: 1020 },
  { id: "usInventorySource", breakpoint: 1220 },
  { id: "comment", breakpoint: 1420 },
  { id: "modifiedDate", breakpoint: 1600 },
]

export function InciDataTable<TData, TValue>({
  columns,
  data,
  onRowClick,
  columnFilters = [],
  globalFilter = "",
  sorting,
  onSortingChange,
  columnVisibility,
  onColumnVisibilityChange,
  loading = false,
  currentPage,
  totalPages,
  pageSize,
  totalElements,
  onNextPage,
  onPreviousPage,
  onPageSizeChange,
}: DataTableProps<TData, TValue>) {
  return (
    <SimpleDataTable
      columns={columns}
      data={data}
      onRowClick={onRowClick}
      columnFilters={columnFilters}
      globalFilter={globalFilter}
      sorting={sorting}
      onSortingChange={onSortingChange}
      columnVisibility={columnVisibility}
      onColumnVisibilityChange={onColumnVisibilityChange}
      responsiveColumns={INCI_RESPONSIVE_COLUMNS}
      loading={loading}
      emptyMessage="No results found."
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
