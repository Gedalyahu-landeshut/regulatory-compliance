"use client"

import * as React from "react"
import {
  ColumnDef,
  ColumnFiltersState,
  flexRender,
  getCoreRowModel,
  getPaginationRowModel,
  getSortedRowModel,
  SortingState,
  useReactTable,
} from "@tanstack/react-table"
import { ShieldAlert, Search } from "lucide-react"

import { Badge } from "@/shared/ui/badge"
import { Button } from "@/shared/ui/button"
import { Checkbox } from "@/shared/ui/checkbox"
import { Input } from "@/shared/ui/input"
import { Label } from "@/shared/ui/label"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import { cn } from "@/shared/lib/utils"

interface SubstanceItem {
  id: string
  inciEU: string
  inciUS: string
  class?: string
  families?: string[]
  restrictionCount: number
}

interface SubstanceSelectionDataTableProps {
  substances: any[] // Accept any Substance type
  selectedSubstances: string[]
  onSelectionChange: (selected: string[]) => void
  isLoading?: boolean
  // Server-side search props
  searchTerm?: string
  onSearchChange?: (term: string) => void
}

export function SubstanceSelectionDataTable({
  substances: rawSubstances,
  selectedSubstances,
  onSelectionChange,
  isLoading = false,
  searchTerm = "",
  onSearchChange,
}: SubstanceSelectionDataTableProps) {
  const [sorting, setSorting] = React.useState<SortingState>([])
  const [columnFilters, setColumnFilters] = React.useState<ColumnFiltersState>([])

  // Transform raw substances to include restrictionCount
  // NOTE: Backend returns euName/usName, not inciEU/inciUS
  const substances: SubstanceItem[] = React.useMemo(() => {
    const transformed = rawSubstances.map((s: any) => ({
      id: s.id,
      inciEU: s.inciEU || s.euName || "",  // Backend returns euName
      inciUS: s.inciUS || s.usName || "",  // Backend returns usName
      class: s.class,
      families: s.families,
      restrictionCount: s.restrictions?.length || 0,
    }))
    return transformed
  }, [rawSubstances])

  const columns: ColumnDef<SubstanceItem>[] = [
    {
      id: "select",
      header: ({ table }) => (
        <Checkbox
          checked={
            table.getIsAllPageRowsSelected() ||
            (table.getIsSomePageRowsSelected() && "indeterminate")
          }
          onCheckedChange={(value) => table.toggleAllPageRowsSelected(!!value)}
          aria-label="Select all on this page"
        />
      ),
      cell: ({ row }) => (
        <Checkbox
          checked={row.getIsSelected()}
          onCheckedChange={(value) => row.toggleSelected(!!value)}
          aria-label="Select substance"
        />
      ),
      enableSorting: false,
    },
    {
      accessorKey: "inciEU",
      header: "EU INCI",
      cell: ({ row }) => (
        <span className="font-medium">{row.getValue("inciEU")}</span>
      ),
    },
    {
      accessorKey: "inciUS",
      header: "US INCI",
      cell: ({ row }) => (
        <span className="text-sm text-slate-600">{row.getValue("inciUS")}</span>
      ),
    },
    {
      accessorKey: "class",
      header: "Class",
      cell: ({ row }) => {
        const classValue = row.getValue("class") as string | undefined
        return classValue ? (
          <Badge variant="outline" className="text-xs">
            {classValue}
          </Badge>
        ) : (
          <span className="text-xs text-slate-400">—</span>
        )
      },
    },
    {
      accessorKey: "families",
      header: "Families",
      cell: ({ row }) => {
        const families = row.getValue("families") as string[] | undefined
        if (!families || families.length === 0) {
          return <span className="text-xs text-slate-400">—</span>
        }
        return (
          <div className="flex flex-wrap gap-1">
            {families.slice(0, 2).map((family) => (
              <Badge key={family} variant="secondary" className="text-xs">
                {family}
              </Badge>
            ))}
            {families.length > 2 && (
              <Badge variant="secondary" className="text-xs">
                +{families.length - 2}
              </Badge>
            )}
          </div>
        )
      },
    },
    {
      accessorKey: "restrictionCount",
      header: "Restrictions",
      cell: ({ row }) => {
        const count = row.getValue("restrictionCount") as number
        return (
          <div className="flex items-center gap-1.5">
            <ShieldAlert className="h-3.5 w-3.5 text-slate-400" />
            <span className="text-sm text-slate-600">{count}</span>
          </div>
        )
      },
    },
  ]

  // Convert selectedSubstances array to rowSelection object
  const rowSelection = React.useMemo(() => {
    const selection: Record<string, boolean> = {}
    substances.forEach((substance, index) => {
      if (selectedSubstances.includes(substance.id)) {
        selection[index.toString()] = true
      }
    })
    return selection
  }, [selectedSubstances, substances])

  const table = useReactTable({
    data: substances,
    columns,
    getCoreRowModel: getCoreRowModel(),
    getPaginationRowModel: getPaginationRowModel(),
    getSortedRowModel: getSortedRowModel(),
    // No getFilteredRowModel - filtering is done server-side
    onSortingChange: setSorting,
    onColumnFiltersChange: setColumnFilters,
    state: {
      sorting,
      columnFilters,
      rowSelection,
    },
    onRowSelectionChange: (updater) => {
      const newSelection =
        typeof updater === "function" ? updater(rowSelection) : updater

      // Convert rowSelection object back to array of IDs
      const selectedIds = Object.keys(newSelection)
        .filter((key) => newSelection[key])
        .map((index) => substances[parseInt(index)].id)

      onSelectionChange(selectedIds)
    },
    initialState: {
      pagination: {
        pageSize: 10,
      },
    },
  })


  return (
    <div className="space-y-4">
      {/* Search */}
      <div className="flex items-center gap-4">
        <div className="flex-1 relative">
          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
          <Input
            placeholder="Search by INCI name, ID, or class..."
            value={searchTerm}
            onChange={(e) => onSearchChange?.(e.target.value)}
            className="pl-10"
          />
        </div>
      </div>

      <Label className="text-sm font-medium">
        Selected: {selectedSubstances.length} substance(s)
      </Label>

      {/* Table */}
      <div className="rounded-md border">
        {/* Fixed Header */}
        <div className="border-b bg-slate-50/50">
          <Table className="table-fixed">
            <colgroup>
              <col className="w-[40px]" />
              <col className="w-[22%]" />
              <col className="w-[22%]" />
              <col className="w-[14%]" />
              <col className="w-[28%]" />
              <col className="w-[14%]" />
            </colgroup>
            <TableHeader>
              {table.getHeaderGroups().map((headerGroup) => (
                <TableRow key={headerGroup.id} className="hover:bg-slate-50/50">
                  {headerGroup.headers.map((header) => (
                    <TableHead key={header.id} className="font-semibold">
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
          </Table>
        </div>

        {/* Scrollable Body */}
        <div className="max-h-[300px] overflow-auto">
          <Table className="table-fixed">
            <colgroup>
              <col className="w-[40px]" />
              <col className="w-[22%]" />
              <col className="w-[22%]" />
              <col className="w-[14%]" />
              <col className="w-[28%]" />
              <col className="w-[14%]" />
            </colgroup>
            <TableBody>
              {isLoading ? (
                <TableRow>
                  <TableCell
                    colSpan={columns.length}
                    className="text-center py-8"
                  >
                    <div className="flex items-center justify-center gap-2">
                      <div className="h-4 w-4 animate-spin rounded-full border-2 border-slate-300 border-t-slate-600" />
                      <span className="text-sm text-muted-foreground">
                        Loading substances...
                      </span>
                    </div>
                  </TableCell>
                </TableRow>
              ) : table.getRowModel().rows?.length ? (
                table.getRowModel().rows.map((row) => (
                  <TableRow
                    key={row.id}
                    data-state={row.getIsSelected() && "selected"}
                  >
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
                <TableRow>
                  <TableCell
                    colSpan={columns.length}
                    className="text-center py-8"
                  >
                    <p className="text-sm text-muted-foreground">
                      {searchTerm
                        ? "No substances found matching your search"
                        : "No substances available"}
                    </p>
                  </TableCell>
                </TableRow>
              )}
            </TableBody>
          </Table>
        </div>
      </div>

      {/* Pagination */}
      <div className="flex items-center justify-between">
        <div className="text-sm text-muted-foreground">
          Showing {table.getRowModel().rows.length} of{" "}
          {substances.length} substance(s)
        </div>
        <div className="flex items-center space-x-2">
          <Button
            variant="outline"
            size="sm"
            onClick={() => table.previousPage()}
            disabled={!table.getCanPreviousPage()}
          >
            Previous
          </Button>
          <div className="text-sm font-medium">
            Page {table.getState().pagination.pageIndex + 1} of{" "}
            {table.getPageCount() || 1}
          </div>
          <Button
            variant="outline"
            size="sm"
            onClick={() => table.nextPage()}
            disabled={!table.getCanNextPage()}
          >
            Next
          </Button>
        </div>
      </div>
    </div>
  )
}
