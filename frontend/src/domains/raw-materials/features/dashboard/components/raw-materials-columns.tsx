/**
 * Raw Materials Table - Column Definitions
 *
 * Factory function that creates column definitions for the raw materials data table.
 * Uses the shadcn/ui + TanStack Table pattern.
 *
 * Columns are configured with:
 * - Sortable headers with arrow icons
 * - Status badges with dynamic colors
 * - Responsive sizing
 * - Expander column for multi-site materials
 *
 * @see SubstancesTable columns pattern: /domains/substances/features/dashboard/components/substances-columns.tsx
 */

import * as React from "react"
import { ColumnDef } from "@tanstack/react-table"
import { ArrowUpDown, ChevronDown, ChevronRight } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Checkbox } from "@/shared/ui/checkbox"
import { createActionsColumn } from "@/shared/lib/table-utils"
import { getContrastColor } from "@/domains/raw-materials/utils/contrast-color"
import { CountryFlag } from "./country-flag"
import type { RawMaterial } from "@/domains/raw-materials/models"

interface RawMaterialColumnsProps {
  /**
   * All materials data - needed to calculate site counts for expansion logic
   */
  allMaterials: RawMaterial[]

  /**
   * Whether to group materials by commercial name
   * Affects expander visibility and display logic
   */
  groupByMaterial: boolean

  /**
   * Active raw material code filter
   * Used to highlight matching search results
   */
  rawMaterialCodeFilter?: string

  /**
   * Edit handler - opens edit dialog
   */
  onEdit?: (material: RawMaterial) => void

  /**
   * Delete handler - shows confirmation dialog and deletes
   */
  onDelete?: (material: RawMaterial) => void
}

/**
 * Create column definitions for raw materials table
 *
 * @param props - Configuration props
 * @returns Array of column definitions
 *
 * @example
 * const columns = createRawMaterialsColumns({
 *   allMaterials: materials,
 *   groupByMaterial: true,
 *   rawMaterialCodeFilter: "ABC",
 * })
 */
