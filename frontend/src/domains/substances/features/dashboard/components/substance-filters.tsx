"use client"

import * as React from "react"
import { Plus, X } from "lucide-react"
import type { VisibilityState, ColumnDef } from "@tanstack/react-table"
import { Button } from "@/shared/ui/button"
import { Label } from "@/shared/ui/label"
import { MultiCombobox } from "@/shared/ui/multi-combobox"
import { ColumnVisibilityControl } from "@/shared/components"
import { SearchWithOperator } from "@/shared/components/filters/search-with-operator"
import { useSubstanceFilterOptions } from "@/domains/substances/hooks/use-substance-filter-options"
import { useHideableColumns } from "@/shared/hooks"

interface SubstanceFiltersProps {
  searchTerm: string
  onSearchChange: (value: string) => void
  textOperator: "STARTS_WITH" | "CONTAINS"
  onTextOperatorChange: (value: "STARTS_WITH" | "CONTAINS") => void
  selectedFamilies: string[]
  onSelectedFamiliesChange: (value: string[]) => void
  columnVisibility: VisibilityState
  onColumnVisibilityChange: (visibility: VisibilityState) => void
  columns: ColumnDef<any>[]
  onCreateNew: () => void
  onResetFilters: () => void
}

export function SubstanceFilters({
  searchTerm,
  onSearchChange,
  textOperator,
  onTextOperatorChange,
  selectedFamilies,
  onSelectedFamiliesChange,
  columnVisibility,
  onColumnVisibilityChange,
  columns,
  onCreateNew,
  onResetFilters,
}: SubstanceFiltersProps) {
  // Fetch filter options from backend
  const { options, loading } = useSubstanceFilterOptions()

  const hasActiveFilters =
    searchTerm ||
    selectedFamilies.length > 0

  // Transform options to MultiCombobox format (value/label)
  // No useMemo needed - transformation is cheap and prevents infinite re-render loops
  const familyOptions = options.families.map((family) => ({
    value: family.id,
    label: family.name,
  }))

  // Derive hideable columns using shared hook
  const hideableColumns = useHideableColumns(columns, {
    class: 'Class',
    functions: 'Functions',
    modifiedDate: 'Last Modified',
  })

  return (
    <div className="flex flex-col gap-4">
      {/* Filters and Actions Row */}
      <div className="flex flex-col gap-4 lg:flex-row lg:items-end lg:gap-2">
        {/* Search Input with Operator Toggle */}
        <div className="space-y-2 flex-1">
          <Label className="font-medium">Search</Label>
          <SearchWithOperator
            value={searchTerm}
            onChange={onSearchChange}
            textOperator={textOperator}
            onTextOperatorChange={onTextOperatorChange}
            placeholder="Name, CAS..."
            ariaLabel="Search substances"
          />
        </div>

        {/* Families Filter */}
        <div className="space-y-2 flex-1">
          <Label className="font-medium">
            Families {selectedFamilies.length > 0 && `(${selectedFamilies.length})`}
          </Label>
          <MultiCombobox
            options={familyOptions}
            value={selectedFamilies}
            onValueChange={onSelectedFamiliesChange}
            placeholder={loading ? "Loading..." : "Select..."}
            searchPlaceholder="Search..."
            disabled={loading}
          />
        </div>

        {/* Actions */}
        <div className="flex items-center gap-2 flex-shrink-0">
          <ColumnVisibilityControl
            columnVisibility={columnVisibility}
            onColumnVisibilityChange={onColumnVisibilityChange}
            hideableColumns={hideableColumns}
          />
          <Button onClick={onCreateNew} className="gap-2">
            <Plus className="h-4 w-4" />
            Create
          </Button>
          {hasActiveFilters && (
            <Button
              variant="outline"
              onClick={onResetFilters}
              className="gap-2"
            >
              <X className="h-4 w-4" />
              Clear
            </Button>
          )}
        </div>
      </div>
    </div>
  )
}
