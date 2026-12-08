// src/domains/formulation/features/formulas/description/components/composition/inci-cell.tsx
"use client"

import * as React from "react"
import { cn } from "@/shared/lib/utils"
import {
  INCI_VISIBLE_LIMIT,
  inciNameTypeLabel,
  inciSummaryText,
  resolveInciNames,
} from "../../../lib/inci-names"
import type { RawMaterialSiteData, InciNameTypeId, InciNameTypeOption } from "../../../types"

/**
 * AC19's marker. Wording is deliberately about the DATA, not about this screen:
 * the composition of a raw material is entered in the Raw Material module, and
 * the formulator reading this row is being told where the gap is.
 */
const NO_COMPOSITION_MESSAGE = "Composition not filled in"

interface InciCellProps {
  /** Undefined while the row has no raw material, or before its site data resolves. */
  siteData: RawMaterialSiteData | undefined
  /** The name type the column header currently shows. */
  nameTypeId: InciNameTypeId
  /** The selector's options, used only to name the type in a fallback tooltip. */
  nameTypeOptions: readonly InciNameTypeOption[]
  className?: string
}

/**
 * The grid's INCI cell: a raw material's aggregated ACTIVE composition, in the
 * name type the column header selects.
 *
 * THREE STATES, and they are not interchangeable (see
 * `RawMaterialSiteData.compositionKnown`):
 *   * nothing known  -> "—". No claim is made about the material.
 *   * known, empty   -> AC19's marker, in the amber register of the
 *                       "No code for this site" note on the RM code cell of
 *                       this same row. No names, because there are none.
 *   * known, filled  -> at most three names separated by `·`, then `+N`, with
 *                       the whole list on hover (AC17).
 *
 * An entry whose substance has no name of the selected type shows its EU name
 * MUTED rather than nothing (AC18), so the list stays readable and the fallback
 * is visible where it happens.
 */
export function InciCell({ siteData, nameTypeId, nameTypeOptions, className }: InciCellProps) {
  if (siteData === undefined || !siteData.compositionKnown) {
    return <span className={className}>—</span>
  }

  // NOT memoized, deliberately: a raw material carries a handful of substances,
  // and `siteData.inci` is a fresh array only when the site data itself is
  // re-resolved — which the hook already avoids doing per mutation. A `useMemo`
  // over it would be keyed on a value that barely changes, for a sort of at
  // most a few elements.
  const entries = siteData.inci
  const resolved = resolveInciNames(entries, nameTypeId)

  if (resolved.length === 0) {
    return (
      <span className="text-[11px] font-medium text-amber-700">{NO_COMPOSITION_MESSAGE}</span>
    )
  }

  const shown = resolved.slice(0, INCI_VISIBLE_LIMIT)
  const hiddenCount = resolved.length - shown.length
  const typeLabel = inciNameTypeLabel(nameTypeId, nameTypeOptions)

  return (
    <span className={cn("line-clamp-1", className)} title={inciSummaryText(entries, nameTypeId)}>
      {shown.map((entry, index) => (
        <React.Fragment key={entry.substanceId}>
          {index > 0 ? <span className="px-1 text-slate-400">·</span> : null}
          <span
            // A FALLBACK NAME IS STILL A NAME THE READER HAS TO READ, so it
            // carries the italic and nothing else — it used to be
            // `text-slate-400`, which does not reach AA against white at this
            // size. The italic plus the tooltip below is what marks it.
            className={entry.fallback ? "italic" : undefined}
            // Nested inside the cell's own title, so hovering the muted name
            // explains itself instead of only showing the full list.
            title={entry.fallback ? `No ${typeLabel} name — showing the EU name` : undefined}
          >
            {entry.name}
          </span>
        </React.Fragment>
      ))}
      {hiddenCount > 0 ? (
        <span className="pl-1 font-medium text-slate-600">+{hiddenCount}</span>
      ) : null}
    </span>
  )
}
