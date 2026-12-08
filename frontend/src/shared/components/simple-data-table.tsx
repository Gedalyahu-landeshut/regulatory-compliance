"use client"

import * as React from "react"
import {
  ColumnDef,
  ColumnFiltersState,
  SortingState,
  VisibilityState,
  flexRender,
  getCoreRowModel,
  getFilteredRowModel,
  getSortedRowModel,
  useReactTable,
} from "@tanstack/react-table"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import { Skeleton } from "@/shared/ui/skeleton"
import { TablePagination } from "@/shared/components/table-pagination"
import { cn } from "@/shared/lib/utils"

/**
 * Configuration for responsive column visibility
 * Columns will be hidden below their specified breakpoint width
 */
export interface ResponsiveColumn {
  /**
   * Column ID from TanStack Table
   */
  id: string
  /**
   * Minimum container width (in pixels) at which this column should be visible
   * Below this width, the column will be automatically hidden
   */
  breakpoint: number
}

interface SimpleDataTableProps<TData, TValue> {
  /**
   * Table columns configuration
   */
  columns: ColumnDef<TData, TValue>[]

  /**
   * Table data to display
   */
  data: TData[]

  /**
   * Single-click row interaction handler
   */
  onRowClick?: (row: TData) => void

  /**
   * Double-click row interaction handler
   */
  onRowDoubleClick?: (row: TData) => void

  /**
   * Column filters state
   */
  columnFilters?: ColumnFiltersState

  /**
   * Global filter (search term)
   */
  globalFilter?: string

  /**
   * Sorting state (controlled)
   */
  sorting?: SortingState

  /**
   * Sorting state change handler
   */
  onSortingChange?: (updater: any) => void

  /**
   * Column visibility state (controlled)
   * Pass this to enable manual column visibility controls
   */
  columnVisibility?: VisibilityState

  /**
   * Column visibility change handler
   */
  onColumnVisibilityChange?: (updater: any) => void

  /**
   * Responsive columns configuration
   * Columns will auto-hide at specified breakpoints when not using manual controls
   */
  responsiveColumns?: ResponsiveColumn[]

  /**
   * Loading state (shows skeleton rows)
   */
  loading?: boolean

  /**
   * Empty state message
   * @default "No results found."
   */
  emptyMessage?: string

  // Server-side pagination props
  /**
   * Current page number (0-indexed)
   */
  currentPage?: number

  /**
   * Total number of pages
   */
  totalPages?: number

  /**
   * Page size (number of rows per page)
   */
  pageSize?: number

  /**
   * Total number of elements across all pages
   */
  totalElements?: number

  /**
   * Previous page handler
   */
  onPreviousPage?: () => void

  /**
   * Next page handler
   */
  onNextPage?: () => void

  /**
   * Page size change handler
   */
  onPageSizeChange?: (size: number) => void

  /**
   * Extra classes for a single row, computed from its data — e.g. tinting the
   * row that is in production, or dimming an archived one.
   *
   * Applied LAST, so `cn`'s tailwind-merge resolves any conflict in its favour.
   * Two hover backgrounds are already in play on every row — `TableRow`'s own
   * `hover:bg-muted/50`, and `hover:bg-slate-50` when the table is row-clickable
   * — so a tint passed here must repeat itself as a `hover:` variant
   * (`bg-emerald-50 hover:bg-emerald-50`) or it will vanish under the cursor.
   */
  rowClassName?: (row: TData) => string
}

// Stable empty defaults — defined outside the component to avoid new references on every render
const EMPTY_COLUMN_FILTERS: ColumnFiltersState = []
const EMPTY_RESPONSIVE_COLUMNS: ResponsiveColumn[] = []

const globalFilterFn = (row: any, _columnId: string, value: string) => {
  if (!value) return true
  const searchValue = String(value).toLowerCase()

  // Search across all string fields
  return Object.values(row.original).some((fieldValue) => {
    if (fieldValue == null) return false
    return String(fieldValue).toLowerCase().includes(searchValue)
  })
}

