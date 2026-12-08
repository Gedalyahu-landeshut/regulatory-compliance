// src/domains/formulation/features/variants/components/variants-filters.tsx
"use client"

import * as React from "react"
import { SearchInput } from "@/shared/components/search-input"
import { Combobox } from "@/shared/ui/combobox"
import type { Brand, ProjectSummary, ProductType } from
  "@/domains/formulation/features/projects/types"
import { AdvancedVariantFiltersPopover } from "./advanced-variant-filters-popover"
import type { VariantFilters } from "../types"

interface Props {
  filters: VariantFilters
  onChange: (next: VariantFilters) => void
  onReset: () => void
  projects: ProjectSummary[]
  brands: Brand[]
  // No `teamMembers`: the formulator combobox they populated is gone (see the
  // note in the body below), and nothing else here needs them.
  productTypes: ProductType[]
  totalLabel: string
  lockedProjectId?: string | null
}

export function VariantsFilters({
  filters, onChange, onReset, projects, brands, productTypes, totalLabel, lockedProjectId,
}: Props) {
  const set = <K extends keyof VariantFilters>(k: K, v: VariantFilters[K]) =>
    onChange({ ...filters, [k]: v })

  return (
    <div className="flex flex-wrap items-center gap-2 border-b border-slate-200 bg-white px-7 py-3">
      <div className="w-[260px]">
        <SearchInput
          value={filters.search}
          onChange={(v) => set("search", v)}
          placeholder="Search by variant name or code…"
        />
      </div>
      <div className="h-5 w-px bg-slate-200" />
      {!lockedProjectId ? (
        <Combobox
          value={filters.projectId ?? ""}
          onValueChange={(v) => set("projectId", v || null)}
          className="w-[180px]"
          placeholder="All projects"
          emptyText="No projects"
          options={projects.map((p) => ({ value: p.id, label: `${p.code} · ${p.name}` }))}
        />
      ) : null}
      {/* MP-693 removed TWO filters here, both for the same reason — they
          matched nothing, so any selection emptied the list:
            - formula status: the Formulas list answers that question better.
            - formulator: `Variant.formulatorId` was hard-stubbed to "" (the
              field itself is now deleted). It may return once a real variant ->
              project-team relation exists.
          Neither must come back as a filter or as a sort before it has a
          real source. */}
      <Combobox
        value={filters.brandId ?? ""}
        onValueChange={(v) => set("brandId", v || null)}
        className="w-[150px]"
        placeholder="All brands"
        emptyText="No brands"
        options={brands.map((b) => ({ value: b.id, label: b.name }))}
      />
      <AdvancedVariantFiltersPopover
        filters={filters}
        onChange={onChange}
        productTypes={productTypes}
      />
      <button
        type="button"
        onClick={onReset}
        className="text-[12px] text-slate-500 hover:text-slate-900"
      >
        Reset
      </button>
      <div className="ml-auto text-[12px] text-slate-500">{totalLabel}</div>
    </div>
  )
}
