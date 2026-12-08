"use client"

import * as React from "react"
import { Plus } from "lucide-react"
import type { VisibilityState, ColumnDef } from "@tanstack/react-table"
import { Button } from "@/shared/ui/button"
import { Label } from "@/shared/ui/label"
import { SearchWithOperator } from "@/shared/components/filters/search-with-operator"
import { ColumnVisibilityControl } from "@/shared/components"
import { useHideableColumns } from "@/shared/hooks"

interface ImpuritiesFiltersProps {
  searchTerm: string
  onSearchChange: (value: string) => void
  textOperator: "STARTS_WITH" | "CONTAINS"
  onTextOperatorChange: (value: "STARTS_WITH" | "CONTAINS") => void
  onCreateClick?: () => void
  columnVisibility: VisibilityState
  onColumnVisibilityChange: (visibility: VisibilityState) => void
  columns: ColumnDef<any>[]
}

export function ImpuritiesFilters({
  searchTerm,
  onSearchChange,
  textOperator,
  onTextOperatorChange,
  onCreateClick,
  columnVisibility,
  onColumnVisibilityChange,
  columns,
}: ImpuritiesFiltersProps) {
  // Derive hideable columns using shared hook
  const hideableColumns = useHideableColumns(columns, {
    casNumbers: 'CAS Numbers',
    restrictionLists: 'Restriction Lists',
    comment: 'Comment',
    modifiedDate: 'Last Modified',
  })

  return (
    <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
      {/* Search Input with Operator Toggle */}
      <div className="flex flex-col gap-1 flex-1 max-w-md">
        <Label className="text-xs uppercase tracking-wide text-muted-foreground">
          Search
        </Label>
        <SearchWithOperator
          value={searchTerm}
          onChange={onSearchChange}
          textOperator={textOperator}
          onTextOperatorChange={onTextOperatorChange}
          placeholder="Search by impurity name or CAS number..."
          ariaLabel="Search impurities"
        />
      </div>

      {/* Actions */}
      <div className="flex items-center gap-2 sm:ml-auto">
        <ColumnVisibilityControl
          columnVisibility={columnVisibility}
          onColumnVisibilityChange={onColumnVisibilityChange}
          hideableColumns={hideableColumns}
        />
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
