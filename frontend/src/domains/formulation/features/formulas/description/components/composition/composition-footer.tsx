// src/domains/formulation/features/formulas/description/components/composition/composition-footer.tsx
"use client"

import * as React from "react"
import { toast } from "sonner"
import { Input } from "@/shared/ui/input"
import { Label } from "@/shared/ui/label"
import { cn } from "@/shared/lib/utils"
import {
  MAX_REFERENCE_WEIGHT_G,
  REFERENCE_WEIGHT_RANGE_MESSAGE,
} from "../../../lib/composition-bounds"
import type { CompositionSummary, CostEstimate } from "../../../lib/composition-math"

interface CompositionFooterProps {
  summary: CompositionSummary
  cost: CostEstimate
  referenceWeightG: number
  /**
   * The reference weight is shown as a value rather than an editor.
   *
   * ONE boolean for the TWO independent sources `CompositionTab` collapses —
   * the §4.4 status lock and the tab's Read mode. The footer never needs to
   * tell them apart: it renders the same either way, and the lock's own
   * message stays in the tab's banner.
   */
  readOnly: boolean
  /** Resolves false when the write was refused or failed and nothing was stored. */
  onReferenceWeightChange: (weightG: number) => Promise<boolean>
}

/**
 * The grid's bottom bar: the running total against 100, the estimated cost with
 * the currency it is expressed in, and the reference-weight editor.
 *
 * Editing the reference weight re-renders every "Qty to weigh" through the
 * hook's state — there is no reload and no second fetch of the rows.
 */
