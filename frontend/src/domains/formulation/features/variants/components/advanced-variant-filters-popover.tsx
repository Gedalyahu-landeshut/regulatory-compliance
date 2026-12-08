// src/domains/formulation/features/variants/components/advanced-variant-filters-popover.tsx
"use client"

import * as React from "react"
import { Settings2 } from "lucide-react"
import { Popover, PopoverContent, PopoverTrigger } from "@/shared/ui/popover"
import { Button } from "@/shared/ui/button"
import { Combobox } from "@/shared/ui/combobox"
import { Input } from "@/shared/ui/input"
import type { ProductType } from "@/domains/formulation/features/projects/types"
import type { VariantFilters } from "../types"

interface Props {
  filters: VariantFilters
  onChange: (next: VariantFilters) => void
  productTypes: ProductType[]
}

export function AdvancedVariantFiltersPopover({ filters, onChange, productTypes }: Props) {
  const activeCount =
    (filters.productTypeId ? 1 : 0) +
    (filters.lastModifiedFrom ? 1 : 0) +
    (filters.lastModifiedTo ? 1 : 0)
  return (
    <Popover>
      <PopoverTrigger asChild>
        <Button variant="outline" size="sm" className="h-8 gap-1.5">
          <Settings2 className="h-3.5 w-3.5" />
          Advanced{activeCount > 0 ? ` · ${activeCount}` : ""}
        </Button>
      </PopoverTrigger>
      <PopoverContent align="end" className="w-72 space-y-3 p-3">
        <div className="space-y-1">
          <label className="text-[11px] font-semibold uppercase tracking-wide text-slate-500">
            Product type
          </label>
          <Combobox
            value={filters.productTypeId ?? ""}
            onValueChange={(v) => onChange({ ...filters, productTypeId: v || null })}
            className="w-full"
            placeholder="All product types"
            emptyText="No product types"
            options={productTypes.map((p) => ({ value: p.id, label: p.name }))}
          />
        </div>
        <div className="grid grid-cols-2 gap-2">
          <div className="space-y-1">
            <label className="text-[11px] font-semibold uppercase tracking-wide text-slate-500">From</label>
            <Input
              type="date"
              value={filters.lastModifiedFrom ?? ""}
              onChange={(e) => onChange({ ...filters, lastModifiedFrom: e.target.value || null })}
            />
          </div>
          <div className="space-y-1">
            <label className="text-[11px] font-semibold uppercase tracking-wide text-slate-500">To</label>
            <Input
              type="date"
              value={filters.lastModifiedTo ?? ""}
              onChange={(e) => onChange({ ...filters, lastModifiedTo: e.target.value || null })}
            />
          </div>
        </div>
      </PopoverContent>
    </Popover>
  )
}
