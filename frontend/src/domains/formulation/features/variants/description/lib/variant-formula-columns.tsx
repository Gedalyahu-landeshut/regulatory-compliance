// src/domains/formulation/features/variants/description/lib/variant-formula-columns.tsx
import Link from "next/link"
import { Factory } from "lucide-react"
import type { ColumnDef } from "@tanstack/react-table"
import { FormulaStatusBadge } from "@/domains/formulation/features/formulas/components/formula-status-badge"
import { formulaHref } from "@/domains/formulation/features/formulas/lib/formula-routes"
import { FORMULA_STATUS_CODES } from "@/domains/formulation/features/formulas/types"
import type { Formula, FormulaStatusRef } from "@/domains/formulation/features/formulas/types"
import { TruncatedCell } from "@/shared/components"
import { formatFullDate } from "@/shared/lib/table-utils"

/**
 * Whether this formula is the one currently manufactured (MP-687).
 *
 * Keyed on the stable status CODE, not on `locksComposition`: that flag is true
 * for VALIDATED as well, because it answers "is the composition frozen?" — not
 * "is this the version we make?". `VALIDATED_ACTIVE` is one of the seven
 * standard seeded statuses and is the same code the backend keys on when it
 * auto-archives the Variant's previously active formula. An admin-defined
 * custom status has no in-production semantics to infer and renders as a normal
 * row.
 */
export function isInProduction(formula: Pick<Formula, "status">): boolean {
  return formula.status === FORMULA_STATUS_CODES.VALIDATED_ACTIVE
}

/** Archived versions stay in the history, dimmed — never hidden (MP-687). */
export function isArchived(formula: Pick<Formula, "status">): boolean {
  return formula.status === FORMULA_STATUS_CODES.ARCHIVED
}

export interface VariantFormulaColumnContext {
  /** Admin-managed statuses — supply each pill's label and colour. */
  statuses: readonly FormulaStatusRef[]
}

/**
 * The Formulas tab's four columns (MP-687). Deliberately NOT a mode of
 * `features/formulas/lib/formulas-columns.tsx`: that factory has eleven columns
 * of which this tab shows two, and needs three it does not have. What IS reused
 * is its cells — the same `FormulaStatusBadge`, the same `formulaHref` link
 * target, and the same mono code styling.
 *
 * Headers are plain text, not `buildSortableHeader`. The order is fixed by the
 * ticket (newest created first) and the production formula must keep its
 * chronological position, so a sort control would exist only to break the one
 * ordering this tab is specified to have. It would also sort within the current
 * page only, since paging is server-side.
 */
export function buildVariantFormulaColumns({
  statuses,
}: VariantFormulaColumnContext): ColumnDef<Formula>[] {
  return [
    {
      id: "code",
      header: "Formula",
      size: 280,
      cell: ({ row }) => {
        const formula = row.original
        return (
          <div className="min-w-0">
            <div className="flex items-center gap-2">
              {/* The COMPLETE code, never the bare ".NN" suffix — which reads as
                  a negative number. `Formula.code` already carries the
                  project/variant prefix. */}
              <Link
                href={formulaHref(formula.id)}
                className="font-mono text-[12px] font-semibold text-slate-900 underline-offset-2 hover:text-blue-700 hover:underline"
              >
                {formula.code}
              </Link>
              {isInProduction(formula) ? (
                <span className="inline-flex shrink-0 items-center gap-1 rounded-full bg-emerald-600 px-2 py-0.5 text-[10px] font-bold tracking-wide text-white uppercase">
                  <Factory className="h-3 w-3" aria-hidden="true" />
                  In production
                </span>
              ) : null}
            </div>
            {formula.name ? (
              <div className="mt-0.5 truncate text-[12.5px] text-slate-600">{formula.name}</div>
            ) : null}
          </div>
        )
      },
    },
    {
      id: "status",
      header: "Status",
      size: 160,
      cell: ({ row }) => (
        <FormulaStatusBadge status={row.original.status} statuses={statuses} />
      ),
    },
    {
      // No `size`: this column fills the remaining width (the shared table's
      // colgroup emits a bare <col> for a column with no declared size).
      id: "versionReason",
      header: "Reason for this version",
      cell: ({ row }) => (
        // `versionReason`, NEVER `notes`. They are two fields with two purposes
        // (features/formulas/CLAUDE.md § Types) — `notes` is the formulator's
        // unbounded lab notebook and would fill this column with a wall of text.
        // A formula created before migration V029 has no reason and renders the
        // dash TruncatedCell already supplies for an empty value.
        <TruncatedCell
          value={row.original.versionReason}
          className="truncate text-[13px] text-slate-700"
        />
      ),
    },
    {
      id: "created",
      header: "Created",
      size: 170,
      cell: ({ row }) => (
        <div className="min-w-0">
          {/* `createdAt` is "" when the served `createdDate` is null (a row
              written by a system operation); `formatFullDate` renders "—"
              rather than "Invalid Date". */}
          <div className="text-[12.5px] text-slate-900">
            {formatFullDate(row.original.createdAt, "d MMM yyyy")}
          </div>
          {/* The author of the RECORD. The formulator is deliberately not shown
              on this tab. */}
          <div className="mt-0.5 truncate text-[11.5px] text-slate-500">
            {row.original.createdBy || "—"}
          </div>
        </div>
      ),
    },
  ]
}
