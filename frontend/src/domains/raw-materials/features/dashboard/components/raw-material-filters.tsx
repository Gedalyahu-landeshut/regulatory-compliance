"use client"

/**
 * Raw Materials Filters Component
 *
 * Provides search and advanced filtering UI for raw materials list.
 * Uses domain model types from @/domains/raw-materials/models
 *
 * Features:
 * - Global search by commercial name
 * - Advanced filters: site code, material code, status
 * - Group by material toggle (hide duplicates across sites)
 * - Active filter count badge
 * - Clear all filters button
 */

import * as React from "react"
import { Search, X, Filter, Settings2 } from "lucide-react"
import { VisibilityState } from "@tanstack/react-table"
import { Input } from "@/shared/ui/input"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Switch } from "@/shared/ui/switch"
import { Label } from "@/shared/ui/label"
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
  DropdownMenuSeparator,
  DropdownMenuCheckboxItem,
} from "@/shared/ui/dropdown-menu"
import {
  RawMaterialFilterCriteria,
  countActiveFilters,
  type RawMaterialStatus,
} from "@/domains/raw-materials/models"
import type { InternalStatus } from "@/domains/raw-materials/api/internal-statuses"
import { Combobox } from "@/shared/ui/combobox"

interface RawMaterialFiltersProps {
  /**
   * Current filter criteria state
   */
  filters: RawMaterialFilterCriteria

  /**
   * Callback when filters change
   */
  onFiltersChange: (filters: RawMaterialFilterCriteria) => void

  /**
   * Callback when advanced filters are applied
   * Useful for resetting pagination
   */
  onApplyAdvancedFilters?: () => void

  /**
   * Show advanced filters panel by default
   * @default false
   */
  defaultShowAdvanced?: boolean

  /**
   * Whether to offer the "Group by Material" display toggle at all.
   * @default true
   *
   * It is the OPT-OUT for a caller that decides grouping from its own criteria
   * rather than from a user control — `raw-material-search-modal.tsx` ungroups
   * while a raw-material code filter is active, so a switch there would offer a
   * control contradicting the modal's own logic.
   *
   * The switch is rendered only when BOTH `groupByMaterial` and
   * `onGroupByMaterialChange` are supplied as well. That is deliberate: this
   * switch shipped for months with no `onCheckedChange` at all, silently doing
   * nothing, and requiring the pair is what makes that state unreachable rather
   * than merely discouraged.
   */
  enableGrouping?: boolean

  /**
   * Current value of the "Group by Material" toggle.
   *
   * GROUPING IS NOT A FILTER CRITERION and is deliberately NOT part of
   * `RawMaterialFilterCriteria`: it narrows nothing and is never sent to the
   * server — it only decides whether the rows already fetched are collapsed to
   * one per material. The owner holds it as its own state (the dashboard
   * container does), which is why it arrives as a separate prop.
   */
  groupByMaterial?: boolean

  /**
   * Called when the user flips the "Group by Material" toggle.
   *
   * Required together with `groupByMaterial` for the switch to render — see
   * `enableGrouping` above.
   */
  onGroupByMaterialChange?: (groupByMaterial: boolean) => void

  /**
   * Column visibility state (controlled)
   */
  columnVisibility?: VisibilityState

  /**
   * Column visibility change handler
   */
  onColumnVisibilityChange?: (updater: any) => void

  /**
   * Internal statuses for dropdown filter
   */
  internalStatuses?: InternalStatus[]

  /**
   * Whether internal statuses are loading
   */
  isLoadingInternalStatuses?: boolean

  /**
   * Optional action button to render alongside filter buttons (e.g., Create button)
   */
  actionButton?: React.ReactNode
}

/**
 * RawMaterialFilters Component
 *
 * Displays search and filter UI for the raw materials dashboard.
 * Uses helper functions from models for filter management.
 */
