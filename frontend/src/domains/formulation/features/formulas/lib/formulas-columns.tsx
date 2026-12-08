// src/domains/formulation/features/formulas/lib/formulas-columns.tsx
import type { ColumnDef } from "@tanstack/react-table"
import type { ProjectSummary } from "@/domains/formulation/features/projects/types"
import type { TeamMember } from "@/domains/formulation/features/projects/types"
import type { Variant } from "@/domains/formulation/features/variants/types"
import { buildSortableHeader, formatRelativeDate } from "@/shared/lib/table-utils"
import { FormulaStatusBadge } from "../components/formula-status-badge"
import { PremixBadge } from "../components/premix-badge"
import type { Formula, FormulaStatusRef, IndustrialSite } from "../types"

export interface FormulaColumnContext {
  variantsById: Map<string, Variant>
  projectsById: Map<string, ProjectSummary>
  sitesById: Map<string, IndustrialSite>
  teamMembersById: Map<string, TeamMember>
  /** Admin-managed statuses (§4.1) — supply each status pill's label and colour. */
  statuses: readonly FormulaStatusRef[]
}

/**
 * Column factory for the formulas list. No actions column — the row itself
 * opens the formula detail page, where every action lives.
 */
export function buildFormulaColumns(ctx: FormulaColumnContext): ColumnDef<Formula>[] {
  return [
    {
      accessorKey: "code",
      id: "code",
      header: buildSortableHeader<Formula>("Code"),
      cell: ({ row }) => (
        <span className="font-mono text-[12px] font-semibold text-slate-900">{row.original.code}</span>
      ),
    },
    {
      accessorKey: "externalCode",
      id: "externalCode",
      header: buildSortableHeader<Formula>("External code"),
      cell: ({ row }) => (
        <span className="font-mono text-[12px] text-slate-500">
          {row.original.externalCode || "—"}
        </span>
      ),
    },
    {
      accessorKey: "name",
      id: "name",
      header: buildSortableHeader<Formula>("Name"),
      cell: ({ row }) => <span className="text-sm">{row.original.name || "—"}</span>,
    },
    {
      id: "variant",
      header: buildSortableHeader<Formula>("Variant"),
      cell: ({ row }) => {
        const variant = ctx.variantsById.get(row.original.variantId)
        if (!variant) return <span className="text-sm text-slate-400">—</span>
        return (
          <span className="text-sm">
            <span className="font-mono text-[11.5px] text-slate-500">{variant.code}</span>
            <span className="ml-1.5 text-slate-700">{variant.name}</span>
          </span>
        )
      },
    },
    {
      id: "project",
      header: buildSortableHeader<Formula>("Project"),
      cell: ({ row }) => {
        const variant = ctx.variantsById.get(row.original.variantId)
        const project = variant ? ctx.projectsById.get(variant.projectId) : undefined
        if (!project) return <span className="text-sm text-slate-400">—</span>
        return (
          <span className="text-sm">
            <span className="font-mono text-[11.5px] text-slate-500">{project.code}</span>
            <span className="ml-1.5 text-slate-700">{project.name}</span>
          </span>
        )
      },
    },
    {
      id: "brand",
      header: buildSortableHeader<Formula>("Brand"),
      cell: ({ row }) => {
        const variant = ctx.variantsById.get(row.original.variantId)
        const project = variant ? ctx.projectsById.get(variant.projectId) : undefined
        return (
          <span className="text-sm text-slate-700">{project?.brandName || "—"}</span>
        )
      },
    },
    {
      id: "site",
      header: buildSortableHeader<Formula>("Site"),
      cell: ({ row }) => (
        <span className="text-sm text-slate-700">
          {ctx.sitesById.get(row.original.industrialSiteId)?.name ?? "—"}
        </span>
      ),
    },
    {
      id: "formulator",
      header: buildSortableHeader<Formula>("Formulator"),
      cell: ({ row }) => (
        <span className="text-sm text-slate-700">
          {ctx.teamMembersById.get(row.original.formulatorId)?.name ?? "—"}
        </span>
      ),
    },
    {
      accessorKey: "status",
      id: "status",
      header: buildSortableHeader<Formula>("Status"),
      cell: ({ row }) => (
        <FormulaStatusBadge status={row.original.status} statuses={ctx.statuses} />
      ),
    },
    {
      accessorKey: "isPremix",
      id: "premix",
      header: buildSortableHeader<Formula>("Pre-mix"),
      cell: ({ row }) =>
        row.original.isPremix ? (
          // The chip lives in `components/premix-badge.tsx` since MP-691, which
          // renders the same marker in the composition grid's suggestions and on
          // a pre-mix row.
          <PremixBadge />
        ) : (
          <span className="text-sm text-slate-300">—</span>
        ),
    },
    {
      accessorKey: "updatedAt",
      id: "updatedAt",
      header: buildSortableHeader<Formula>("Updated"),
      cell: ({ row }) => (
        <span className="text-[12px] text-slate-500">{formatRelativeDate(row.original.updatedAt)}</span>
      ),
    },
  ]
}
