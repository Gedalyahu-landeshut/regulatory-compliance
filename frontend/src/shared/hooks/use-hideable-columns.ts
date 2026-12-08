import { useMemo } from "react"
import type { ColumnDef, Table } from "@tanstack/react-table"
import type { ColumnConfig } from "@/shared/components"
import { deriveHideableColumns, deriveHideableColumnsFromTable } from "@/shared/lib/table-utils"

/**
 * Hook to derive hideable columns from column definitions with built-in memoization
 *
 * This hook provides a convenient React wrapper around deriveHideableColumns utility,
 * automatically memoizing the result to prevent unnecessary recalculations.
 *
 * @param columns - Array of TanStack Table column definitions
 * @param labelMap - Optional custom label mappings (column ID → label)
 * @returns Memoized array of ColumnConfig objects for ColumnVisibilityControl
 *
 * @example
 * ```tsx
 * import { useHideableColumns } from "@/shared/hooks"
 *
 * function MyFilters({ columns }) {
 *   // Without label map
 *   const hideableColumns = useHideableColumns(columns)
 *
 *   // With custom labels
 *   const hideableColumns = useHideableColumns(columns, {
 *     annexReference: 'Annex Reference',
 *     usMonograph: 'US Monograph',
 *   })
 *
 *   return (
 *     <ColumnVisibilityControl
 *       hideableColumns={hideableColumns}
 *       // ... other props
 *     />
 *   )
 * }
 * ```
 */
export function useHideableColumns(
  columns: ColumnDef<any>[],
  labelMap?: Record<string, string>
): ColumnConfig[] {
  return useMemo(() => {
    return deriveHideableColumns(columns, labelMap)
  }, [columns, labelMap])
}

/**
 * Hook to derive hideable columns from table instance with built-in memoization
 *
 * This hook provides a convenient React wrapper around deriveHideableColumnsFromTable utility.
 * Use this when working with TanStack Table instance instead of column definitions array.
 *
 * @param table - TanStack Table instance
 * @param labelMap - Optional custom label mappings (column ID → label)
 * @returns Memoized array of ColumnConfig objects for ColumnVisibilityControl
 *
 * @example
 * ```tsx
 * import { useHideableColumnsFromTable } from "@/shared/hooks"
 *
 * function RestrictionsFilters({ table }) {
 *   const hideableColumns = useHideableColumnsFromTable(table, {
 *     regulatoryReference: 'Reference',
 *     dateOfRevision: 'Revised',
 *   })
 *
 *   return (
 *     <ColumnVisibilityControl
 *       columnVisibility={table.getState().columnVisibility}
 *       onColumnVisibilityChange={table.setColumnVisibility}
 *       hideableColumns={hideableColumns}
 *     />
 *   )
 * }
 * ```
 */
export function useHideableColumnsFromTable<TData>(
  table: Table<TData>,
  labelMap?: Record<string, string>
): ColumnConfig[] {
  return useMemo(() => {
    return deriveHideableColumnsFromTable(table, labelMap)
  }, [table, labelMap])
}
