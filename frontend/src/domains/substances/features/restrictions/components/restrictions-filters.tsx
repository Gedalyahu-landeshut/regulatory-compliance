"use client"

import * as React from "react"
import { Plus, Copy } from "lucide-react"
import type { Table } from "@tanstack/react-table"
import { Button } from "@/shared/ui/button"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/shared/ui/select"
import { ColumnVisibilityControl } from "@/shared/components"
import type { RestrictionData } from "@/domains/substances/api/restrictions"
import { useHideableColumnsFromTable } from "@/shared/hooks"

interface RestrictionsFiltersProps {
  geographicAreaFilter: string
  onGeographicAreaFilterChange: (value: string) => void
  applicationFilter: string
  onApplicationFilterChange: (value: string) => void
  uniqueGeographicAreas: string[]
  uniqueApplications: string[]
  table: Table<RestrictionData>
  onAddNew: () => void
  onCopy: () => void
  selectedCount: number
}

/**
 * Restrictions Filters Component
 *
 * Displays filter controls and action buttons for the restrictions table.
 * Uses INCI pattern: flex layout with filters on left, actions on right (ml-auto)
 */
export function RestrictionsFilters({
  geographicAreaFilter,
  onGeographicAreaFilterChange,
  applicationFilter,
  onApplicationFilterChange,
  uniqueGeographicAreas,
  uniqueApplications,
  table,
  onAddNew,
  onCopy,
  selectedCount,
}: RestrictionsFiltersProps) {
  // Derive hideable columns using shared hook for Table instance
  const hideableColumns = useHideableColumnsFromTable(table, {
    regulatoryReference: 'Reference',
    dateOfRevision: 'Revised',
    modifiedDate: 'Last Modified',
  })

  return (
    <div className="flex flex-col gap-3 lg:flex-row lg:items-end lg:flex-wrap">
      {/* Geographic Area Filter */}
      {uniqueGeographicAreas.length > 0 && (
        <div className="flex flex-col gap-1 lg:w-[220px]">
          <Select value={geographicAreaFilter} onValueChange={onGeographicAreaFilterChange}>
            <SelectTrigger className="h-9">
              <SelectValue placeholder="Filter by Geographic Area" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="all">All Geographic Areas</SelectItem>
              {uniqueGeographicAreas.map((area) => (
                <SelectItem key={area} value={area}>
                  {area}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
        </div>
      )}

      {/* Application Filter */}
      {uniqueApplications.length > 0 && (
        <div className="flex flex-col gap-1 lg:w-[220px]">
          <Select value={applicationFilter} onValueChange={onApplicationFilterChange}>
            <SelectTrigger className="h-9">
              <SelectValue placeholder="Filter by Application" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="all">All Applications</SelectItem>
              {uniqueApplications.map((app) => (
                <SelectItem key={app} value={app}>
                  {app}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
        </div>
      )}

      {/* Action Buttons - Right corner with ml-auto */}
      <div className="flex gap-2 lg:ml-auto">
        {/* Column Visibility Selector - only shows hideable columns */}
        <ColumnVisibilityControl
          columnVisibility={table.getState().columnVisibility}
          onColumnVisibilityChange={(vis) => table.setColumnVisibility(vis)}
          hideableColumns={hideableColumns}
        />

        {/* Copy Button */}
        <Button
          onClick={onCopy}
          variant="default"
          size="sm"
          className="gap-2"
          disabled={selectedCount === 0}
          title={selectedCount === 0 ? "Select restrictions to copy" : ""}
        >
          <Copy className="h-4 w-4" />
          Copy to Other Substances ({selectedCount})
        </Button>

        {/* Add Restriction Button */}
        <Button onClick={onAddNew} size="sm" className="gap-2">
          <Plus className="h-4 w-4" />
          Add Restriction
        </Button>
      </div>
    </div>
  )
}
