// src/domains/formulation/features/formulas/description/components/formula-description-header.tsx
"use client"

import Link from "next/link"
import { ChevronLeft, Copy, Lock, Pencil, Plus } from "lucide-react"
import type { Project, TeamMember } from "@/domains/formulation/features/projects/types"
import type { Variant } from "@/domains/formulation/features/variants/types"
import { Button } from "@/shared/ui/button"
import { formatFullDate } from "@/shared/lib/table-utils"
import { FormulaStatusBadge } from "../../components/formula-status-badge"
import type { Formula, FormulaStatusRef, IndustrialSite } from "../../types"

interface FormulaDescriptionHeaderProps {
  formula: Formula
  /**
   * The trial size the composition grid is currently weighing against.
   *
   * Passed in rather than read from `formula.referenceWeightG` because the grid
   * footer's editor writes it through `PATCH /v1/formulas/{id}/reference-weight`,
   * which answers with the composition, not the formula. Reading the formula
   * here would leave the header showing the old weight until the next reload.
   */
  referenceWeightG: number
  variant: Variant | null
  project: Project | null
  site: IndustrialSite | null
  formulator: TeamMember | null
  /** Derived from the status — the composition cannot be edited while true. */
  locked: boolean
  /** True when the connected user may unlock the composition (§4.4) — see `useUnlockFormulaPermission`. */
  canUnlock: boolean
  /** The loaded status reference rows — supply the status pill's label and colour. */
  statuses: readonly FormulaStatusRef[]
  onChangeStatus: () => void
  onUnlock: () => void
  onEdit: () => void
  onNewFormula: () => void
}

/**
 * §2.1 header. Simple attributes (code, external code, name, site, formulator,
 * status) are always visible here; complex information (status history, audit
 * trail) lives behind the History tab and the status modal, so the composition
 * grid is never obscured by attribute display.
 */
export function FormulaDescriptionHeader({
  formula, referenceWeightG, variant, project, site, formulator, locked, canUnlock, statuses,
  onChangeStatus, onUnlock, onEdit, onNewFormula,
}: FormulaDescriptionHeaderProps) {
  return (
    <div className="border-b border-slate-200 bg-white px-7 py-4">
      <div className="flex items-start justify-between gap-3">
        <div className="min-w-0 flex-1">
          {/* Project › Variant › formula code. The first crumb is the parent
              Project, not the Formulas menu entry: the crumb trail answers
              "where am I", and every level of it is a real container of the
              next. Matches the Variant header, whose back-link also points at
              its Project rather than at the variants list. The sidebar carries
              the route back to the Formulas list. */}
          <div className="flex flex-wrap items-center gap-2 text-[12px] text-slate-600">
            {project ? (
              <Link
                href={`/formulation/projects/${project.id}`}
                className="inline-flex items-center gap-1 hover:text-slate-900"
              >
                <ChevronLeft className="h-3.5 w-3.5" /> {project.name}
              </Link>
            ) : null}
            {variant && project ? (
              <>
                <span className="text-slate-400">·</span>
                <Link
                  href={`/formulation/projects/${project.id}/variants/${variant.id}`}
                  className="hover:text-slate-900"
                >
                  {variant.name}
                </Link>
              </>
            ) : null}
            {project ? <span className="text-slate-400">·</span> : null}
            <span className="font-mono text-[11.5px] font-semibold text-slate-900">
              {formula.code}
            </span>
            {formula.externalCode ? (
              // Secondary, not faint: the external code is a value a user has
              // to be able to read, and `text-slate-400` does not carry a
              // 12px glyph against white.
              <span className="font-mono text-[11.5px] text-slate-600">
                · {formula.externalCode}
              </span>
            ) : null}
          </div>

          <h1 className="mt-0.5 text-2xl font-bold tracking-tight text-slate-900">
            {formula.name || formula.code}
          </h1>

          <div className="mt-2 flex flex-wrap items-center gap-2">
            <FormulaStatusBadge status={formula.status} statuses={statuses} />
            {formula.isPremix ? (
              <span className="inline-flex rounded-full bg-indigo-100 px-2.5 py-0.5 text-xs font-semibold text-indigo-800">
                Pre-mix
              </span>
            ) : null}
            {locked ? (
              <span className="inline-flex items-center gap-1 rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-semibold text-slate-600">
                <Lock className="h-3 w-3" aria-hidden /> Composition locked
              </span>
            ) : null}
            {formula.duplicatedFromCode ? (
              <span className="inline-flex items-center gap-1 rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-medium text-slate-600">
                <Copy className="h-3 w-3" aria-hidden /> Duplicated from{" "}
                <span className="font-mono font-semibold">{formula.duplicatedFromCode}</span>
              </span>
            ) : null}
          </div>

          <div className="mt-2 flex flex-wrap items-center gap-x-2 gap-y-1 text-[12.5px] text-slate-600">
            <span>{site?.name ?? "No site"}</span>
            <span className="text-slate-400">·</span>
            <span>Formulator {formulator?.name ?? "—"}</span>
            <span className="text-slate-400">·</span>
            {/* Reference weight is read-only here by design: §2 puts its inline
                editor in the composition grid footer (MP-690). The value shown
                is the COMPOSITION's, passed in above — not `formula.referenceWeightG`,
                which goes stale when the footer's editor writes the weight. */}
            <span>Reference weight {referenceWeightG} g</span>
            <span className="text-slate-400">·</span>
            <span>
              Created {formatFullDate(formula.createdAt)} by {formula.createdBy}
            </span>
          </div>

          {/* §2.1 "Reason for this version", read-only here — one line, edited
              from the Edit attributes modal. It belongs in the header because it
              answers "why does this version exist", which is identity, not
              content; the lab notebook (`formula.notes`) has its own collapsible
              card below. Rendered only when set, so the header stays dense for
              the common empty case. */}
          {formula.versionReason ? (
            <p className="mt-2 max-w-3xl text-[12.5px] text-slate-900">
              <span className="font-semibold text-slate-600">Reason for this version · </span>
              {formula.versionReason}
            </p>
          ) : null}
        </div>

        <div className="flex shrink-0 flex-wrap justify-end gap-2">
          <Button variant="outline" size="sm" onClick={onChangeStatus}>
            Change status
          </Button>
          {locked && canUnlock ? (
            <Button variant="outline" size="sm" onClick={onUnlock} className="gap-1.5 text-amber-700 hover:text-amber-800">
              <Lock className="h-3.5 w-3.5" /> Unlock composition
            </Button>
          ) : null}
          <Button variant="outline" size="sm" onClick={onEdit} className="gap-1.5">
            <Pencil className="h-3.5 w-3.5" /> Edit attributes
          </Button>
          <Button size="sm" onClick={onNewFormula} className="gap-1.5">
            <Plus className="h-3.5 w-3.5" /> New Formula
          </Button>
        </div>
      </div>
    </div>
  )
}
