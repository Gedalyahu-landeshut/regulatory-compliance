/**
 * Raw Materials Table Component
 *
 * Thin wrapper around ExpandableDataTable that configures it for raw materials.
 * Follows the same pattern as SubstancesTable.
 *
 * Handles:
 * - Column definitions and configuration
 * - Row expansion logic for multi-site materials
 * - Navigation to detail view
 * - Sub-grid rendering for expanded sites
 *
 * @see SubstancesTable pattern: /domains/substances/features/dashboard/components/substances-table.tsx
 */

import * as React from "react"
import { useRouter } from "next/navigation"
import { ColumnDef, ColumnFiltersState, VisibilityState } from "@tanstack/react-table"
import { ExpandableDataTable } from "@/shared/components"
import { createRawMaterialsColumns } from "./raw-materials-columns"
import { SiteSubGrid } from "./site-sub-grid"
import type { RawMaterial } from "@/domains/raw-materials/models"

interface DataTableProps<TData, TValue> {
  /**
   * Raw material data to display
   */
  data: RawMaterial[]

  /**
   * Whether to group materials by commercial name
   * When true, multi-site materials can be expanded to show all sites
   */
  groupByMaterial?: boolean

  /**
   * Raw material code filter for highlighting
   */
  rawMaterialCodeFilter?: string

  /**
   * Double-click row interaction handler
   * If not provided, defaults to navigation to detail view
   */
  onRowClick?: (row: RawMaterial) => void

  /**
   * Column filters state
   */
  columnFilters?: ColumnFiltersState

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
   * Edit handler - opens edit dialog
   */
  onEdit?: (material: RawMaterial) => void

  /**
   * Delete handler - shows confirmation dialog and deletes
   */
  onDelete?: (material: RawMaterial) => void

  /**
   * Loading state (shows skeleton rows)
   */
  loading?: boolean

  /**
   * Empty state message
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
}

/**
 * RawMaterialsTable Component
 *
 * Displays raw materials in an expandable data table with the following features:
 * - Sortable columns
 * - Filterable columns
 * - Selectable rows
 * - Expandable rows for multi-site materials
 * - Server-side pagination
 * - Responsive column visibility
 * - Double-click row to navigate to description page
 *
 * @example
 * ```tsx
 * <RawMaterialsTable
 *   data={materials}
 *   groupByMaterial={true}
 *   onRowClick={(row) => router.push(`/raw-materials/${row.id}/description`)} // Triggered on double-click
 *   currentPage={0}
 *   totalPages={5}
 *   pageSize={20}
 *   totalElements={95}
 * />
 * ```
 */
export function RawMaterialsTable<TData extends RawMaterial, TValue>({
  data,
  groupByMaterial = true,
  rawMaterialCodeFilter,
  onRowClick,
  columnFilters = [],
  columnVisibility,
  onColumnVisibilityChange,
  onEdit,
  onDelete,
  loading = false,
  emptyMessage = "No raw materials found",
  currentPage,
  totalPages,
  pageSize,
  totalElements,
  onPreviousPage,
  onNextPage,
  onPageSizeChange,
}: DataTableProps<TData, TValue>) {
  const router = useRouter()

  /**
   * Deduplicate raw materials by rawMaterialId
   * When a material has multiple sites, only show one row in the primary table
   * The sub-grid will show all sites
   */
  const deduplicatedData = React.useMemo(() => {
    if (!groupByMaterial) return data

    const seen = new Set<string>()
    return data.filter((material) => {
      if (seen.has(material.rawMaterialId)) {
        return false
      }
      seen.add(material.rawMaterialId)
      return true
    })
  }, [data, groupByMaterial])

  /**
   * Default row double-click handler - navigate to description page
   */
  const handleRowClick = React.useCallback(
    (row: RawMaterial) => {
      if (onRowClick) {
        onRowClick(row)
      } else {
        router.push(`/raw-materials/${row.rawMaterialId}/description`)
      }
    },
    [onRowClick, router]
  )

  /**
   * Create columns with current configuration
   */
  const columns = React.useMemo(() => {
    return createRawMaterialsColumns({
      allMaterials: data,
      groupByMaterial,
      rawMaterialCodeFilter,
      onEdit,
      onDelete,
    }) as ColumnDef<RawMaterial, TValue>[]
  }, [data, groupByMaterial, rawMaterialCodeFilter, onEdit, onDelete])

  /**
   * Determine if a row can be expanded
   * - Only if groupByMaterial is enabled
   * - Only if multiple sites have this material (check against full data)
   */
  const getRowCanExpand = React.useCallback(
    (row: RawMaterial) => {
      if (!groupByMaterial) return false

      const siteCount = data.filter((m) => m.rawMaterialId === row.rawMaterialId).length

      return siteCount > 1
    },
    [data, groupByMaterial]
  )

  /**
   * Render the expanded row content (site grid)
   */
  const renderSubRow = React.useCallback(
    (row: RawMaterial) => (
      <SiteSubGrid commercialName={row.commercialName} allMaterials={data} />
    ),
    [data]
  )

  return (
    <div className="h-full">
      <ExpandableDataTable
        columns={columns}
        data={deduplicatedData}
        onRowClick={handleRowClick}
        columnFilters={columnFilters}
        columnVisibility={columnVisibility}
        onColumnVisibilityChange={onColumnVisibilityChange}
        loading={loading}
        emptyMessage={emptyMessage}
        getRowCanExpand={getRowCanExpand}
        renderSubRow={renderSubRow}
        expandedRowClassName="bg-slate-50/30 p-4"
        // Server-side pagination
        currentPage={currentPage}
        totalPages={totalPages}
        pageSize={pageSize}
        totalElements={totalElements}
        onPreviousPage={onPreviousPage}
        onNextPage={onNextPage}
        onPageSizeChange={onPageSizeChange}
      />
    </div>
  )
}