export function createRawMaterialsColumns({
  allMaterials,
  groupByMaterial,
  rawMaterialCodeFilter,
  onEdit,
  onDelete,
}: RawMaterialColumnsProps): ColumnDef<RawMaterial>[] {
  return [
    /**
     * Selection column - Checkbox for bulk operations
     */
    {
      id: "select",
      header: ({ table }) => (
        <Checkbox
          checked={
            table.getIsAllPageRowsSelected() ||
            (table.getIsSomePageRowsSelected() && "indeterminate")
          }
          onCheckedChange={(value) => table.toggleAllPageRowsSelected(!!value)}
          aria-label="Select all"
        />
      ),
      cell: ({ row }) => (
        <Checkbox
          checked={row.getIsSelected()}
          onCheckedChange={(value) => row.toggleSelected(!!value)}
          aria-label="Select row"
        />
      ),
      enableSorting: false,
      size: 2,
    },

    /**
     * Expander column - Shows/hides sites for grouped materials
     */
    {
      id: "expander",
      header: () => null,
      cell: ({ row }) => {
        if (!groupByMaterial) return null

        // Count how many sites have this material
        const siteCount = allMaterials.filter(
          (m) => m.commercialName.toLowerCase() === row.original.commercialName.toLowerCase()
        ).length

        // Only show expander if multiple sites
        if (siteCount <= 1) return null

        return (
          <Button
            variant="ghost"
            size="sm"
            onClick={(e) => {
              e.stopPropagation()
              row.toggleExpanded()
            }}
            className="h-6 w-6 p-0"
            aria-label={row.getIsExpanded() ? "Collapse" : "Expand"}
          >
            {row.getIsExpanded() ? (
              <ChevronDown className="h-3.5 w-3.5" />
            ) : (
              <ChevronRight className="h-3.5 w-3.5" />
            )}
          </Button>
        )
      },
      enableSorting: false,
      size: 2,
    },

    /**
     * Commercial Name column
     * Main identifier for the raw material
     */
    {
      accessorKey: "commercialName",
      header: ({ column }) => (
        <Button
          variant="ghost"
          size="sm"
          onClick={() => column.toggleSorting(column.getIsSorted() === "asc")}
          className="-ml-3 hover:bg-transparent"
        >
          Commercial Name
          <ArrowUpDown className="ml-2 h-4 w-4" />
        </Button>
      ),
      cell: ({ row }) => {
        // Count sites with this material (for grouped view)
        const siteCount = groupByMaterial
          ? allMaterials.filter(
            (m) => m.commercialName.toLowerCase() === row.original.commercialName.toLowerCase()
          ).length
          : 0

        return (
          <div className="flex items-center gap-2">
            <span className="font-medium text-slate-900">{row.original.commercialName}</span>
            {groupByMaterial && siteCount > 1 && (
              <Badge variant="secondary" className="text-xs px-2 py-0.5">
                {siteCount} sites
              </Badge>
            )}
          </div>
        )
      },
      size: 250,
    },

    /**
     * Site Code column
     * Production site identifier
     */
    {
      accessorKey: "siteCode",
      header: ({ column }) => (
        <Button
          variant="ghost"
          size="sm"
          onClick={() => column.toggleSorting(column.getIsSorted() === "asc")}
          className="-ml-3 hover:bg-transparent"
        >
          Site
          <ArrowUpDown className="ml-2 h-4 w-4" />
        </Button>
      ),
      cell: ({ row }) => {
        // Handle null siteCode
        if (!row.original.siteCode) {
          return <span className="text-xs text-slate-400 italic">No site assigned</span>
        }

        // Smart display based on grouping
        if (groupByMaterial) {
          const siteCount = allMaterials.filter(
            (m) => m.commercialName.toLowerCase() === row.original.commercialName.toLowerCase()
          ).length

          // Single site: show inline with flag
          if (siteCount === 1) {
            return (
              <div className="flex items-center gap-2">
                <CountryFlag siteCode={row.original.siteCode} size={16} />
                <span className="text-sm text-slate-700 font-medium">{row.original.siteCode}</span>
              </div>
            )
          }

          // Multiple sites: show summary
          return (
            <div className="flex items-center gap-1.5">
              <Badge variant="outline" className="text-xs px-2 py-0.5 font-normal text-slate-600">
                {siteCount} sites
              </Badge>
              <span className="text-xs text-slate-500">→ Expand</span>
            </div>
          )
        }

        // Not grouped: show site with flag
        return (
          <div className="flex items-center gap-2">
            <CountryFlag siteCode={row.original.siteCode} size={16} />
            <span className="text-sm text-slate-700 font-medium">{row.original.siteCode}</span>
          </div>
        )
      },
      size: 150,
    },

    /**
     * Raw Material Code column
     * Internal reference code per site
     */
    {
      accessorKey: "rawMaterialCode",
      header: ({ column }) => (
        <Button
          variant="ghost"
          size="sm"
          onClick={() => column.toggleSorting(column.getIsSorted() === "asc")}
          className="-ml-3 hover:bg-transparent"
        >
          Raw Material Code
          <ArrowUpDown className="ml-2 h-4 w-4" />
        </Button>
      ),
      cell: ({ row }) => {
        // Handle null rawMaterialCode
        if (!row.original.rawMaterialCode) {
          return <span className="text-xs text-slate-400 italic">No code</span>
        }

        const isSearched =
          rawMaterialCodeFilter &&
          row.original.rawMaterialCode.toLowerCase().includes(rawMaterialCodeFilter.toLowerCase())

        // Smart display based on grouping
        if (groupByMaterial) {
          const siteCount = allMaterials.filter(
            (m) => m.commercialName.toLowerCase() === row.original.commercialName.toLowerCase()
          ).length

          // Single site: show code
          if (siteCount === 1) {
            return (
              <span
                className={`text-sm font-mono ${isSearched ? "text-blue-700 font-bold bg-blue-50 px-2 py-1 rounded" : "text-slate-700"
                  }`}
              >
                {row.original.rawMaterialCode}
              </span>
            )
          }

          // Multiple sites: show placeholder
          return <span className="text-xs text-slate-400 italic">View codes by site</span>
        }

        // Not grouped: show code directly
        return (
          <span
            className={`text-sm font-mono ${isSearched ? "text-blue-700 font-bold bg-blue-50 px-2 py-1 rounded" : "text-slate-700"
              }`}
          >
            {row.original.rawMaterialCode}
          </span>
        )
      },
      size: 140,
    },

    /**
     * Manufacturer column
     * Manufacturer company is a global property of the raw material.
     * Supplier was previously displayed here but it is site-scoped, so the
     * value was misleading on the (un-grouped or grouped) main grid.
     */
    {
      accessorKey: "manufacturerCompanyName",
      header: ({ column }) => (
        <Button
          variant="ghost"
          size="sm"
          onClick={() => column.toggleSorting(column.getIsSorted() === "asc")}
          className="-ml-3 hover:bg-transparent"
        >
          Manufacturer
          <ArrowUpDown className="ml-2 h-4 w-4" />
        </Button>
      ),
      cell: ({ row }) => {
        if (!row.original.manufacturerCompanyName) {
          return <span className="text-xs text-slate-400 italic">No manufacturer</span>
        }

        return <span className="text-sm text-slate-700">{row.original.manufacturerCompanyName}</span>
      },
      size: 160,
    },

    /**
     * Status column
     * Internal status with dynamic color
     */
    {
      accessorKey: "internalStatusName",
      header: ({ column }) => (
        <Button
          variant="ghost"
          size="sm"
          onClick={() => column.toggleSorting(column.getIsSorted() === "asc")}
          className="-ml-3 hover:bg-transparent"
        >
          Status
          <ArrowUpDown className="ml-2 h-4 w-4" />
        </Button>
      ),
      cell: ({ row }) => {
        const statusName = row.original.internalStatusName
        // No status assigned: neutral badge. Such a material is not usable in formulas (MP-706),
        // so it must not borrow the label or colour of a real status.
        if (!statusName) {
          return (
            <Badge variant="outline" className="font-semibold text-slate-500">
              No status
            </Badge>
          )
        }
        const statusColor = row.original.internalStatusColorCode || "#10b981"
        const textColor = getContrastColor(statusColor)

        return (
          <Badge
            style={{
              backgroundColor: statusColor,
              color: textColor,
              borderRadius: "6px",
              fontWeight: "600",
              fontSize: "0.75rem",
              padding: "4px 12px",
              textTransform: "capitalize",
              boxShadow: "0 1px 2px rgba(0, 0, 0, 0.05)",
            }}
          >
            {statusName}
          </Badge>
        )
      },
      size: 120,
    },

    /**
     * Actions column
     * Edit and delete buttons for each raw material
     */
    ...(onEdit && onDelete
      ? [
        createActionsColumn<RawMaterial>({
          onEdit,
          onDelete,
          size: 100,
          enableHiding: false,
        }),
      ]
      : []),
  ]
}
