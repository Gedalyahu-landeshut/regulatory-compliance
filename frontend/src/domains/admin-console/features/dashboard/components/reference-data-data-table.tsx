"use client"

import { SimpleDataTable } from "@/shared/components/simple-data-table"
import { ColumnDef } from "@tanstack/react-table"
import { ReferenceDataItem } from "../../../types"

interface ReferenceDataDataTableProps {
  columns: ColumnDef<ReferenceDataItem>[]
  data: ReferenceDataItem[]
  loading: boolean
  currentPage: number
  totalPages: number
  pageSize: number
  totalElements: number
  onPageChange: (page: number) => void
}

/**
 * Wrapper around SimpleDataTable for reference data
 */
export function ReferenceDataDataTable({
  columns,
  data,
  loading,
  currentPage,
  totalPages,
  pageSize,
  totalElements,
  onPageChange,
}: ReferenceDataDataTableProps) {
  const handlePreviousPage = () => {
    if (currentPage > 0) {
      onPageChange(currentPage - 1)
    }
  }

  const handleNextPage = () => {
    if (currentPage < totalPages - 1) {
      onPageChange(currentPage + 1)
    }
  }

  return (
    <SimpleDataTable
      columns={columns}
      data={data}
      loading={loading}
      currentPage={currentPage}
      totalPages={totalPages}
      pageSize={pageSize}
      totalElements={totalElements}
      onPreviousPage={handlePreviousPage}
      onNextPage={handleNextPage}
    />
  )
}
