// src/domains/formulation/features/projects/components/all-projects-filters.tsx
"use client"

import * as React from "react"
import { SearchInput } from "@/shared/components/search-input"
import { Combobox } from "@/shared/ui/combobox"
import { MultiCombobox } from "@/shared/ui/multi-combobox"
import type {
  Brand,
  Lab,
  ProductType,
  ProjectFilters,
  ProjectStatus,
  Subcontractor,
  TeamMember,
} from "../types"
import { AdvancedFiltersPopover } from "./advanced-filters-popover"

interface AllProjectsFiltersProps {
  filters: ProjectFilters
  onFiltersChange: React.Dispatch<React.SetStateAction<ProjectFilters>>
  brands: Brand[]
  labs: Lab[]
  productTypes: ProductType[]
  subcontractors: Subcontractor[]
  teamMembers: TeamMember[]
  statuses: ProjectStatus[]
  resultLabel: string
  /**
   * Hide the "All team members" filter. Used by the My Work tab (MP-642), whose list is
   * already scoped to the current user, so filtering by team member there is redundant.
   */
  hideTeamMemberFilter?: boolean
}

export function AllProjectsFilters({
  filters,
  onFiltersChange,
  brands,
  labs,
  productTypes,
  subcontractors,
  teamMembers,
  statuses,
  resultLabel,
  hideTeamMemberFilter = false,
}: AllProjectsFiltersProps) {
  const statusOptions = statuses.map((s) => ({
    value: s.id,
    label: s.name,
  }))
  const brandOptions = brands.map((b) => ({ value: b.id, label: b.name }))
  const teamOptions = teamMembers.map((t) => ({ value: t.id, label: t.name }))
  const subcontractorOptions = subcontractors.map((s) => ({
    value: s.id,
    label: s.name,
  }))

  return (
    <div className="flex flex-wrap items-center gap-2">
      <SearchInput
        value={filters.search}
        onChange={(v) =>
          onFiltersChange((prev) => ({ ...prev, search: v }))
        }
        placeholder="Search projects…"
        ariaLabel="Search projects"
        className="w-56"
      />

      <MultiCombobox
        options={statusOptions}
        value={filters.statusIds}
        onValueChange={(values) =>
          onFiltersChange((prev) => ({
            ...prev,
            statusIds: values,
          }))
        }
        placeholder="All statuses"
        emptyText="No statuses"
        className="w-36"
      />

      <Combobox
        options={brandOptions}
        value={filters.brandId ?? ""}
        onValueChange={(v) =>
          onFiltersChange((prev) => ({ ...prev, brandId: v || null }))
        }
        placeholder="All brands"
        emptyText="No brands found"
        className="w-36"
      />

      {!hideTeamMemberFilter && (
        <Combobox
          options={teamOptions}
          value={filters.teamMemberId ?? ""}
          onValueChange={(v) =>
            onFiltersChange((prev) => ({ ...prev, teamMemberId: v || null }))
          }
          placeholder="All team members"
          emptyText="No team members"
          className="w-44"
        />
      )}

      <Combobox
        options={subcontractorOptions}
        value={filters.subcontractorId ?? ""}
        onValueChange={(v) =>
          onFiltersChange((prev) => ({ ...prev, subcontractorId: v || null }))
        }
        placeholder="All subcontractors"
        emptyText="No subcontractors found"
        className="w-44"
      />

      <AdvancedFiltersPopover
        filters={filters}
        onFiltersChange={onFiltersChange}
        labs={labs}
        productTypes={productTypes}
      />

      <div className="ml-auto text-xs text-slate-500">{resultLabel}</div>
    </div>
  )
}
