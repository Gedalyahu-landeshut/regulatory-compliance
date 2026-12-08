/**
 * Table Utilities
 *
 * Reusable utilities for working with TanStack Table across the application.
 */

import * as React from "react"
import { HeaderContext, ColumnDef, Table } from "@tanstack/react-table"
import { ArrowUp, ArrowDown, Edit, Trash2, Eye, Info } from "lucide-react"
import { formatDistanceToNow, format } from "date-fns"
import { enUS } from "date-fns/locale"
import { cn } from "./utils"
import { Button } from "@/shared/ui/button"
import { Tooltip, TooltipContent, TooltipTrigger } from "@/shared/ui/tooltip"
import type { ColumnConfig } from "@/shared/components"

interface SortableHeaderOptions {
  /**
   * Additional CSS classes to apply to the header button
   */
  className?: string
  /**
   * Whether to show the sort index badge for multi-sort
   * @default true
   */
  showSortIndex?: boolean
}

/**
 * Creates a reusable sortable header component for TanStack Table columns.
 *
 * This utility provides consistent sortable column headers across all tables with:
 * - Dynamic arrow icons (ArrowUp for ascending, ArrowDown for descending, faded ArrowUp when unsorted)
 * - Multi-sort support with numbered badges showing sort priority
 * - Full keyboard accessibility (Enter/Space to toggle sort)
 * - Screen reader support with aria-labels
 *
 * @param title - The column header display text
 * @param options - Optional configuration for styling and behavior
 * @returns A TanStack Table header component function
 *
 * @example
 * ```tsx
 * // Basic usage
 * const columns: ColumnDef<MyData>[] = [
 *   {
 *     accessorKey: "name",
 *     header: buildSortableHeader("Product Name"),
 *   }
 * ]
 *
 * // With custom styling
 * const columns: ColumnDef<MyData>[] = [
 *   {
 *     accessorKey: "price",
 *     header: buildSortableHeader("Price", {
 *       className: "justify-end",
 *       showSortIndex: false
 *     }),
 *   }
 * ]
 * ```
 */
export function buildSortableHeader<TData>(
  title: string,
  options: SortableHeaderOptions = {}
) {
  const { className, showSortIndex = false } = options

  const SortableHeader = ({ column }: HeaderContext<TData, unknown>) => {
    const isSorted = column.getIsSorted()

    return React.createElement(
      "button",
      {
        className: cn(
          "flex items-center gap-2 text-left",
          className
        ),
        onClick: () => column.toggleSorting(isSorted === "asc"),
        onKeyDown: (event: React.KeyboardEvent) => {
          if (event.key === "Enter" || event.key === " ") {
            event.preventDefault()
            column.toggleSorting(isSorted === "asc")
          }
        },
        "aria-label": `Sort by ${title}`,
      },
      React.createElement("span", null, title),
      isSorted
        ? isSorted === "asc"
          ? React.createElement(ArrowUp, {
              className: "h-4 w-4 text-slate-900",
              "aria-hidden": true,
            })
          : React.createElement(ArrowDown, {
              className: "h-4 w-4 text-slate-900",
              "aria-hidden": true,
            })
        : React.createElement(ArrowUp, {
            className: "h-4 w-4 text-slate-400 opacity-30",
            "aria-hidden": true,
          })
    )
  }
  SortableHeader.displayName = `SortableHeader(${title})`
  return SortableHeader
}

/**
 * Additional action configuration for custom actions
 */
export interface AdditionalAction<T> {
  label: string
  icon: React.ComponentType<{ className?: string }>
  onClick: (row: T) => void
  variant?: "default" | "destructive" | "ghost"
}

/**
 * Configuration options for the actions column
 */
export interface ActionsColumnConfig<T> {
  /**
   * Edit action handler
   */
  onEdit?: (row: T) => void

  /**
   * Delete action handler
   */
  onDelete?: (row: T) => void

  /**
   * View/Details action handler
   */
  onView?: (row: T) => void

  /**
   * Additional custom actions
   */
  additionalActions?: AdditionalAction<T>[]

  /**
   * Column width in pixels
   * @default 120
   */
  size?: number

  /**
   * Whether to show text labels alongside icons
   * @default false (icons only)
   */
  showLabels?: boolean

