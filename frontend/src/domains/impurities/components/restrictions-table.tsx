"use client"

import { useState, useMemo, useEffect } from "react"
import {
  flexRender,
  getCoreRowModel,
  useReactTable,
  type SortingState,
  type ColumnFiltersState,
} from "@tanstack/react-table"

import type { ImpurityRestriction } from "../types"
import { createRestrictionsColumns } from "../lib/columns"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Skeleton } from "@/shared/ui/skeleton"
import { TablePagination } from "@/shared/components/table-pagination"

interface RestrictionsTableProps {
  restrictions: ImpurityRestriction[]
  triggerAdd: () => void
  onEdit: (restriction: ImpurityRestriction) => void
  onDelete: (restriction: ImpurityRestriction) => void
  onFilterChange: (filters: { restrictionListId?: string; search?: string }) => void
  onSortChange: (sort: { field: string; direction: "asc" | "desc" } | undefined) => void
  loading?: boolean
  // Pagination props
  currentPage: number
  pageSize: number
  totalPages: number
  totalElements: number
  onNextPage: () => void
  onPreviousPage: () => void
  onPageSizeChange: (size: number) => void
}

export function RestrictionsTable({
  restrictions,
  triggerAdd,
  onEdit,
  onDelete,
  onFilterChange,
  onSortChange,
  loading = false,
  // Pagination props
  currentPage,
  pageSize,
  totalPages,
  totalElements,
  onNextPage,
  onPreviousPage,
  onPageSizeChange,
}: RestrictionsTableProps) {
  const [searchTerm, setSearchTerm] = useState("")
  const [filterRestrictionList, setFilterRestrictionList] = useState("all")
  const [sorting, setSorting] = useState<SortingState>([])
  const [columnFilters, setColumnFilters] = useState<ColumnFiltersState>([])

  // Debounce search term to avoid too many API calls
  useEffect(() => {
    const timeoutId = setTimeout(() => {
      onFilterChange({
        restrictionListId: filterRestrictionList === "all" ? undefined : filterRestrictionList,
        search: searchTerm || undefined,
      })
    }, 300) // 300ms debounce

    return () => clearTimeout(timeoutId)
  }, [searchTerm, filterRestrictionList, onFilterChange])

  // Trigger backend sorting when sorting state changes
  useEffect(() => {
    if (sorting.length > 0) {
      const sort = sorting[0]
      // Map frontend field names to backend field names
      const fieldMap: Record<string, string> = {
        restrictionList: "restrictionList.name",
        modifiedDate: "modifiedDate",
      }
      const backendField = fieldMap[sort.id] || sort.id
      onSortChange({
        field: backendField,
        direction: sort.desc ? "desc" : "asc",
      })
    } else {
      onSortChange(undefined)
    }
  }, [sorting, onSortChange])

  // Get unique restriction lists for filter dropdown
  const uniqueRestrictionLists = useMemo(
    () => Array.from(new Set(restrictions.map((r) => r.restrictionList.id))),
    [restrictions]
  )

  // Create a map of id -> name for display
  const restrictionListMap = useMemo(
    () => new Map(restrictions.map((r) => [r.restrictionList.id, r.restrictionList.name])),
    [restrictions]
  )

  // Create columns with action handlers using shared component
  const columns = useMemo(
    () =>
      createRestrictionsColumns({
        onEdit,
        onDelete,
      }),
    [onEdit, onDelete]
  )

  // No local filtering/sorting/pagination - all done on backend
  const table = useReactTable({
    data: restrictions,
    columns,
    getCoreRowModel: getCoreRowModel(),
    manualSorting: true, // Disable client-side sorting (handled by backend)
    manualPagination: true, // Disable client-side pagination (handled by backend)
    onSortingChange: setSorting,
    onColumnFiltersChange: setColumnFilters,
    state: {
      sorting,
      columnFilters,
    },
  })

  return (
    <Card>
      <CardHeader>
        <div className="flex items-center justify-between">
          <CardTitle>Regulatory Restrictions</CardTitle>
          <Button onClick={triggerAdd} size="sm">
            + Add Restriction
          </Button>
        </div>
      </CardHeader>
      <CardContent className="space-y-4">
        {/* Filters */}
        <div className="flex gap-3">
          <Input
            placeholder="Search by comment..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="max-w-sm"
          />
          <Select value={filterRestrictionList} onValueChange={setFilterRestrictionList}>
            <SelectTrigger className="max-w-xs">
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="all">All Restrictions</SelectItem>
              {uniqueRestrictionLists.map((listId) => (
                <SelectItem key={listId} value={listId}>
                  {restrictionListMap.get(listId) || listId}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
        </div>

        {/* Table - Single structure, conditional content */}
        <div className="rounded-md border">
          <Table className="table-fixed">
            <TableHeader>
              {table.getHeaderGroups().map((headerGroup) => (
                <TableRow key={headerGroup.id}>
                  {headerGroup.headers.map((header) => (
                    <TableHead
                      key={header.id}
                      style={{ width: header.column.getSize() !== 150 ? `${header.column.getSize()}px` : 'auto' }}
                    >
                      {header.isPlaceholder ? null : loading ? (
                        <Skeleton className="h-4 w-24" />
                      ) : (
                        flexRender(
                          header.column.columnDef.header,
                          header.getContext()
                        )
                      )}
                    </TableHead>
                  ))}
                </TableRow>
              ))}
            </TableHeader>
            <TableBody>
              {loading ? (
                // Skeleton rows - match server pageSize
                Array.from({ length: pageSize }).map((_, rowIndex) => (
                  <TableRow key={`skeleton-${rowIndex}`}>
                    {Array.from({ length: columns.length }).map((_, colIndex) => (
                      <TableCell key={`skeleton-cell-${colIndex}`}>
                        <Skeleton className="h-4 w-full" />
                      </TableCell>
                    ))}
                  </TableRow>
                ))
              ) : table.getRowModel().rows?.length ? (
                // Real data rows
                table.getRowModel().rows.map((row) => (
                  <TableRow key={row.id}>
                    {row.getVisibleCells().map((cell) => (
                      <TableCell key={cell.id}>
                        {flexRender(
                          cell.column.columnDef.cell,
                          cell.getContext()
                        )}
                      </TableCell>
                    ))}
                  </TableRow>
                ))
              ) : (
                // Empty state
                <TableRow>
                  <TableCell
                    colSpan={columns.length}
                    className="h-24 text-center"
                  >
                    No restrictions found
                  </TableCell>
                </TableRow>
              )}
            </TableBody>
          </Table>
        </div>

        {/* Pagination */}
        <TablePagination
          currentPage={currentPage}
          totalPages={totalPages}
          pageSize={pageSize}
          totalElements={totalElements}
          onPreviousPage={onPreviousPage}
          onNextPage={onNextPage}
          onPageSizeChange={onPageSizeChange}
          loading={loading}
        />
      </CardContent>
    </Card>
  )
}
