"use client"

import * as React from "react"
import {
  ColumnDef,
  ColumnFiltersState,
  ExpandedState,
  SortingState,
  VisibilityState,
  flexRender,
  getCoreRowModel,
  getExpandedRowModel,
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

interface ExpandableDataTableProps<TData, TValue> {
  /**
   * Table columns configuration
   */
  columns: ColumnDef<TData, TValue>[]

  /**
   * Table data to display
   */
  data: TData[]

  /**
   * Double-click row interaction handler
   */
  onRowClick?: (row: TData) => void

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

  // Row Expansion Props
  /**
   * Determines if a row can be expanded
   * @param row The data row
   * @returns true if row is expandable
   */
  getRowCanExpand: (row: TData) => boolean

  /**
   * Render function for expanded row content
   * Called with the expanded row's data
   * Should return the JSX to render in the expanded section
   *
   * @example
   * renderSubRow={(row) => (
   *   <SiteSubGrid commercialName={row.commercialName} />
   * )}
   */
  renderSubRow: (row: TData) => React.ReactNode

  /**
   * Optional CSS class for the expanded row container
   * Useful for custom styling of the expanded section
   * @default "bg-slate-50/30 p-4"
   */
  expandedRowClassName?: string

  /**
   * Controlled expanded state (optional)
   * If provided, expanded state will be controlled externally
   */
  expandedState?: ExpandedState

  /**
   * Expanded state change handler
   * Called when user expands/collapses a row
   */
  onExpandedChange?: (updater: any) => void
}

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
 * ExpandableDataTable - A data table with row expansion capability
 *
 * Extends SimpleDataTable with the ability to expand rows and show nested content.
 * Useful for displaying hierarchical data or additional details per row.
 *
 * Features:
 * - All SimpleDataTable features (pagination, sorting, filtering, responsive columns)
 * - Row expansion/collapse functionality
 * - Custom sub-row rendering
 * - Controlled or uncontrolled expanded state
 *
 * @example
 * ```tsx
 * const [expanded, setExpanded] = useState<ExpandedState>({})
 *
 * return (
 *   <ExpandableDataTable
 *     columns={columns}
 *     data={materials}
 *     getRowCanExpand={(row) => materials.filter(m => m.name === row.name).length > 1}
 *     renderSubRow={(row) => <SiteSubGrid material={row} />}
 *     onRowClick={handleRowClick}
 *     expandedState={expanded}
 *     onExpandedChange={setExpanded}
 *   />
 * )
 * ```
 */
export function ExpandableDataTable<TData, TValue>({
  columns,
  data,
  onRowClick,
  columnFilters = [],
  globalFilter = "",
  sorting: controlledSorting,
  onSortingChange,
  columnVisibility: controlledColumnVisibility,
  onColumnVisibilityChange,
  responsiveColumns = [],
  loading = false,
  emptyMessage = "No results found.",
  currentPage,
  totalPages,
  pageSize,
  totalElements,
  onPreviousPage,
  onNextPage,
  onPageSizeChange,
  getRowCanExpand,
  renderSubRow,
  expandedRowClassName = "bg-slate-50/30 p-4",
  expandedState: controlledExpandedState,
  onExpandedChange,
}: ExpandableDataTableProps<TData, TValue>) {
  const containerRef = React.useRef<HTMLDivElement>(null)
  const [internalSorting, setInternalSorting] = React.useState<SortingState>([])
  const [internalColumnVisibility, setInternalColumnVisibility] = React.useState<VisibilityState>({})
  const [internalExpandedState, setInternalExpandedState] = React.useState<ExpandedState>({})

  const sorting = controlledSorting ?? internalSorting
  const setSorting = onSortingChange ?? setInternalSorting

  const columnVisibility = controlledColumnVisibility ?? internalColumnVisibility
  const setColumnVisibility = onColumnVisibilityChange ?? setInternalColumnVisibility

  const expandedState = controlledExpandedState ?? internalExpandedState
  const setExpandedState = onExpandedChange ?? setInternalExpandedState

  // Flag to determine if we're using controlled visibility (manual controls)
  const isControlledVisibility = controlledColumnVisibility !== undefined
  const isControlledExpanded = controlledExpandedState !== undefined

  // Responsive column visibility based on container width
  // ONLY applies when NOT using manual column controls (to avoid conflicts)
  React.useEffect(() => {
    // Skip responsive behavior if using manual column visibility controls
    if (isControlledVisibility || responsiveColumns.length === 0) return

    const container = containerRef.current
    if (!container) return

    const observer = new ResizeObserver((entries) => {
      const width = entries[0].contentRect.width

      // Build visibility state based on breakpoints
      const newVisibility: VisibilityState = {}
      responsiveColumns.forEach((config) => {
        newVisibility[config.id] = width >= config.breakpoint
      })

      setColumnVisibility(newVisibility)
    })

    observer.observe(container)
    return () => observer.disconnect()
  }, [setColumnVisibility, isControlledVisibility, responsiveColumns])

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
    getExpandedRowModel: getExpandedRowModel(),
    onSortingChange: setSorting,
    onColumnVisibilityChange: setColumnVisibility,
    onExpandedChange: setExpandedState,
    state: {
      sorting,
      columnFilters,
      globalFilter,
      columnVisibility,
      expanded: expandedState,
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
          <table className="w-full caption-bottom text-sm">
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
                  <React.Fragment key={row.id}>
                    {/* Main Row */}
                    <TableRow
                      data-state={row.getIsSelected() && "selected"}
                      onDoubleClick={() => onRowClick?.(row.original)}
                      className={
                        onRowClick ? "cursor-default select-none hover:bg-slate-50" : undefined
                      }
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

                    {/* Expanded Row - Shown if row is expanded and getRowCanExpand returns true */}
                    {row.getIsExpanded() && getRowCanExpand(row.original) && (
                      <TableRow>
                        <TableCell
                          colSpan={columns.length}
                          className={expandedRowClassName}
                        >
                          {renderSubRow(row.original)}
                        </TableCell>
                      </TableRow>
                    )}
                  </React.Fragment>
                ))
              ) : (
                <TableRow>
                  <TableCell colSpan={columns.length} className="h-24 text-center">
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
