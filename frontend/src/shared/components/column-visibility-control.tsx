"use client"

import * as React from "react"
import type { VisibilityState } from "@tanstack/react-table"
import { Settings2 } from "lucide-react"

import { Button } from "@/shared/ui/button"
import { Checkbox } from "@/shared/ui/checkbox"
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/shared/ui/dropdown-menu"

/**
 * Column configuration for the visibility control
 */
export interface ColumnConfig {
  /** Column ID from TanStack Table */
  id: string
  /** Display label shown in the dropdown */
  label: string
}

interface ColumnVisibilityControlProps {
  /** Current column visibility state from TanStack Table */
  columnVisibility: VisibilityState
  /** Callback to update column visibility state */
  onColumnVisibilityChange: (visibility: VisibilityState) => void
  /** Configuration of hideable columns with their display labels */
  hideableColumns: ColumnConfig[]
  /**
   * Columns that are LISTED BUT CANNOT BE UNCHECKED — a checked, disabled entry
   * under an "Always shown" label.
   *
   * Added for MP-733 AC1/AC2: the composition grid must list every column, and
   * Raw material, % (w/w), the row actions and the `#` column cannot be hidden
   * without the grid ceasing to make sense. Showing them disabled STATES the
   * rule; leaving them out of the list would only imply it.
   *
   * OPTIONAL, and omitted by every other caller. `Show All` / `Hide All` keep
   * acting on `hideableColumns` alone, so a control given no locked columns
   * renders exactly as it did before.
   */
  lockedColumns?: ColumnConfig[]
  /**
   * Restores the caller's DEFAULT column choice. Renders a "Reset" footer button
   * only when supplied (MP-733 AC5).
   *
   * A callback rather than a `defaultVisibility` prop because this control does
   * not know what the defaults are — the caller owns them, and for the
   * composition grid they live in `lib/composition-columns.ts`.
   */
  onReset?: () => void
}

/**
 * Shared column visibility control component
 *
 * Provides a dropdown menu with checkboxes to toggle column visibility
 * in TanStack Table. Includes "Show All" and "Hide All" quick actions.
 *
 * `lockedColumns` and `onReset` are OPTIONAL (MP-733): a caller that passes
 * neither — which is every caller but the composition grid — renders exactly as
 * this control always has.
 *
 * @example
 * ```tsx
 * <ColumnVisibilityControl
 *   columnVisibility={columnVisibility}
 *   onColumnVisibilityChange={setColumnVisibility}
 *   hideableColumns={[
 *     { id: "class", label: "Class" },
 *     { id: "functions", label: "Functions" }
 *   ]}
 *   // optional, MP-733:
 *   lockedColumns={[{ id: "rawMaterial", label: "Raw material" }]}
 *   onReset={resetColumns}
 * />
 * ```
 */
export function ColumnVisibilityControl({
  columnVisibility,
  onColumnVisibilityChange,
  hideableColumns,
  lockedColumns,
  onReset,
}: ColumnVisibilityControlProps) {
  // Check if all columns are visible or hidden
  const allVisible = hideableColumns.every((col) => columnVisibility[col.id] !== false)
  const allHidden = hideableColumns.every((col) => columnVisibility[col.id] === false)

  const handleShowAll = () => {
    const newVisibility: VisibilityState = {}
    hideableColumns.forEach((col) => {
      newVisibility[col.id] = true
    })
    onColumnVisibilityChange(newVisibility)
  }

  const handleHideAll = () => {
    const newVisibility: VisibilityState = {}
    hideableColumns.forEach((col) => {
      newVisibility[col.id] = false
    })
    onColumnVisibilityChange(newVisibility)
  }

  const handleToggle = (columnId: string) => {
    const currentValue = columnVisibility[columnId]
    // undefined or true means visible, false means hidden
    const isCurrentlyVisible = currentValue !== false

    onColumnVisibilityChange({
      ...columnVisibility,
      [columnId]: !isCurrentlyVisible,
    })
  }

  return (
    <DropdownMenu>
      <DropdownMenuTrigger asChild>
        <Button variant="outline" size="sm" className="h-9">
          <Settings2 className="mr-2 h-4 w-4" />
          Columns
        </Button>
      </DropdownMenuTrigger>
      <DropdownMenuContent align="end" className="w-56">
        <DropdownMenuLabel>Toggle Columns</DropdownMenuLabel>
        <DropdownMenuSeparator />

        {/* Quick Actions */}
        <div className="flex gap-2 px-2 py-2">
          <Button
            variant="ghost"
            size="sm"
            className="h-7 flex-1 text-xs"
            onClick={handleShowAll}
            disabled={allVisible}
          >
            Show All
          </Button>
          <Button
            variant="ghost"
            size="sm"
            className="h-7 flex-1 text-xs"
            onClick={handleHideAll}
            disabled={allHidden}
          >
            Hide All
          </Button>
        </div>

        <DropdownMenuSeparator />

        {/* Column Toggles */}
        {hideableColumns.map((column) => {
          // undefined or true means visible, false means hidden
          const isVisible = columnVisibility[column.id] !== false

          return (
            <DropdownMenuItem
              key={column.id}
              className="cursor-pointer"
              onSelect={(e) => {
                // Prevent dropdown from closing
                e.preventDefault()
              }}
            >
              <div
                className="flex items-center gap-2 w-full"
                onClick={() => {
                  handleToggle(column.id)
                }}
              >
                <Checkbox checked={isVisible} />
                <span className="flex-1">{column.label}</span>
              </div>
            </DropdownMenuItem>
          )
        })}

        {/* MP-733 AC2 — listed, checked, and NOT uncheckable. `disabled` is what
            makes the Radix item inert and announces it as such; the disabled
            checkbox beside the label repeats the state visually. Rendered only
            when the caller supplies the prop, so every other call site's menu is
            byte-for-byte unchanged. */}
        {lockedColumns !== undefined && lockedColumns.length > 0 ? (
          <>
            <DropdownMenuSeparator />
            <DropdownMenuLabel className="text-xs font-normal text-slate-500">
              Always shown
            </DropdownMenuLabel>
            {lockedColumns.map((column) => (
              <DropdownMenuItem key={column.id} disabled className="cursor-default">
                <div className="flex w-full items-center gap-2">
                  <Checkbox checked disabled />
                  <span className="flex-1">{column.label}</span>
                </div>
              </DropdownMenuItem>
            ))}
          </>
        ) : null}

        {/* Back to the caller's defaults. A FOOTER rather than a menu item,
            because it acts on the whole list the way Show All / Hide All above
            do, not on one column. */}
        {onReset !== undefined ? (
          <>
            <DropdownMenuSeparator />
            <div className="px-2 py-1.5">
              <Button variant="ghost" size="sm" className="h-7 w-full text-xs" onClick={onReset}>
                Reset
              </Button>
            </div>
          </>
        ) : null}
      </DropdownMenuContent>
    </DropdownMenu>
  )
}
