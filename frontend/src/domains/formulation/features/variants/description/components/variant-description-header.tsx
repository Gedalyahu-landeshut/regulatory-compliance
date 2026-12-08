"use client"

import * as React from "react"
import Link from "next/link"
import { ArrowLeft, ArrowRight, ChevronLeft, Pencil, Trash2 } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { FormulaStatusBadge } from "@/domains/formulation/features/formulas/components/formula-status-badge"
import type { FormulaStatusRef } from "@/domains/formulation/features/formulas/types"
import type { Project } from "@/domains/formulation/features/projects/types"
import { NO_FORMULA_LABEL } from "../../components/latest-formula-cell"
import type { Variant } from "../../types"

interface Props {
  variant: Variant
  project: Project
  // No `formulator`: it resolved `Variant.formulatorId`, hard-stubbed to "", so
  // the "· Formulator X" caption below never rendered. Deleted with the field
  // (MP-693); it returns when a real variant -> project-team relation exists.
  /** Fetched status reference rows — the pill below reads the SAME vocabulary
   *  as the Latest formula card it sits above (MP-693 §C/§D). */
  statuses: readonly FormulaStatusRef[]
  indexInProject: number
  total: number
  prevHref: string | null
  nextHref: string | null
  onEdit: () => void
  onDelete: () => void
}

export function VariantDescriptionHeader({
  variant, project, statuses, indexInProject, total, prevHref, nextHref, onEdit, onDelete,
}: Props) {
  return (
    <div className="border-b border-slate-200 bg-white px-7 py-4">
      <div className="flex items-start justify-between gap-3">
        <div className="min-w-0 flex-1">
          <div className="flex items-center gap-2 text-[12px] text-slate-500">
            <Link href={`/formulation/projects/${project.id}`} className="inline-flex items-center gap-1 hover:text-slate-900">
              <ChevronLeft className="h-3.5 w-3.5" /> {project.name}
            </Link>
            <span className="text-slate-300">·</span>
            <span>Variant {indexInProject + 1} of {total}</span>
            <div className="ml-1 flex items-center gap-0.5">
              {prevHref ? (
                <Button asChild variant="ghost" size="icon" aria-label="Previous variant">
                  <Link href={prevHref}>
                    <ArrowLeft className="h-3.5 w-3.5" />
                  </Link>
                </Button>
              ) : (
                <Button variant="ghost" size="icon" disabled aria-label="Previous variant">
                  <ArrowLeft className="h-3.5 w-3.5" />
                </Button>
              )}
              {nextHref ? (
                <Button asChild variant="ghost" size="icon" aria-label="Next variant">
                  <Link href={nextHref}>
                    <ArrowRight className="h-3.5 w-3.5" />
                  </Link>
                </Button>
              ) : (
                <Button variant="ghost" size="icon" disabled aria-label="Next variant">
                  <ArrowRight className="h-3.5 w-3.5" />
                </Button>
              )}
            </div>
          </div>
          <div className="mt-1 font-mono text-[11.5px] text-slate-500">{variant.code}</div>
          <h1 className="mt-0.5 text-2xl font-bold tracking-tight text-slate-900">{variant.name}</h1>
          <div className="mt-1 text-[12.5px] text-slate-500">
            {project.name} · {project.brandName ?? "—"} · {project.rinseStatusName}
          </div>
          <div className="mt-2 flex flex-wrap items-center gap-2">
            {variant.latestFormula ? (
              <FormulaStatusBadge status={variant.latestFormula.status} statuses={statuses} />
            ) : (
              <span className="inline-flex rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-semibold text-slate-500">
                {NO_FORMULA_LABEL}
              </span>
            )}
            {/* The count only. The "N rejected" pill that used to follow it was
                removed with `Variant.rejectedFormulas` (MP-693): rejected
                formulas are listed individually on the Formulas tab (MP-687). */}
            <span className="inline-flex rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-semibold text-slate-700">
              {variant.totalFormulas} {variant.totalFormulas === 1 ? "formula" : "formulas"}
            </span>
          </div>
        </div>
        <div className="flex gap-2">
          <Button variant="outline" size="sm" onClick={onEdit} className="gap-1.5">
            <Pencil className="h-3.5 w-3.5" /> Edit variant
          </Button>
          <Button variant="outline" size="sm" onClick={onDelete} className="gap-1.5 text-red-600 hover:text-red-700">
            <Trash2 className="h-3.5 w-3.5" /> Delete
          </Button>
        </div>
      </div>
    </div>
  )
}
