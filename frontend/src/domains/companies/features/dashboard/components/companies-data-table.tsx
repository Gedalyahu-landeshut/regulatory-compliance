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
  currentPage?: number
  totalPages?: number
  pageSize?: number
  totalElements?: number
  onNextPage?: () => void
  onPreviousPage?: () => void
  onPageSizeChange?: (size: number) => void
}

/**
 * Responsive column configuration for Companies table
 * Columns are hidden progressively as the viewport shrinks
 */
const COMPANIES_RESPONSIVE_COLUMNS: ResponsiveColumn[] = [
  { id: "web", breakpoint: 800 },
  { id: "subsidiaryOfName", breakpoint: 900 },
  { id: "companyCode", breakpoint: 1000 },
  { id: "companyTypes", breakpoint: 1100 },
  { id: "modifiedDate", breakpoint: 1300 },
]

export function CompaniesDataTable<TData, TValue>({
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
      responsiveColumns={COMPANIES_RESPONSIVE_COLUMNS}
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
