"use client"

import * as React from "react"
import { ColumnDef } from "@tanstack/react-table"
import { SimpleDataTable, ResponsiveColumn } from "@/shared/components"
import type { BrandSummaryResponse } from "../types"

interface BrandDataTableProps {
  columns: ColumnDef<BrandSummaryResponse>[]
  data: BrandSummaryResponse[]
  onRowClick?: (row: BrandSummaryResponse) => void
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
 * Responsive column configuration for Brand table.
 * Columns are hidden progressively as the viewport shrinks.
 */
const BRAND_RESPONSIVE_COLUMNS: ResponsiveColumn[] = [
  { id: "brandType", breakpoint: 900 },
  { id: "modifiedDate", breakpoint: 1200 },
]

export function BrandDataTable({
  columns,
  data,
  onRowClick,
  loading = false,
  currentPage,
  totalPages,
  pageSize,
  totalElements,
  onNextPage,
  onPreviousPage,
  onPageSizeChange,
}: BrandDataTableProps) {
  return (
    <SimpleDataTable
      columns={columns}
      data={data}
      onRowClick={onRowClick}
      responsiveColumns={BRAND_RESPONSIVE_COLUMNS}
      loading={loading}
      emptyMessage="No brands found."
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
