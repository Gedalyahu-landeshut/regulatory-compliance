// src/domains/formulation/features/formulas/description/components/screening/alert-selector.tsx
"use client"

import * as React from "react"
import { Checkbox } from "@/shared/ui/checkbox"
import { Label } from "@/shared/ui/label"
import type { ScreeningAlertLabel } from "../../../types/screening"

interface AlertSelectorProps {
  /** The ACTIVE alert labels, already sorted — the server does both (AC5). */
  labels: ScreeningAlertLabel[]
  selectedIds: readonly string[]
  onToggle: (alertLabelId: string) => void
}

/**
 * Which alerts the matrix shows (AC5).
 *
 * Every alert is selected when the view opens and the choice is NOT REMEMBERED
 * — no `?param` and no `localStorage` — which is an explicit product decision
 * (MP-727 "Excluded"), not an omission. Plain `useState` in the hook; deselect
 * nine alerts, leave the tab, come back, and all nine are shown again.
 *
 * A CHECKBOX LIST RATHER THAN A `MultiSelect`, because the alerts are the view:
 * which ones are on decides what the table shows, how wide it is and whether
 * the single-alert sentence appears, so the state belongs in front of the reader
 * rather than behind a popover they have to open to find out.
 */
export function AlertSelector({ labels, selectedIds, onToggle }: AlertSelectorProps) {
  return (
    <section
      aria-label="Alerts shown"
      className="rounded-xl border border-slate-200 bg-white px-3.5 py-3"
    >
      <div className="flex flex-wrap items-baseline justify-between gap-2">
        <h3 className="text-xs font-medium uppercase tracking-wide text-slate-600">
          Alerts shown
        </h3>
        <p className="text-[11.5px] text-slate-600">
          {selectedIds.length} of {labels.length} selected
        </p>
      </div>
      {labels.length === 0 ? (
        <p className="mt-2 text-sm text-slate-600">No active alert is defined.</p>
      ) : (
        <div className="mt-2.5 flex flex-wrap gap-x-5 gap-y-2.5">
          {labels.map((label) => {
            const inputId = `screening-alert-${label.id}`
            return (
              <div key={label.id} className="flex items-center gap-2">
                <Checkbox
                  id={inputId}
                  checked={selectedIds.includes(label.id)}
                  onCheckedChange={() => onToggle(label.id)}
                />
                <Label htmlFor={inputId} className="text-[12.5px] font-normal text-slate-900">
                  {label.name}
                </Label>
              </div>
            )
          })}
        </div>
      )}
    </section>
  )
}
