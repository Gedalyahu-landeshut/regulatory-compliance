// src/domains/formulation/features/formulas/components/formulas-filters.tsx
"use client"

import * as React from "react"
import type { Brand, ProjectSummary, TeamMember } from
  "@/domains/formulation/features/projects/types"
import type { Variant } from "@/domains/formulation/features/variants/types"
import { SearchInput } from "@/shared/components/search-input"
import { Button } from "@/shared/ui/button"
import { Combobox } from "@/shared/ui/combobox"
import { Label } from "@/shared/ui/label"
import { Switch } from "@/shared/ui/switch"
import type { FormulaFilters, FormulaStatusRef, IndustrialSite } from "../types"

interface FormulasFiltersProps {
  filters: FormulaFilters
  onChange: (next: FormulaFilters) => void
  onReset: () => void
  variants: Variant[]
  projects: ProjectSummary[]
  brands: Brand[]
  sites: IndustrialSite[]
  teamMembers: TeamMember[]
  /** Admin-managed statuses (§4.1), fetched as reference data — not hardcoded. */
  statuses: FormulaStatusRef[]
  totalLabel: string
}

export function FormulasFilters({
  filters, onChange, onReset, variants, projects, brands, sites, teamMembers, statuses, totalLabel,
}: FormulasFiltersProps) {
  const set = <K extends keyof FormulaFilters>(key: K, value: FormulaFilters[K]) =>
    onChange({ ...filters, [key]: value })

  const projectsById = React.useMemo(
    () => new Map(projects.map((p) => [p.id, p])),
    [projects],
  )

  // Narrow the Variant list to the selected Project. With no project selected
  // this stays the full cross-project list — on a filter bar "no project" means
  // "all projects", not "nothing to choose from".
  const variantOptions = React.useMemo(() => {
    const scoped = filters.projectId
      ? variants.filter((v) => v.projectId === filters.projectId)
      : variants
    return scoped.map((v) => ({
      value: v.id,
      label: `${v.code} · ${v.name}`,
      // Variant names repeat across projects, so the parent project disambiguates
      // them. Combobox searches `description` alongside `label`.
      description: projectsById.get(v.projectId)?.name ?? undefined,
    }))
  }, [variants, filters.projectId, projectsById])

  return (
    <div className="flex flex-wrap items-center gap-2 border-b border-slate-200 bg-white px-7 py-3">
      <div className="w-[280px]">
        <SearchInput
          value={filters.search}
          onChange={(v) => set("search", v)}
          placeholder="Search by formula, variant or project code / name…"
        />
      </div>
      <div className="h-5 w-px bg-slate-200" />
      <Combobox
        value={filters.projectId ?? ""}
        onValueChange={(v) => set("projectId", v || null)}
        className="w-[190px]"
        placeholder="All projects"
        emptyText="No projects"
        // The label carries both code and name, and Combobox filters on the
        // label, so typing either one matches.
        options={projects.map((p) => ({ value: p.id, label: `${p.code} · ${p.name}` }))}
      />
      <Combobox
        value={filters.variantId ?? ""}
        onValueChange={(v) => set("variantId", v || null)}
        className="w-[190px]"
        placeholder="All variants"
        emptyText="No variants"
        options={variantOptions}
      />
      <Combobox
        value={filters.brandId ?? ""}
        onValueChange={(v) => set("brandId", v || null)}
        className="w-[150px]"
        placeholder="All brands"
        emptyText="No brands"
        options={brands.map((b) => ({ value: b.id, label: b.name }))}
      />
      <Combobox
        value={filters.status ?? ""}
        onValueChange={(v) => set("status", v || null)}
        className="w-[180px]"
        placeholder="All statuses"
        emptyText="No statuses"
        options={statuses.map((s) => ({ value: s.code, label: s.label }))}
      />
      <Combobox
        value={filters.industrialSiteId ?? ""}
        onValueChange={(v) => set("industrialSiteId", v || null)}
        className="w-[160px]"
        placeholder="All sites"
        emptyText="No sites"
        options={sites.map((s) => ({ value: s.id, label: s.name, active: s.active }))}
      />
      <Combobox
        value={filters.formulatorId ?? ""}
        onValueChange={(v) => set("formulatorId", v || null)}
        className="w-[170px]"
        placeholder="All formulators"
        emptyText="No formulators"
        options={teamMembers.map((m) => ({ value: m.id, label: m.name }))}
      />
      <div className="flex items-center gap-2 rounded-md border border-slate-200 px-2.5 py-1.5">
        <Switch
          id="premix-only"
          checked={filters.premixOnly}
          onCheckedChange={(checked) => set("premixOnly", checked)}
        />
        <Label htmlFor="premix-only" className="cursor-pointer text-[12px] text-slate-600">
          Pre-mix only
        </Label>
      </div>
      <Button variant="ghost" size="sm" onClick={onReset} className="text-[12px]">
        Reset
      </Button>
      <div className="ml-auto text-[12px] text-slate-500">{totalLabel}</div>
    </div>
  )
}
