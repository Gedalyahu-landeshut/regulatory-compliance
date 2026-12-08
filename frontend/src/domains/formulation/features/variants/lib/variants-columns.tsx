// src/domains/formulation/features/variants/lib/variants-columns.tsx
"use client"

import * as React from "react"
import Link from "next/link"
import { ColumnDef } from "@tanstack/react-table"
import { ChevronRight } from "lucide-react"
import { formatDistanceToNow } from "date-fns"
import { buildSortableHeader, createActionsColumn } from "@/shared/lib/table-utils"
import { cn } from "@/shared/lib/utils"
import type { Project } from "@/domains/formulation/features/projects/types"
import type { FormulaStatusRef } from "@/domains/formulation/features/formulas/types"
import { LatestFormulaCell } from "../components/latest-formula-cell"
import type { Variant } from "../types"

interface BuildVariantColumnsOptions {
  projectsById: Map<string, Project>
  /** Fetched status reference rows for the Latest-formula pill. */
  statuses: readonly FormulaStatusRef[]
  onEdit: (v: Variant) => void
  onDelete: (v: Variant) => void
}

/**
 * Column factory for the cross-project variants list: expander, Code, Name,
 * Project, Brand, Latest formula, Team, Formulas, Last Modified, Actions.
 * "Latest formula" renders the shared `LatestFormulaCell`, the same component
 * the project Overview table uses, so the two screens cannot drift (MP-693).
 */
export function buildVariantColumns({
  projectsById,
  statuses,
  onEdit,
  onDelete,
}: BuildVariantColumnsOptions): ColumnDef<Variant>[] {
  return [
    {
      id: "expander",
      header: "",
      size: 36,
      enableSorting: false,
      enableHiding: false,
      cell: ({ row }) => (
        <button
          type="button"
          aria-label={row.getIsExpanded() ? "Collapse row" : "Expand row"}
          onClick={(e) => {
            e.stopPropagation()
            row.toggleExpanded()
          }}
          className="flex items-center"
        >
          <ChevronRight
            className={cn(
              "h-4 w-4 text-slate-400 transition-transform",
              row.getIsExpanded() && "rotate-90 text-blue-600",
            )}
          />
        </button>
      ),
    },
    {
      accessorKey: "code",
      header: buildSortableHeader("Variant Code"),
      cell: ({ row }) => {
        const v = row.original
        return (
          <Link
            href={`/formulation/projects/${v.projectId}/variants/${v.id}`}
            onClick={(e) => e.stopPropagation()}
            className="font-mono text-[12px] text-slate-900 hover:underline"
          >
            {v.code}
          </Link>
        )
      },
    },
    {
      accessorKey: "name",
      header: buildSortableHeader("Variant Name"),
      cell: ({ row }) => {
        const v = row.original
        return (
          <Link
            href={`/formulation/projects/${v.projectId}/variants/${v.id}`}
            onClick={(e) => e.stopPropagation()}
            className="font-semibold text-slate-900 hover:underline"
          >
            {v.name}
          </Link>
        )
      },
    },
    {
      id: "project",
      header: buildSortableHeader("Project"),
      accessorFn: (v) => projectsById.get(v.projectId)?.code ?? "",
      cell: ({ row }) => {
        const project = projectsById.get(row.original.projectId)
        if (!project) return <span className="text-slate-400">—</span>
        return (
          <Link
            href={`/formulation/projects/${project.id}`}
            onClick={(e) => e.stopPropagation()}
            className="text-blue-600 hover:underline"
          >
            {project.code}
            <div className="mt-0.5 text-[11.5px] font-normal text-slate-500">{project.name}</div>
          </Link>
        )
      },
    },
    {
      id: "brand",
      header: buildSortableHeader("Brand"),
      accessorFn: (v) => projectsById.get(v.projectId)?.brandName ?? "",
      cell: ({ row }) => (
        <span className="text-slate-600">
          {projectsById.get(row.original.projectId)?.brandName ?? "—"}
        </span>
      ),
    },
    {
      id: "latestFormula",
      header: "Latest formula",
      // Sorting stays off, as it was on the column this replaces (MP-693 §B):
      // deliberate, not an omission.
      enableSorting: false,
      cell: ({ row }) => <LatestFormulaCell variant={row.original} statuses={statuses} />,
    },
    {
      id: "team",
      header: buildSortableHeader("Team"),
      accessorFn: (v) => projectsById.get(v.projectId)?.team[0]?.displayName ?? "",
      cell: ({ row }) => {
        const team = projectsById.get(row.original.projectId)?.team ?? []
        const firstMember = team[0]
        const extraCount = Math.max(0, team.length - 1)
        if (!firstMember) return <span className="text-slate-400">—</span>
        return (
          <span className="text-slate-700" title={team.map((m) => m.displayName).join(", ")}>
            {firstMember.displayName}
            {extraCount > 0 ? <span className="text-slate-500"> · +{extraCount}</span> : null}
          </span>
        )
      },
    },
    {
      accessorKey: "totalFormulas",
      header: buildSortableHeader("Formulas"),
      // The count only. The "N rejected" pill that used to sit beside it was
      // removed with `Variant.rejectedFormulas` (MP-693): rejected formulas are
      // listed individually on the Formulas tab (MP-687).
      cell: ({ row }) => (
        <span className="text-[12px] text-slate-700">{row.original.totalFormulas} formulas</span>
      ),
    },
    {
      accessorKey: "updatedAt",
      header: buildSortableHeader("Last Modified"),
      cell: ({ row }) => (
        <span className="whitespace-nowrap text-[12px] text-slate-500">
          {formatDistanceToNow(new Date(row.original.updatedAt), { addSuffix: true })}
        </span>
      ),
    },
    createActionsColumn<Variant>({ onEdit, onDelete, size: 96 }),
  ]
}
