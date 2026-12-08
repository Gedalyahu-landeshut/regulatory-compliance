"use client"

import Link from "next/link"
import { ColourSwatch } from "@/domains/formulation/features/variants/components/colour-swatch"
import { LatestFormulaCell } from "@/domains/formulation/features/variants/components/latest-formula-cell"
import type { Variant } from "@/domains/formulation/features/variants/types"
import type { FormulaStatusRef } from "@/domains/formulation/features/formulas/types"
import { TableCell, TableRow } from "@/shared/ui/table"

interface VariantRowProps {
  variant: Variant
  statuses: readonly FormulaStatusRef[]
  /** Which attribute columns this project renders — see `VariantsCard`. */
  showShade: boolean
  showTexture: boolean
  showFragrance: boolean
  onCreateFormula: (variant: Variant) => void
}

/**
 * One variant, one row. Rows are deliberately roomy — a project has three or
 * four of them — matching the Milestones card's grammar on the same tab, one
 * notch looser.
 */
export function VariantRow({
  variant, statuses, showShade, showTexture, showFragrance, onCreateFormula,
}: VariantRowProps) {
  return (
    <TableRow className="border-b border-slate-100">
      <TableCell className="px-3 py-3">
        <div className="flex items-center gap-2">
          {/* Fixed-width slot, sized to the swatch. `ColourSwatch` renders
              nothing at all when the variant has no colour (colour genuinely
              does not apply to every client), so this span is what holds the
              space: without it the row would collapse both the chip and the
              gap, and colourless rows' names would start further left than
              their neighbours'. The span carries no border, background or
              content of its own, so nothing is visible where there is no
              colour — it only gives the name column one left edge on every row. */}
          <span aria-hidden className="inline-flex h-3.5 w-3.5 shrink-0">
            <ColourSwatch colourHex={variant.colourHex} />
          </span>
          <div className="min-w-0">
            <Link
              href={`/formulation/projects/${variant.projectId}/variants/${variant.id}`}
              className="block truncate text-sm font-semibold text-slate-900 hover:underline"
            >
              {variant.name}
            </Link>
            <span className="font-mono text-[11px] text-slate-400">{variant.code}</span>
          </div>
        </div>
      </TableCell>
      {showShade ? (
        <TableCell className="px-3 py-3 text-sm text-slate-600">
          {variant.shade || <span className="text-slate-400">—</span>}
        </TableCell>
      ) : null}
      {showTexture ? (
        <TableCell className="px-3 py-3 text-sm text-slate-600">
          {variant.texture || <span className="text-slate-400">—</span>}
        </TableCell>
      ) : null}
      {showFragrance ? (
        <TableCell className="px-3 py-3 text-sm text-slate-600">
          {variant.fragrance || <span className="text-slate-400">—</span>}
        </TableCell>
      ) : null}
      <TableCell className="px-3 py-3 text-sm text-slate-700">{variant.totalFormulas}</TableCell>
      <TableCell className="px-3 py-3">
        <LatestFormulaCell
          variant={variant}
          statuses={statuses}
          onCreateFormula={() => onCreateFormula(variant)}
        />
      </TableCell>
    </TableRow>
  )
}
