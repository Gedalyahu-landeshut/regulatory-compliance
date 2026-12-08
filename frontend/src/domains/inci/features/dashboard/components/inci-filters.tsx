"use client"

import * as React from "react"
import { Plus } from "lucide-react"
import type { VisibilityState, ColumnDef } from "@tanstack/react-table"
import { Label } from "@/shared/ui/label"
import { Button } from "@/shared/ui/button"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/shared/ui/select"
import { ColumnVisibilityControl } from "@/shared/components"
import { SearchWithOperator } from "@/shared/components/filters/search-with-operator"
import { useHideableColumns } from "@/shared/hooks"

interface InciFiltersProps {
  searchTerm: string
  onSearchChange: (value: string) => void
  textOperator: "STARTS_WITH" | "CONTAINS"
  onTextOperatorChange: (value: "STARTS_WITH" | "CONTAINS") => void
  euSourceFilter: string
  onEuSourceFilterChange: (value: string) => void
  usSourceFilter: string
  onUsSourceFilterChange: (value: string) => void
  euSources: string[]
  usSources: string[]
  onCreateClick?: () => void
  columnVisibility: VisibilityState
  onColumnVisibilityChange: (visibility: VisibilityState) => void
  columns: ColumnDef<any>[]
}

export function InciFilters({
  searchTerm,
  onSearchChange,
  textOperator,
  onTextOperatorChange,
  euSourceFilter,
  onEuSourceFilterChange,
  usSourceFilter,
  onUsSourceFilterChange,
  euSources,
  usSources,
  onCreateClick,
  columnVisibility,
  onColumnVisibilityChange,
  columns,
}: InciFiltersProps) {
  // Derive hideable columns using shared hook
  const hideableColumns = useHideableColumns(columns, {
    annexReference: 'Annex Reference',
    usMonograph: 'US Monograph',
    euInventorySource: 'EU Inventory Source',
    usInventorySource: 'US Inventory Source',
    comment: 'Comment',
    modifiedDate: 'Last Modified',
  })

  return (
    <div className="flex flex-col gap-3 lg:flex-row lg:items-end lg:flex-wrap">
      {/* Global Search with Operator Toggle */}
      <div className="flex flex-col gap-1 lg:max-w-md lg:flex-1">
        <Label className="text-xs uppercase tracking-wide text-muted-foreground">
          Search
        </Label>
        <SearchWithOperator
          value={searchTerm}
          onChange={onSearchChange}
          textOperator={textOperator}
          onTextOperatorChange={onTextOperatorChange}
          placeholder="Search across all columns..."
          ariaLabel="Global INCI search"
        />
      </div>

      {/* EU Source Filter */}
      <div className="flex flex-col gap-1 lg:w-[220px]">
        <Label className="text-xs uppercase tracking-wide text-muted-foreground">
          EU Inventory
        </Label>
        <Select
          value={euSourceFilter}
          onValueChange={(value) => {
            if (value === "__all__") {
              onEuSourceFilterChange("")
            } else {
              onEuSourceFilterChange(value)
            }
          }}
        >
          <SelectTrigger>
            <SelectValue placeholder="All" />
          </SelectTrigger>
          <SelectContent align="start">
            <SelectItem value="__all__">All</SelectItem>
            {euSources.map((source) => (
              <SelectItem key={source} value={source}>
                {source}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>
      </div>

      {/* US Source Filter */}
      <div className="flex flex-col gap-1 lg:w-[220px]">
        <Label className="text-xs uppercase tracking-wide text-muted-foreground">
          US Inventory
        </Label>
        <Select
          value={usSourceFilter}
          onValueChange={(value) => {
            if (value === "__all__") {
              onUsSourceFilterChange("")
            } else {
              onUsSourceFilterChange(value)
            }
          }}
        >
          <SelectTrigger>
            <SelectValue placeholder="All" />
          </SelectTrigger>
          <SelectContent align="start">
            <SelectItem value="__all__">All</SelectItem>
            {usSources.map((source) => (
              <SelectItem key={source} value={source}>
                {source}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>
      </div>

      {/* Action Buttons */}
      <div className="flex gap-2 lg:ml-auto">
        {/* Column Visibility Toggle - dynamically derived from columns */}
        <ColumnVisibilityControl
          columnVisibility={columnVisibility}
          onColumnVisibilityChange={onColumnVisibilityChange}
          hideableColumns={hideableColumns}
        />

        {/* Create Button */}
        {onCreateClick && (
          <Button onClick={onCreateClick} className="gap-2">
            <Plus className="h-4 w-4" />
            Create
          </Button>
        )}
      </div>
    </div>
  )
}