export function CompositionFooter({
  summary,
  cost,
  referenceWeightG,
  readOnly,
  onReferenceWeightChange,
}: CompositionFooterProps) {
  const [draft, setDraft] = React.useState(String(referenceWeightG))

  // Re-seed the editor when the stored weight changes (a save landed, or the
  // formula was reloaded). Adjusted during render rather than in an effect, so
  // no frame ever shows the previous weight next to the new quantities.
  //
  // A REFUSED WRITE CHANGES NOTHING STORED, so this cannot put the editor back
  // after one: `commit` below does that from the boolean, the same treatment the
  // row cells get from `patchOrRevert`. Without it the editor kept showing a
  // weight the composition does not hold, while every Qty cell was computed from
  // the old one.
  const [syncedWeight, setSyncedWeight] = React.useState(referenceWeightG)
  if (syncedWeight !== referenceWeightG) {
    setSyncedWeight(referenceWeightG)
    setDraft(String(referenceWeightG))
  }

  /**
   * The weight a write currently in flight is carrying, or null.
   *
   * WITHOUT IT, A BLUR DURING THAT WRITE COMMITS THE SAME VALUE TWICE. The
   * "unchanged" guard below compares the parsed draft against the
   * `referenceWeightG` PROP, which the write has not updated yet, so clicking
   * away before it lands issues a second identical write. The often-repeated
   * version of this claim — that Enter itself causes the double, because the
   * blur follows it — is WRONG: Enter calls `preventDefault` and moves no
   * focus, so no blur follows, and by the time a real one arrives the
   * render-phase re-seed has run. What is real is the mid-flight blur during
   * the PATCH's round trip. Same idiom as `CompositionRow`'s `committedByKeyRef`:
   * the VALUE is recorded, not a flag, so a blur carrying a different weight is
   * a genuine second edit and still commits.
   */
  const inFlightWeightRef = React.useRef<number | null>(null)

  const commit = () => {
    const parsed = Number(draft.trim().replace(",", "."))
    // A trial size is a positive, finite number of grams, and no lab weighs more
    // than a tonne in one batch. `Number.isNaN` alone would accept `1e999`, which
    // renders every "Qty to weigh" as `Infinity g` and the cost per kilogram as
    // `NaN`; anything outside the bound is discarded and the editor put back.
    //
    // AND THE REASON IS SHOWN. Reverting in silence is indistinguishable from
    // the editor having eaten the keystrokes, and every server refusal toasts.
    // The server enforces the same bound; this check only saves a round trip.
    if (!Number.isFinite(parsed) || parsed <= 0 || parsed > MAX_REFERENCE_WEIGHT_G) {
      toast.error(REFERENCE_WEIGHT_RANGE_MESSAGE)
      setDraft(String(referenceWeightG))
      return
    }
    if (parsed === referenceWeightG || parsed === inFlightWeightRef.current) return
    inFlightWeightRef.current = parsed
    void onReferenceWeightChange(parsed).then((written) => {
      inFlightWeightRef.current = null
      // The server refuses an out-of-range weight and any write on a locked
      // composition without writing; the hook's toast carries the reason.
      if (!written) setDraft(String(referenceWeightG))
    })
  }

  const totalTone = summary.overfilled || summary.total > 100
    ? "text-red-600"
    : summary.total === 100
      ? "text-green-600"
      : "text-amber-600"

  return (
    <div className="flex flex-wrap items-start gap-x-10 gap-y-4 rounded-xl border border-slate-200 bg-white px-5 py-4 shadow-xs">
      <div className="min-w-[180px]">
        <Label className="text-[11px] font-semibold uppercase tracking-[0.08em] text-slate-600">
          Total
        </Label>
        <p className={cn("mt-1 text-lg font-bold tabular-nums", totalTone)}>
          {summary.total.toFixed(2)} / 100.00
        </p>
        {summary.overfilled ? (
          <p className="mt-0.5 text-[11.5px] text-red-600">
            The other ingredients already exceed 100 % — the QSP row cannot take a negative share.
          </p>
        ) : summary.hasQsp ? (
          <p className="mt-0.5 text-[11.5px] text-slate-600">
            QSP fills the remaining {(summary.qspPercent ?? 0).toFixed(2)} %.
          </p>
        ) : null}
      </div>

      <div className="min-w-[240px] flex-1">
        <Label className="text-[11px] font-semibold uppercase tracking-[0.08em] text-slate-600">
          Estimated cost
        </Label>
        {cost.batchCost === null || cost.currencyCode === null ? (
          <p className="mt-1 text-lg font-bold text-slate-400">—</p>
        ) : (
          <>
            <p className="mt-1 text-lg font-bold tabular-nums text-slate-900">
              {cost.batchCost.toFixed(2)}{" "}
              <span className="text-sm font-semibold text-slate-600">{cost.currencyCode}</span>
              <span className="ml-1 text-xs font-normal text-slate-600">
                for {referenceWeightG} g
              </span>
            </p>
            {cost.costPerKg === null ? null : (
              <p className="text-[11.5px] text-slate-600">
                ≈ {cost.costPerKg.toFixed(2)} {cost.currencyCode}/kg
              </p>
            )}
          </>
        )}
        {cost.excluded.length > 0 ? (
          // Nothing is converted between currencies or units, so a price the
          // total cannot use is left out and named rather than silently folded in.
          <p className="mt-1 text-[11.5px] text-amber-700">
            Estimated on {cost.includedCount} of {cost.consideredCount} ingredients — excluded:{" "}
            {cost.excluded.map((e) => `${e.name} (${e.reason})`).join(", ")}.
          </p>
        ) : null}
      </div>

      <div className="min-w-[180px]">
        <Label
          htmlFor={readOnly ? undefined : "composition-reference-weight"}
          className="text-[11px] font-semibold uppercase tracking-[0.08em] text-slate-600"
        >
          Reference weight
        </Label>
        {readOnly ? (
          <p className="mt-1 text-lg font-bold text-slate-900">{referenceWeightG} g</p>
        ) : (
          <div className="mt-1 flex items-center gap-2">
            <Input
              id="composition-reference-weight"
              value={draft}
              inputMode="decimal"
              autoComplete="off"
              className="h-9 w-28 text-right"
              onChange={(event: React.ChangeEvent<HTMLInputElement>) => setDraft(event.target.value)}
              onBlur={commit}
              onKeyDown={(event: React.KeyboardEvent<HTMLInputElement>) => {
                if (event.key === "Enter") {
                  event.preventDefault()
                  commit()
                }
              }}
            />
            <span className="text-sm font-medium text-slate-600">g</span>
          </div>
        )}
      </div>
    </div>
  )
}
