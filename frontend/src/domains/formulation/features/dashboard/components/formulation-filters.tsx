"use client"

import * as React from "react"
import { Plus } from "lucide-react"
import type { VisibilityState, ColumnDef } from "@tanstack/react-table"
import { Label } from "@/shared/ui/label"
import { Button } from "@/shared/ui/button"
import { ColumnVisibilityControl } from "@/shared/components"
import { SearchWithOperator } from "@/shared/components/filters/search-with-operator"
import { useHideableColumns } from "@/shared/hooks"

interface FormulationFiltersProps {
  searchTerm: string
  onSearchChange: (value: string) => void
  textOperator: "STARTS_WITH" | "CONTAINS"
  onTextOperatorChange: (value: "STARTS_WITH" | "CONTAINS") => void
  onCreateClick?: () => void
  columnVisibility: VisibilityState
  onColumnVisibilityChange: (visibility: VisibilityState) => void
  columns: ColumnDef<any>[]
}

export function FormulationFilters({
  searchTerm,
  onSearchChange,
  textOperator,
  onTextOperatorChange,
  onCreateClick,
  columnVisibility,
  onColumnVisibilityChange,
  columns,
}: FormulationFiltersProps) {
  const hideableColumns = useHideableColumns(columns, {
    description: "Description",
    modifiedDate: "Last Modified",
  })

  return (
    <div className="flex flex-col gap-3 lg:flex-row lg:items-end lg:flex-wrap">
      {/* Search with Operator Toggle */}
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
          ariaLabel="Global Formulation search"
        />
      </div>

      {/* Action Buttons */}
      <div className="flex gap-2 lg:ml-auto">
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