export function RawMaterialFilters({
  filters,
  onFiltersChange,
  onApplyAdvancedFilters,
  defaultShowAdvanced = false,
  enableGrouping = true,
  groupByMaterial,
  onGroupByMaterialChange,
  columnVisibility,
  onColumnVisibilityChange,
  internalStatuses = [],
  isLoadingInternalStatuses = false,
  actionButton,
}: RawMaterialFiltersProps) {
  // Auto-open the panel when any advanced filter is already active (e.g. returning from navigation)
  const hasAdvancedFiltersActive =
    !!(filters.siteCode || filters.supplierCode || filters.rawMaterialCode || filters.internalStatusCode ||
      (filters.status && filters.status !== "all"))
  const [showAdvancedFilters, setShowAdvancedFilters] = React.useState(
    defaultShowAdvanced || hasAdvancedFiltersActive
  )
  const [localSearchTerm, setLocalSearchTerm] = React.useState(filters.searchTerm || "")

  // Local state for advanced filters (not applied until user clicks "Apply Filters")
  const [localFilters, setLocalFilters] = React.useState({
    siteCode: filters.siteCode || "",
    supplierCode: filters.supplierCode || "",
    rawMaterialCode: filters.rawMaterialCode || "",
    status: filters.status === "all" ? "" : (filters.status || ""),
    internalStatusCode: filters.internalStatusCode || "",
  })

  // Count active filters (excluding search and grouping)
  const activeFilterCount = countActiveFilters(filters)

  /**
   * Sync local state when filters change externally
   * (e.g., when clearing filters from action bar)
   */
  React.useEffect(() => {
    setLocalSearchTerm(filters.searchTerm || "")
    setLocalFilters({
      siteCode: filters.siteCode || "",
      supplierCode: filters.supplierCode || "",
      rawMaterialCode: filters.rawMaterialCode || "",
      status: filters.status === "all" ? "" : (filters.status || ""),
      internalStatusCode: filters.internalStatusCode || "",
    })
  }, [filters.searchTerm, filters.siteCode, filters.supplierCode, filters.rawMaterialCode, filters.status, filters.internalStatusCode])

  /**
   * Debounced search: delay 300ms before calling onFiltersChange
   * This prevents excessive API calls while user is typing
   */
  React.useEffect(() => {
    const debounceTimer = setTimeout(() => {
      if (localSearchTerm !== (filters.searchTerm || "")) {
        onFiltersChange({ ...filters, searchTerm: localSearchTerm || undefined })
      }
    }, 300)

    return () => clearTimeout(debounceTimer)
  }, [localSearchTerm, filters, onFiltersChange])

  /**
   * Clear all filters except search
   */
  const handleClearFilters = () => {
    onFiltersChange({
      searchTerm: filters.searchTerm,
      siteCode: null,
      supplierCode: null,
      rawMaterialCode: null,
      status: "all",
      internalStatusCode: null,
    })
  }

  /**
   * Update local search term state (for immediate UI feedback)
   * Debouncing is handled by the useEffect above
   */
  const handleSearchChange = (searchTerm: string) => {
    setLocalSearchTerm(searchTerm)
  }

  /**
   * Update local filter values (not applied yet)
   */
  const handleLocalSiteCodeChange = (value: string) => {
    setLocalFilters({ ...localFilters, siteCode: value })
  }

  const handleLocalSupplierCodeChange = (value: string) => {
    setLocalFilters({ ...localFilters, supplierCode: value })
  }

  const handleLocalRawMaterialCodeChange = (value: string) => {
    setLocalFilters({ ...localFilters, rawMaterialCode: value })
  }

  const handleLocalStatusChange = (value: string) => {
    setLocalFilters({ ...localFilters, status: value })
  }

  const handleLocalInternalStatusCodeChange = (value: string) => {
    setLocalFilters({ ...localFilters, internalStatusCode: value })
  }

  /**
   * Apply advanced filters (combined with existing search term)
   */
  const handleApplyFilters = () => {
    onFiltersChange({
      ...filters,
      siteCode: localFilters.siteCode || null,
      supplierCode: localFilters.supplierCode || null,
      rawMaterialCode: localFilters.rawMaterialCode || null,
      status: (localFilters.status || "all") as RawMaterialStatus | "all",
      internalStatusCode: localFilters.internalStatusCode || null,
    })
    // Notify parent to reset pagination
    onApplyAdvancedFilters?.()
  }

  return (
    <div className="space-y-3">
      {/* Main Row: Search + Buttons */}
      <div className="flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
        {/* Global Search */}
        <div className="relative flex w-full lg:max-w-xl">
          <Search
            className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground"
            aria-hidden
          />
          <Input
            value={localSearchTerm}
            onChange={(e) => handleSearchChange(e.target.value)}
            placeholder="Search by commercial name..."
            className="w-full rounded-md border border-slate-200 pl-9"
            aria-label="Search raw materials by name"
          />
        </div>

        {/* Action Buttons */}
        <div className="flex items-center gap-2">
          {/* Column Visibility Toggle */}
          {onColumnVisibilityChange && (
            <DropdownMenu>
              <DropdownMenuTrigger asChild>
                <Button variant="outline" size="default" className="gap-2">
                  <Settings2 className="h-4 w-4" />
                  Columns
                </Button>
              </DropdownMenuTrigger>
              <DropdownMenuContent align="end" className="w-48">
                <div className="px-2 py-1.5">
                  <p className="text-xs font-medium text-slate-600">Show/Hide Columns</p>
                </div>
                <DropdownMenuSeparator />
                <DropdownMenuCheckboxItem
                  checked={columnVisibility?.commercialName !== false}
                  onCheckedChange={(value) =>
                    onColumnVisibilityChange((prev: any) => ({
                      ...prev,
                      commercialName: value,
                    }))
                  }
                >
                  Commercial Name
                </DropdownMenuCheckboxItem>
                <DropdownMenuCheckboxItem
                  checked={columnVisibility?.siteCode !== false}
                  onCheckedChange={(value) =>
                    onColumnVisibilityChange((prev: any) => ({
                      ...prev,
                      siteCode: value,
                    }))
                  }
                >
                  Site Code
                </DropdownMenuCheckboxItem>
                <DropdownMenuCheckboxItem
                  checked={columnVisibility?.rawMaterialCode !== false}
                  onCheckedChange={(value) =>
                    onColumnVisibilityChange((prev: any) => ({
                      ...prev,
                      rawMaterialCode: value,
                    }))
                  }
                >
                  Raw Material Code
                </DropdownMenuCheckboxItem>
                <DropdownMenuCheckboxItem
                  checked={columnVisibility?.internalStatusName !== false}
                  onCheckedChange={(value) =>
                    onColumnVisibilityChange((prev: any) => ({
                      ...prev,
                      internalStatusName: value,
                    }))
                  }
                >
                  Status
                </DropdownMenuCheckboxItem>
              </DropdownMenuContent>
            </DropdownMenu>
          )}

          {/* Advanced Filters Toggle */}
          <Button
            variant={showAdvancedFilters ? "default" : "outline"}
            size="default"
            onClick={() => setShowAdvancedFilters(!showAdvancedFilters)}
            className="gap-2"
          >
            <Filter className="h-4 w-4" />
            Advanced Filters
            {activeFilterCount > 0 && (
              <Badge variant="secondary" className="ml-1 px-1.5 py-0.5 text-xs">
                {activeFilterCount}
              </Badge>
            )}
          </Button>

          {/* Action Button (e.g., Create) */}
          {actionButton}
        </div>
      </div>

      {/* Advanced Filters Panel */}
      {showAdvancedFilters && (
        <div className="rounded-lg border border-slate-200 bg-slate-50 p-4 space-y-3 animate-in fade-in-50 slide-in-from-top-2 duration-200">
          <div className="flex items-center justify-between">
            <h3 className="text-sm font-semibold text-slate-700">Advanced Filters</h3>
            {activeFilterCount > 0 && (
              <Button
                variant="ghost"
                size="sm"
                onClick={handleClearFilters}
                className="h-8 gap-1 text-xs"
              >
                <X className="h-3 w-3" />
                Clear All
              </Button>
            )}
          </div>

          <div className="space-y-3">
            {/* Filter Inputs Grid */}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
              {/* Site Code Filter */}
              <div className="space-y-1.5">
                <label className="text-xs font-medium text-slate-600">Site</label>
                <Input
                  value={localFilters.siteCode}
                  onChange={(e) => handleLocalSiteCodeChange(e.target.value)}
                  placeholder="e.g., SITE-A, PAR, LYO"
                  className="w-full"
                  aria-label="Filter by site code"
                />
              </div>

              {/* Supplier Code Filter */}
              <div className="space-y-1.5">
                <label className="text-xs font-medium text-slate-600">Supplier</label>
                <Input
                  value={localFilters.supplierCode}
                  onChange={(e) => handleLocalSupplierCodeChange(e.target.value)}
                  placeholder="e.g., SUP-001, SUPPLIER-A"
                  className="w-full"
                  aria-label="Filter by supplier"
                />
              </div>

              {/* Raw Material Code Filter */}
              <div className="space-y-1.5">
                <label className="text-xs font-medium text-slate-600">Raw Material Code</label>
                <Input
                  value={localFilters.rawMaterialCode}
                  onChange={(e) => handleLocalRawMaterialCodeChange(e.target.value)}
                  placeholder="e.g., PAINT, RM-001"
                  className="w-full"
                  aria-label="Filter by raw material code"
                />
              </div>

              {/* Internal Status Filter (Dropdown) */}
              <div className="space-y-1.5">
                <label className="text-xs font-medium text-slate-600">Internal Status</label>
                <Combobox
                  options={internalStatuses.map((status) => ({
                    label: status.code,
                    value: status.code,
                    active: status.active,
                  }))}
                  value={localFilters.internalStatusCode}
                  onValueChange={handleLocalInternalStatusCodeChange}
                  placeholder={isLoadingInternalStatuses ? "Loading..." : "Select status..."}
                  searchPlaceholder="Search statuses..."
                  emptyText="No status found"
                  disabled={isLoadingInternalStatuses}
                />
              </div>
            </div>

            {/* Apply Filters Button */}
            <div className="flex gap-2 pt-2">
              <Button
                onClick={handleApplyFilters}
                className="gap-2"
                size="sm"
              >
                <Search className="h-4 w-4" />
                Apply Filters
              </Button>
            </div>

            {/* Group by Material Toggle — a DISPLAY option, not a filter.
                It therefore applies on the spot rather than waiting for "Apply
                Filters" above (there is nothing to re-query: the toggle only
                decides whether the rows already fetched are collapsed to one
                per material), and it is caption-free.

                THE OLD `checked` / `disabled` / "Grouping disabled (searching
                by code)" TRIO KEYED ON THE SITE CODE, which was never the right
                signal — filtering to one site makes grouping a no-op, not a
                hazard — and the switch had no `onCheckedChange` at all, so none
                of it could move. The badge is GONE rather than re-pointed: no
                condition here can make it true now, and a caption that cannot
                fire is the same defect in a different shape. A caller that
                genuinely must force grouping off (the search modal, while a
                per-site raw-material code filter is active) opts out of the
                whole control with `enableGrouping={false}` instead of being
                shown a switch that disagrees with the table. */}
            {enableGrouping && groupByMaterial !== undefined && onGroupByMaterialChange !== undefined && (
              <div className="flex items-center space-x-2 pt-2 border-t border-slate-200">
                <Switch
                  id="group-by-material"
                  checked={groupByMaterial}
                  onCheckedChange={onGroupByMaterialChange}
                  aria-label="Group by material name"
                />
                <Label
                  htmlFor="group-by-material"
                  className="text-sm font-medium text-slate-700 cursor-pointer"
                >
                  Group by Material (hide duplicate sites)
                </Label>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  )
}