  /**
   * Whether column can be hidden by user
   * @default false (actions are usually always visible)
   */
  enableHiding?: boolean
}

/**
 * Creates a standardized actions column for TanStack Table.
 *
 * This utility provides consistent action buttons (Edit, Delete, View) across all tables:
 * - Side-by-side button layout (Restrictions table style)
 * - Ghost variant buttons with icon-only display
 * - Configurable actions (show only what you need)
 * - Support for additional custom actions
 * - Consistent styling and spacing
 *
 * @param config - Configuration object for the actions column
 * @returns A TanStack Table column definition for actions
 *
 * @example
 * ```tsx
 * // Basic usage with Edit and Delete
 * const columns: ColumnDef<Impurity>[] = [
 *   // ... other columns
 *   createActionsColumn({
 *     onEdit: handleEdit,
 *     onDelete: handleDelete,
 *     size: 120,
 *   })
 * ]
 *
 * // With View Details button
 * const columns: ColumnDef<Impurity>[] = [
 *   // ... other columns
 *   createActionsColumn({
 *     onView: handleView,
 *     onDelete: handleDelete,
 *   })
 * ]
 *
 * // With additional custom actions
 * const columns: ColumnDef<MyData>[] = [
 *   // ... other columns
 *   createActionsColumn({
 *     onEdit: handleEdit,
 *     onDelete: handleDelete,
 *     additionalActions: [
 *       {
 *         label: "Duplicate",
 *         icon: Copy,
 *         onClick: handleDuplicate,
 *       }
 *     ],
 *   })
 * ]
 * ```
 */
export function createActionsColumn<T>(
  config: ActionsColumnConfig<T>
): ColumnDef<T> {
  const {
    onEdit,
    onDelete,
    onView,
    additionalActions = [],
    size = 120,
    showLabels = false,
    enableHiding = false,
  } = config

  return {
    id: "actions",
    header: "Actions",
    size,
    enableSorting: false,
    enableHiding,
    meta: {
      headerClassName: "",
      cellClassName: "",
    },
    cell: ({ row }) => {
      return React.createElement(
        "div",
        { className: "flex gap-2 [&_button]:cursor-pointer" },
        // View Details button
        onView &&
          React.createElement(
            Button,
            {
              variant: "ghost",
              size: "sm",
              onClick: (e) => {
                e.stopPropagation()
                onView(row.original)
              },
              "aria-label": "View details",
            },
            React.createElement(Eye, { className: "h-4 w-4" }),
            showLabels && " View"
          ),
        // Edit button
        onEdit &&
          React.createElement(
            Button,
            {
              variant: "ghost",
              size: "sm",
              onClick: (e) => {
                e.stopPropagation()
                onEdit(row.original)
              },
              "aria-label": "Edit",
            },
            React.createElement(Edit, { className: "h-4 w-4" }),
            showLabels && " Edit"
          ),
        // Delete button
        onDelete &&
          React.createElement(
            Button,
            {
              variant: "ghost",
              size: "sm",
              onClick: (e) => {
                e.stopPropagation()
                onDelete(row.original)
              },
              "aria-label": "Delete",
            },
            React.createElement(Trash2, { className: "h-4 w-4" }),
            showLabels && " Delete"
          ),
        // Additional custom actions
        ...additionalActions.map((action, index) =>
          React.createElement(
            Button,
            {
              key: `action-${index}`,
              variant: action.variant || "ghost",
              size: "sm",
              onClick: (e) => {
                e.stopPropagation()
                action.onClick(row.original)
              },
              "aria-label": action.label,
            },
            React.createElement(action.icon, { className: "h-4 w-4" }),
            showLabels && ` ${action.label}`
          )
        )
      )
    },
  }
}

// ============================================================================
// Date Formatting Utilities
// ============================================================================

/**
 * Format date as relative time (e.g., "3 hours ago", "2 days ago")
 *
 * Handles null/undefined dates gracefully with "—" fallback.
 * Uses English locale (enUS) for consistent formatting across the application.
 *
 * @param date - Date to format (string, number, Date object, or null/undefined)
 * @returns Formatted relative date string or "—" if date is invalid/null
 *
 * @example
 * ```tsx
 * formatRelativeDate(new Date())           // "a few seconds ago"
 * formatRelativeDate("2024-01-01")         // "X days ago"
 * formatRelativeDate(null)                 // "—"
 * ```
 */
