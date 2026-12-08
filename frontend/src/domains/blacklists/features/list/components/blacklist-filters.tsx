"use client"

import * as React from "react"
import { Plus } from "lucide-react"
import type { VisibilityState, ColumnDef } from "@tanstack/react-table"
import { Label } from "@/shared/ui/label"
import { Button } from "@/shared/ui/button"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { ColumnVisibilityControl } from "@/shared/components"
import { SearchWithOperator } from "@/shared/components/filters/search-with-operator"
import { useHideableColumns } from "@/shared/hooks"

interface BlacklistFiltersProps {
  searchTerm: string
  onSearchChange: (value: string) => void
  textOperator: "STARTS_WITH" | "CONTAINS"
  onTextOperatorChange: (value: "STARTS_WITH" | "CONTAINS") => void
  brandFilter: string
  onBrandFilterChange: (value: string) => void
  availableBrands: string[]
  onCreateClick?: () => void
  columnVisibility: VisibilityState
  onColumnVisibilityChange: (visibility: VisibilityState) => void
  columns: ColumnDef<any>[]
}

/**
 * Filter component for the blacklist list view
 *
 * Features:
 * - Global search with text operator toggle (starts with / contains)
 * - Brand filter dropdown
 * - Column visibility control
 * - Create button
 */
export function BlacklistFilters({
  searchTerm,
  onSearchChange,
  textOperator,
  onTextOperatorChange,
  brandFilter,
  onBrandFilterChange,
  availableBrands,
  onCreateClick,
  columnVisibility,
  onColumnVisibilityChange,
  columns,
}: BlacklistFiltersProps) {
  // Derive hideable columns using shared hook
  const hideableColumns = useHideableColumns(columns, {
    brands: "Brands",
    rulesCount: "Rules",
    ruleTypes: "Rule Types",
    lastModified: "Last Modified",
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
          placeholder="Search blacklists by name..."
          ariaLabel="Global blacklist search"
        />
      </div>

      {/* Brand Filter */}
      <div className="flex flex-col gap-1 lg:w-[220px]">
        <Label className="text-xs uppercase tracking-wide text-muted-foreground">
          Filter by Brand
        </Label>
        <Select
          value={brandFilter}
          onValueChange={(value) => {
            if (value === "__all__") {
              onBrandFilterChange("")
            } else {
              onBrandFilterChange(value)
            }
          }}
        >
          <SelectTrigger>
            <SelectValue placeholder="All Brands" />
          </SelectTrigger>
          <SelectContent align="start">
            <SelectItem value="__all__">All Brands</SelectItem>
            {availableBrands.map((brand) => (
              <SelectItem key={brand} value={brand}>
                {brand}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>
      </div>

      {/* Action Buttons */}
      <div className="flex gap-2 lg:ml-auto">
        {/* Column Visibility Toggle */}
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
