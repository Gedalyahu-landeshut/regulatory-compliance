"use client"

import * as React from "react"
import {
  ColumnDef,
  ColumnFiltersState,
  SortingState,
  flexRender,
  getCoreRowModel,
  getFilteredRowModel,
  getSortedRowModel,
  useReactTable,
} from "@tanstack/react-table"
import { ScrollArea } from "@/shared/ui/scroll-area"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import type { RawMaterialItem } from "@/domains/substances/api/raw-materials"

interface RawMaterialsTableProps {
  data: RawMaterialItem[]
  columns: ColumnDef<RawMaterialItem>[]
  columnFilters: ColumnFiltersState
}

export function RawMaterialsTable({
  data,
  columns,
  columnFilters,
}: RawMaterialsTableProps) {
  const [sorting, setSorting] = React.useState<SortingState>([])

  // Custom filter function for partial string matching (case-insensitive)
  const fuzzyFilter = React.useCallback(
    (row: any, columnId: string, value: any) => {
      const itemValue = row.getValue(columnId)
      return String(itemValue ?? "").toLowerCase().includes(String(value).toLowerCase())
    },
    []
  )

  const table = useReactTable({
    data,
    columns,
    getCoreRowModel: getCoreRowModel(),
    getSortedRowModel: getSortedRowModel(),
    getFilteredRowModel: getFilteredRowModel(),
    onSortingChange: setSorting,
    filterFns: {
      fuzzy: fuzzyFilter,
    },
    globalFilterFn: fuzzyFilter,
    state: {
      sorting,
      columnFilters,
    },
  })

  return (
    <ScrollArea className="h-[280px]">
      <div className="pr-4">
        <Table className="w-full text-xs">
          <TableHeader className="sticky top-0 bg-white z-10">
            {table.getHeaderGroups().map((headerGroup) => (
              <TableRow key={headerGroup.id} className="border-b">
                {headerGroup.headers.map((header) => (
                  <TableHead key={header.id} className="h-8 px-3 py-2 text-left font-semibold text-slate-900">
                    {header.isPlaceholder
                      ? null
                      : flexRender(
                          header.column.columnDef.header,
                          header.getContext()
                        )}
                  </TableHead>
                ))}
              </TableRow>
            ))}
          </TableHeader>
          <TableBody>
            {table.getRowModel().rows.length > 0 ? (
              table.getRowModel().rows.map((row) => (
                <TableRow
                  key={row.id}
                  className="border-b hover:bg-slate-50/50 transition-colors"
                >
                  {row.getVisibleCells().map((cell) => (
                    <TableCell key={cell.id} className="px-3 py-2 text-xs text-slate-700">
                      {flexRender(
                        cell.column.columnDef.cell,
                        cell.getContext()
                      )}
                    </TableCell>
                  ))}
                </TableRow>
              ))
            ) : (
              <TableRow>
                <TableCell colSpan={columns.length} className="px-3 py-12 text-center text-xs text-muted-foreground">
                  No raw materials
                </TableCell>
              </TableRow>
            )}
          </TableBody>
        </Table>
      </div>
    </ScrollArea>
  )
}
