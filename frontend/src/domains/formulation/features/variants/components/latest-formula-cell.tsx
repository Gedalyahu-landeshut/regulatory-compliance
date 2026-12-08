// src/domains/formulation/features/variants/components/latest-formula-cell.tsx
"use client"

import Link from "next/link"
import { Plus } from "lucide-react"
import { FormulaStatusBadge } from "@/domains/formulation/features/formulas/components/formula-status-badge"
import type { FormulaStatusRef } from "@/domains/formulation/features/formulas/types"
import { formulaHref } from "@/domains/formulation/features/formulas/lib/formula-routes"
import { Button } from "@/shared/ui/button"
import type { Variant } from "../types"

/**
 * The empty-state wording for a Variant with no formula, shared with the
 * variant detail header's neighbouring pill so the two never drift apart.
 */
export const NO_FORMULA_LABEL = "No formula yet"

interface LatestFormulaCellProps {
  variant: Pick<Variant, "latestFormula">
  /** Fetched status reference rows — supply the pill's label and admin-set colour. */
  statuses: readonly FormulaStatusRef[]
  /**
   * Opens MP-612's creation dialog for this variant. Supply it ONLY where a
   * create affordance belongs (the project Overview table and the variant
   * detail card). It renders in the empty state only — a variant that already
   * has a formula reaches its next version through that formula's
   * `+ New Formula`, not through here.
   */
  onCreateFormula?: () => void
}

/**
 * THE single rendering of a Variant's latest formula (MP-693). The project
 * Overview table, the Variants list column, the Variants list expanded row and
 * the variant detail card's empty state all render this component, so the four
 * screens cannot drift apart again.
 *
 * The code is always the FULL code (e.g. "PRJ5234MA-1.06"); the bare "-1.06"
 * suffix is never shown alone because it reads as a negative number. The status
 * pill resolves through the Formulas module's metadata, which renders a code
 * absent from the loaded reference list as a neutral pill carrying that raw
 * value.
 */
export function LatestFormulaCell({
  variant, statuses, onCreateFormula,
}: LatestFormulaCellProps) {
  const latest = variant.latestFormula

  if (!latest) {
    return (
      <div className="flex flex-wrap items-center gap-2">
        <span className="text-[12.5px] text-slate-400">{NO_FORMULA_LABEL}</span>
        {onCreateFormula ? (
          <Button variant="outline" size="sm" className="h-7 gap-1 px-2" onClick={onCreateFormula}>
            <Plus className="h-3.5 w-3.5" /> Create
          </Button>
        ) : null}
      </div>
    )
  }

  return (
    <div className="flex flex-wrap items-center gap-2">
      <Link
        href={formulaHref(latest.id)}
        onClick={(e) => e.stopPropagation()}
        className="font-mono text-[12.5px] font-semibold text-blue-600 hover:underline"
      >
        {latest.code}
      </Link>
      <FormulaStatusBadge status={latest.status} statuses={statuses} />
    </div>
  )
}
