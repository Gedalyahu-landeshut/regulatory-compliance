"use client"

import * as React from "react"
import { Plus, X } from "lucide-react"
import type { VisibilityState, ColumnDef } from "@tanstack/react-table"
import { COMPANY_TYPES, type CompanyType } from "@/domains/companies/types"
import { Label } from "@/shared/ui/label"
import { Button } from "@/shared/ui/button"
import { ColumnVisibilityControl } from "@/shared/components"
import { SearchWithOperator } from "@/shared/components/filters/search-with-operator"
import { MultiCombobox } from "@/shared/ui/multi-combobox"
import { useHideableColumns } from "@/shared/hooks"

interface CompaniesFiltersProps {
  searchTerm: string
  onSearchChange: (value: string) => void
  textOperator: "STARTS_WITH" | "CONTAINS"
  onTextOperatorChange: (value: "STARTS_WITH" | "CONTAINS") => void
  selectedTypes: CompanyType[]
  onSelectedTypesChange: (value: CompanyType[]) => void
  onResetFilters: () => void
  onCreateClick?: () => void
  columnVisibility: VisibilityState
  onColumnVisibilityChange: (visibility: VisibilityState) => void
  columns: ColumnDef<CompaniesFiltersColumnType>[]
}

type CompaniesFiltersColumnType = any

const COMPANY_TYPE_OPTIONS = COMPANY_TYPES.map((t) => ({
  value: t,
  label: t,
}))

export function CompaniesFilters({
  searchTerm,
  onSearchChange,
  textOperator,
  onTextOperatorChange,
  selectedTypes,
  onSelectedTypesChange,
  onResetFilters,
  onCreateClick,
  columnVisibility,
  onColumnVisibilityChange,
  columns,
}: CompaniesFiltersProps) {
  const hideableColumns = useHideableColumns(columns, {
    companyCode: "Code",
    companyTypes: "Types",
    web: "Web",
    subsidiaryOfName: "Parent Company",
    modifiedDate: "Last Modified",
  })

  const hasActiveFilters = searchTerm.trim().length > 0 || selectedTypes.length > 0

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
          ariaLabel="Global Companies search"
        />
      </div>

      {/* Company Types Filter */}
      <div className="flex flex-col gap-1 lg:w-[260px]">
        <Label className="text-xs uppercase tracking-wide text-muted-foreground">
          Types
        </Label>
        <MultiCombobox
          options={COMPANY_TYPE_OPTIONS}
          value={selectedTypes}
          onValueChange={(values) => onSelectedTypesChange(values as CompanyType[])}
          placeholder="Filter by type..."
          searchPlaceholder="Search types..."
          emptyText="No types found."
        />
      </div>

      {/* Action Buttons */}
      <div className="flex gap-2 lg:ml-auto">
        {hasActiveFilters && (
          <Button
            variant="ghost"
            size="sm"
            onClick={onResetFilters}
            className="gap-1.5 text-muted-foreground"
          >
            <X className="h-3.5 w-3.5" />
            Reset
          </Button>
        )}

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