/**
 * SimpleDataTable - A standardized data table component
 *
 * Features:
 * - Server-side pagination (using TablePagination component)
 * - Single-click row interaction
 * - Responsive column visibility (auto-hide at breakpoints)
 * - Manual column visibility controls (when columnVisibility prop is passed)
 * - Sticky header
 * - Loading skeletons
 * - Empty states
 * - Sorting support
 *
 * @example
 * ```tsx
 * <SimpleDataTable
 *   columns={columns}
 *   data={data}
 *   onRowClick={handleRowClick}
 *   currentPage={currentPage}
 *   totalPages={totalPages}
 *   pageSize={pageSize}
 *   totalElements={totalElements}
 *   onPreviousPage={handlePreviousPage}
 *   onNextPage={handleNextPage}
 *   onPageSizeChange={handlePageSizeChange}
 *   loading={loading}
 *   responsiveColumns={[
 *     { id: "comment", breakpoint: 1420 },
 *     { id: "modifiedDate", breakpoint: 1600 },
 *   ]}
 *   columnVisibility={columnVisibility}
 *   onColumnVisibilityChange={setColumnVisibility}
 * />
 * ```
 */
export function SimpleDataTable<TData, TValue>({
  columns,
  data,
  onRowClick,
  onRowDoubleClick,
  columnFilters = EMPTY_COLUMN_FILTERS,
  globalFilter = "",
  sorting: controlledSorting,
  onSortingChange,
  columnVisibility: controlledColumnVisibility,
  onColumnVisibilityChange,
  responsiveColumns = EMPTY_RESPONSIVE_COLUMNS,
  loading = false,
  emptyMessage = "No results found.",
  currentPage,
  totalPages,
  pageSize,
  totalElements,
  onPreviousPage,
  onNextPage,
  onPageSizeChange,
  rowClassName,
}: SimpleDataTableProps<TData, TValue>) {
  const containerRef = React.useRef<HTMLDivElement>(null)
  const [internalSorting, setInternalSorting] = React.useState<SortingState>([])
  const [internalColumnVisibility, setInternalColumnVisibility] =
    React.useState<VisibilityState>({})

  const sorting = controlledSorting ?? internalSorting
  const setSorting = onSortingChange ?? setInternalSorting

  // Flag to determine if we're using controlled visibility (manual controls)
  const isControlledVisibility = controlledColumnVisibility !== undefined

  const columnVisibility = controlledColumnVisibility ?? internalColumnVisibility

  // Stable ref for responsiveColumns to avoid effect re-runs on every render
  const responsiveColumnsRef = React.useRef(responsiveColumns)
  responsiveColumnsRef.current = responsiveColumns

  // Responsive column visibility based on container width
  // ONLY applies when NOT using manual column controls (to avoid conflicts)
  React.useEffect(() => {
    // Skip responsive behavior if using manual column visibility controls
    if (isControlledVisibility || responsiveColumnsRef.current.length === 0) return

    const container = containerRef.current
    if (!container) return

    const observer = new ResizeObserver((entries) => {
      const width = entries[0].contentRect.width

      // Build visibility state based on breakpoints
      const newVisibility: VisibilityState = {}
      responsiveColumnsRef.current.forEach((config) => {
        newVisibility[config.id] = width >= config.breakpoint
      })

      setInternalColumnVisibility(newVisibility)
    })

    observer.observe(container)
    return () => observer.disconnect()
  }, [isControlledVisibility])

  // Determine if server-side pagination is being used
  const isServerSidePagination =
    currentPage !== undefined &&
    totalPages !== undefined &&
    pageSize !== undefined &&
    totalElements !== undefined

  const table = useReactTable({
    data,
    columns,
    getCoreRowModel: getCoreRowModel(),
    getSortedRowModel: getSortedRowModel(),
    getFilteredRowModel: getFilteredRowModel(),
    onSortingChange: setSorting,
    ...(isControlledVisibility && { onColumnVisibilityChange: onColumnVisibilityChange }),
    state: {
      sorting,
      columnFilters,
      globalFilter,
      columnVisibility,
    },
    globalFilterFn,
    // Server-side pagination config
    manualPagination: isServerSidePagination,
    pageCount: isServerSidePagination ? totalPages : undefined,
  })

  return (
    <div ref={containerRef} className="flex h-full flex-col">
      {/* Table and Pagination Container - Single border wrapper */}
      <div className="flex h-full flex-col overflow-hidden rounded-md border bg-white">
        {/* Single Table with Sticky Header */}
        <div className="flex-1 min-h-0 overflow-auto">
          <table className="w-full table-fixed caption-bottom text-sm">
            <colgroup>
              {table.getHeaderGroups()[0]?.headers.map((header) => {
                const size = header.column.columnDef.size
                // Skip setting width for Number.MAX_SAFE_INTEGER (let it fill remaining space)
                if (size === Number.MAX_SAFE_INTEGER || !size) {
                  return <col key={header.id} />
                }
                return <col key={header.id} style={{ width: `${size}px` }} />
              })}
            </colgroup>
            <TableHeader className="sticky top-0 z-10 bg-slate-50 border-b">
              {table.getHeaderGroups().map((headerGroup) => (
                <TableRow key={headerGroup.id}>
                  {headerGroup.headers.map((header) => {
                    const meta = header.column.columnDef.meta as
                      | { headerClassName?: string }
                      | undefined
                    const headerClassName = meta?.headerClassName || ""
                    return (
                      <TableHead key={header.id} className={headerClassName}>
                        {header.isPlaceholder
                          ? null
                          : flexRender(
                              header.column.columnDef.header,
                              header.getContext()
                            )}
                      </TableHead>
                    )
                  })}
                </TableRow>
              ))}
            </TableHeader>
            <TableBody>
              {loading ? (
                // Skeleton loading state - match page size
                Array.from({ length: pageSize || 20 }).map((_, rowIndex) => (
                  <TableRow key={`skeleton-${rowIndex}`}>
                    {table.getHeaderGroups()[0]?.headers.map((header) => {
                      const meta = header.column.columnDef.meta as
                        | { cellClassName?: string }
                        | undefined
                      const cellClassName = meta?.cellClassName || ""
                      return (
                        <TableCell
                          key={`skeleton-${rowIndex}-${header.id}`}
                          className={cellClassName}
                        >
                          <Skeleton className="h-5 w-3/4" />
                        </TableCell>
                      )
                    })}
                  </TableRow>
                ))
              ) : table.getRowModel().rows?.length ? (
                table.getRowModel().rows.map((row) => (
                  <TableRow
                    key={row.id}
                    data-state={row.getIsSelected() && "selected"}
                    onClick={() => onRowClick?.(row.original)}
                    onDoubleClick={() => onRowDoubleClick?.(row.original)}
                    className={cn(
                      (onRowClick || onRowDoubleClick) &&
                        "cursor-pointer select-none hover:bg-slate-50",
                      rowClassName?.(row.original),
                    )}
                  >
                    {row.getVisibleCells().map((cell) => {
                      const meta = cell.column.columnDef.meta as
                        | { cellClassName?: string }
                        | undefined
                      const cellClassName = meta?.cellClassName || ""
                      return (
                        <TableCell key={cell.id} className={cellClassName}>
                          {flexRender(
                            cell.column.columnDef.cell,
                            cell.getContext()
                          )}
                        </TableCell>
                      )
                    })}
                  </TableRow>
                ))
              ) : (
                <TableRow>
                  <TableCell
                    colSpan={columns.length}
                    className="h-24 text-center"
                  >
                    {emptyMessage}
                  </TableCell>
                </TableRow>
              )}
            </TableBody>
          </table>
        </div>

        {/* Pagination - Fixed at bottom (SERVER-SIDE) */}
        {isServerSidePagination ? (
          <TablePagination
            currentPage={currentPage!}
            totalPages={totalPages!}
            pageSize={pageSize!}
            totalElements={totalElements!}
            onPreviousPage={onPreviousPage!}
            onNextPage={onNextPage!}
            onPageSizeChange={onPageSizeChange!}
            loading={loading}
          />
        ) : null}
      </div>
    </div>
  )
}