export function formatRelativeDate(
  date: string | number | Date | null | undefined
): string {
  if (!date) return "—"
  try {
    return formatDistanceToNow(new Date(date), {
      addSuffix: true,
      locale: enUS,
    })
  } catch (error) {
    console.error("formatRelativeDate error", error)
    return "—"
  }
}

/**
 * Format date with custom pattern (defaults to "dd MMM yyyy HH:mm")
 *
 * Handles null/undefined dates gracefully with "—" fallback.
 * Uses English locale (enUS) for consistent formatting across the application.
 *
 * @param date - Date to format (string, number, Date object, or null/undefined)
 * @param pattern - date-fns format pattern (default: "dd MMM yyyy HH:mm")
 * @returns Formatted date string or "—" if date is invalid/null
 *
 * @example
 * ```tsx
 * formatFullDate(new Date())                    // "14 Jan 2025 10:30"
 * formatFullDate(new Date(), "yyyy-MM-dd")      // "2025-01-14"
 * formatFullDate(null)                          // "—"
 * ```
 */
export function formatFullDate(
  date: string | number | Date | null | undefined,
  pattern = "dd MMM yyyy HH:mm"
): string {
  if (!date) return "—"
  try {
    return format(new Date(date), pattern, { locale: enUS })
  } catch (error) {
    console.error("formatFullDate error", error)
    return "—"
  }
}

// ============================================================================
// Audit Column Utilities
// ============================================================================

/**
 * Generic type for entities with audit trail fields
 *
 * Used by createAuditColumn to ensure type safety.
 * All auditable entities should extend this interface.
 */
export interface AuditableEntity {
  createdDate: string | Date
  createdBy: string
  modifiedDate: string | Date
  modifiedBy: string
}

/**
 * Configuration options for audit trail column
 */
interface AuditColumnOptions {
  /**
   * Column header text
   * @default "Last Modified"
   */
  headerText?: string

  /**
   * Column width in pixels
   * @default 180
   */
  size?: number

  /**
   * Whether column can be hidden by user
   * @default true
   */
  enableHiding?: boolean
}

/**
 * Creates a standardized "Last Modified" column with audit trail tooltip.
 *
 * This utility provides consistent audit trail display across all tables with:
 * - Cell display: Relative time + modifier name (e.g., "3 hours ago • John Doe")
 * - Tooltip: Full created/modified timestamps with user names
 * - Info icon indicator
 * - Sortable by modification date
 *
 * @param options - Configuration options for customizing the column
 * @returns A TanStack Table column definition
 *
 * @example
 * ```tsx
 * // Basic usage (default size 180px, hideable)
 * const columns: ColumnDef<InciResponse>[] = [
 *   // ... other columns
 *   createAuditColumn()
 * ]
 *
 * // Custom size and always visible
 * const columns: ColumnDef<InciResponse>[] = [
 *   // ... other columns
 *   createAuditColumn({ size: 160, enableHiding: false })
 * ]
 *
 * // Custom header text
 * const columns: ColumnDef<InciResponse>[] = [
 *   // ... other columns
 *   createAuditColumn({ headerText: "Updated", size: 150 })
 * ]
 * ```
 */
export function createAuditColumn<T extends AuditableEntity>(
  options: AuditColumnOptions = {}
): ColumnDef<T> {
  const { headerText = "Last Modified", size = 180, enableHiding = true } = options

  return {
    accessorKey: "modifiedDate",
    header: buildSortableHeader(headerText),
    size,
    enableHiding,
    cell: ({ row }) => {
      const entity = row.original
      const relativeDate = formatRelativeDate(entity.modifiedDate)
      const displayText = entity.modifiedBy
        ? `${relativeDate} • ${entity.modifiedBy}`
        : relativeDate

      return React.createElement(
        Tooltip,
        null,
        React.createElement(
          TooltipTrigger,
          { asChild: true },
          React.createElement(
            "div",
            {
              className:
                "flex items-center gap-1.5 text-xs text-muted-foreground cursor-help",
            },
            React.createElement(Info, { className: "h-3 w-3 shrink-0" }),
            React.createElement("span", { className: "truncate" }, displayText)
          )
        ),
        React.createElement(
          TooltipContent,
          null,
          React.createElement(
            "div",
            { className: "space-y-1" },
            React.createElement(
              "div",
              null,
              `Created: ${formatFullDate(entity.createdDate)}${
                entity.createdBy ? ` by ${entity.createdBy}` : ""
              }`
            ),
            React.createElement(
              "div",
              null,
              `Modified: ${formatFullDate(entity.modifiedDate)}${
                entity.modifiedBy ? ` by ${entity.modifiedBy}` : ""
              }`
            )
          )
        )
      )
    },
  }
}

