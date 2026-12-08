// src/domains/formulation/features/projects/components/advanced-filters-popover.tsx
"use client"

import * as React from "react"
import { SlidersHorizontal } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Combobox } from "@/shared/ui/combobox"
import { Input } from "@/shared/ui/input"
import { Popover, PopoverContent, PopoverTrigger } from "@/shared/ui/popover"
import { cn } from "@/shared/lib/utils"
import { countAdvancedFilters } from "../lib/project-filters"
import type { Lab, ProductType, ProjectFilters } from "../types"

interface AdvancedFiltersPopoverProps {
  filters: ProjectFilters
  onFiltersChange: React.Dispatch<React.SetStateAction<ProjectFilters>>
  labs: Lab[]
  productTypes: ProductType[]
}

export function AdvancedFiltersPopover({
  filters,
  onFiltersChange,
  labs,
  productTypes,
}: AdvancedFiltersPopoverProps) {
  const count = countAdvancedFilters(filters)

  const labOptions = labs.map((l) => ({ value: l.id, label: l.name }))
  const productTypeOptions = productTypes.map((p) => ({ value: p.id, label: p.name }))

  return (
    <Popover>
      <PopoverTrigger asChild>
        <Button variant="outline" size="sm" className="gap-2">
          <SlidersHorizontal className="h-4 w-4" aria-hidden />
          Advanced
          {count > 0 ? (
            <span className={cn(
              "ml-1 inline-flex h-5 min-w-5 items-center justify-center rounded-full bg-slate-900 px-1.5 text-[11px] font-semibold text-white",
            )}>
              {count}
            </span>
          ) : null}
        </Button>
      </PopoverTrigger>
      <PopoverContent align="end" className="w-80 p-4">
        <div className="space-y-3">
          <div className="space-y-1">
            <label className="text-xs font-semibold uppercase tracking-wide text-slate-500">
              Lab
            </label>
            <Combobox
              options={labOptions}
              value={filters.labId ?? ""}
              onValueChange={(v) =>
                onFiltersChange((prev) => ({ ...prev, labId: v || null }))
              }
              placeholder="All labs"
              emptyText="No labs found"
            />
          </div>

          <div className="space-y-1">
            <label className="text-xs font-semibold uppercase tracking-wide text-slate-500">
              Product type
            </label>
            <Combobox
              options={productTypeOptions}
              value={filters.productTypeId ?? ""}
              onValueChange={(v) =>
                onFiltersChange((prev) => ({ ...prev, productTypeId: v || null }))
              }
              placeholder="All product types"
              emptyText="No product types found"
            />
          </div>

          <div className="space-y-1">
            <label className="text-xs font-semibold uppercase tracking-wide text-slate-500">
              Target launch date
            </label>
            <div className="grid grid-cols-2 gap-2">
              <Input
                type="date"
                value={filters.launchDateFrom ?? ""}
                onChange={(e) =>
                  onFiltersChange((prev) => ({
                    ...prev,
                    launchDateFrom: e.target.value || null,
                  }))
                }
                aria-label="Launch date from"
              />
              <Input
                type="date"
                value={filters.launchDateTo ?? ""}
                onChange={(e) =>
                  onFiltersChange((prev) => ({
                    ...prev,
                    launchDateTo: e.target.value || null,
                  }))
                }
                aria-label="Launch date to"
              />
            </div>
          </div>

          <div className="flex justify-end pt-2">
            <Button
              type="button"
              variant="ghost"
              size="sm"
              onClick={() =>
                onFiltersChange((prev) => ({
                  ...prev,
                  labId: null,
                  productTypeId: null,
                  launchDateFrom: null,
                  launchDateTo: null,
                }))
              }
              disabled={count === 0}
            >
              Clear advanced
            </Button>
          </div>
        </div>
      </PopoverContent>
    </Popover>
  )
}