// ============================================================================
// Column Hiding Utilities
// ============================================================================

/**
 * Extract column ID from TanStack Table column definition
 *
 * @param column - TanStack Table column definition
 * @returns The column ID (accessorKey or id)
 */
export function getColumnId(column: ColumnDef<any>): string {
  return (column as any).accessorKey || (column as any).id || ''
}

/**
 * Get column label with fallback logic
 *
 * Priority:
 * 1. If header is a string, use it
 * 2. If labelMap has a mapping for the column ID, use it
 * 3. Fallback to column ID
 *
 * @param column - TanStack Table column definition
 * @param labelMap - Optional custom label mappings (column ID → label)
 * @returns The display label for the column
 */
export function getColumnLabel(
  column: ColumnDef<any>,
  labelMap?: Record<string, string>
): string {
  const header = column.header

  // If header is a string, return it
  if (typeof header === 'string') return header

  // Fallback to label map or column ID
  const columnId = getColumnId(column)
  return labelMap?.[columnId] || columnId
}

/**
 * Derive hideable columns from TanStack Table column definitions
 *
 * Filters columns where enableHiding !== false and maps them to ColumnConfig format.
 * This eliminates the need for manual column visibility configuration in filter components.
 *
 * @param columns - Array of TanStack Table column definitions
 * @param labelMap - Optional custom label mappings (column ID → label)
 * @returns Array of ColumnConfig objects for ColumnVisibilityControl
 *
 * @example
 * ```tsx
 * // Without label map (uses column header or ID)
 * const hideableColumns = deriveHideableColumns(columns)
 *
 * // With custom label mappings
 * const hideableColumns = deriveHideableColumns(columns, {
 *   annexReference: 'Annex Reference',
 *   usMonograph: 'US Monograph',
 *   modifiedDate: 'Last Modified',
 * })
 * ```
 */
export function deriveHideableColumns(
  columns: ColumnDef<any>[],
  labelMap?: Record<string, string>
): ColumnConfig[] {
  return columns
    .filter((column) => (column as any).enableHiding !== false)
    .map((column) => ({
      id: getColumnId(column),
      label: getColumnLabel(column, labelMap),
    }))
    .filter(col => col.id) // Remove empty IDs
}

/**
 * Derive hideable columns from TanStack Table instance
 *
 * Alternative pattern that extracts from table.getAllColumns() instead of column definitions.
 * Uses table.column.getCanHide() instead of enableHiding property.
 *
 * @param table - TanStack Table instance
 * @param labelMap - Optional custom label mappings (column ID → label)
 * @returns Array of ColumnConfig objects for ColumnVisibilityControl
 *
 * @example
 * ```tsx
 * // Without label map
 * const hideableColumns = deriveHideableColumnsFromTable(table)
 *
 * // With custom label mappings
 * const hideableColumns = deriveHideableColumnsFromTable(table, {
 *   regulatoryReference: 'Reference',
 *   dateOfRevision: 'Revised',
 *   modifiedDate: 'Last Modified',
 * })
 * ```
 */
export function deriveHideableColumnsFromTable<TData>(
  table: Table<TData>,
  labelMap?: Record<string, string>
): ColumnConfig[] {
  return table
    .getAllColumns()
    .filter((column) => column.getCanHide())
    .map((column) => {
      const header = column.columnDef.header
      const label = typeof header === 'string'
        ? header
        : labelMap?.[column.id] || column.id

      return {
        id: column.id,
        label,
      }
    })
}
