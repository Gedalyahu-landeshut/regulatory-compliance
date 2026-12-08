// src/domains/formulation/features/formulas/components/change-status-dialog.tsx
"use client"

import * as React from "react"
import { Check, Info } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/shared/ui/dialog"
import { Label } from "@/shared/ui/label"
import { Textarea } from "@/shared/ui/textarea"
import { cn } from "@/shared/lib/utils"
import { FormulaStatusBadge } from "./formula-status-badge"
import { formulaStatusMeta, isCompositionLocked } from "../lib/formula-status"
import type { FormulaTransition } from "../lib/formula-status"
import type { Formula, FormulaStatus, FormulaStatusRef } from "../types"

interface ChangeStatusDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  formula: Formula
  /** The statuses this formula may move to, from `allowedTransitions` (MP-709). */
  transitions: readonly FormulaTransition[]
  /** The Variant's current active formula, if any — named in the archive warning. */
  activeSibling: Formula | null
  /** The loaded status reference rows — supply every pill's label and colour. */
  statuses: readonly FormulaStatusRef[]
  onConfirm: (to: FormulaStatus, reason: string | null) => Promise<void>
}

export function ChangeStatusDialog({
  open, onOpenChange, formula, transitions, activeSibling, statuses, onConfirm,
}: ChangeStatusDialogProps) {
  const [selected, setSelected] = React.useState<FormulaTransition | null>(null)
  const [reason, setReason] = React.useState("")
  const [saving, setSaving] = React.useState(false)

  React.useEffect(() => {
    if (!open) {
      setSelected(null)
      setReason("")
      setSaving(false)
    }
  }, [open])

  // A transition can carry both warnings (e.g. Development -> Validated - Active),
  // so each is rendered as its own line.
  const warnings = React.useMemo(() => {
    if (!selected) return []
    return selected.warnings.map((w) => ({
      kind: w.kind,
      text:
        w.kind === "archives-active-formula" && activeSibling
          ? `${w.message} The formula currently active is ${activeSibling.code}.`
          : w.message,
    }))
  }, [selected, activeSibling])

  const reasonMissing = selected?.requiresReason === true && reason.trim().length === 0
  const canConfirm = selected !== null && !reasonMissing && !saving

  const handleConfirm = async () => {
    if (!selected || !canConfirm) return
    setSaving(true)
    try {
      await onConfirm(selected.to, reason.trim().length > 0 ? reason.trim() : null)
      onOpenChange(false)
    } catch {
      // The hook's api layer already surfaced the failure; keep the dialog open
      // so the user can retry without re-entering their reason.
      setSaving(false)
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[520px]">
        <DialogHeader>
          <DialogTitle>Change status</DialogTitle>
          <DialogDescription>
            Every status change is recorded in the audit trail with the previous status, the new
            status, the timestamp, the user, and the reason if provided.
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-1.5">
          <Label className="text-[11px] font-bold uppercase tracking-wide text-slate-500">
            Current status
          </Label>
          <div>
            <FormulaStatusBadge status={formula.status} statuses={statuses} />
          </div>
        </div>

        <div className="space-y-1.5">
          <Label className="text-[11px] font-bold uppercase tracking-wide text-slate-500">
            Move to
          </Label>
          {transitions.length === 0 ? (
            <p className="rounded-md border border-slate-200 bg-slate-50 px-3 py-2 text-[12px] text-slate-600">
              No other status is available from{" "}
              {formulaStatusMeta(formula.status, statuses).label}.
              {isCompositionLocked(formula)
                ? " The composition is locked, so only a status that also locks it can be chosen here. A system administrator can unlock the composition to return the formula to Development."
                : null}
            </p>
          ) : (
            <ul className="space-y-1.5">
              {transitions.map((t) => {
                const isSelected = selected?.to === t.to
                return (
                  <li key={t.to}>
                    <button
                      type="button"
                      disabled={saving}
                      onClick={() => { setSelected(t); setReason("") }}
                      className={cn(
                        "flex w-full items-center gap-2 rounded-md border px-3 py-2 text-left transition-colors",
                        isSelected ? "border-slate-400 bg-slate-50" : "border-slate-200",
                        "hover:bg-slate-50",
                      )}
                    >
                      <FormulaStatusBadge status={t.to} statuses={statuses} />
                      {t.requiresReason ? (
                        <span className="text-[11px] text-slate-500">· reason required</span>
                      ) : null}
                      {isSelected ? <Check className="ml-auto h-3.5 w-3.5 text-slate-500" aria-hidden /> : null}
                    </button>
                  </li>
                )
              })}
            </ul>
          )}
        </div>

        {warnings.map((w) => (
          <div key={w.kind} className="flex items-start gap-2 rounded-md border border-amber-300 bg-amber-50 px-3 py-2">
            <Info className="mt-0.5 h-3.5 w-3.5 shrink-0 text-amber-600" aria-hidden />
            <p className="text-[12px] text-amber-900">{w.text}</p>
          </div>
        ))}

        {selected ? (
          <div className="space-y-1.5">
            <Label htmlFor="status-reason" className="text-[11px] font-bold uppercase tracking-wide text-slate-500">
              Reason{" "}
              {selected.requiresReason ? (
                <span className="text-red-500">(required)</span>
              ) : (
                <span className="font-normal text-slate-400">(optional)</span>
              )}
            </Label>
            <Textarea
              id="status-reason"
              value={reason}
              onChange={(e) => setReason(e.target.value)}
              rows={3}
              disabled={saving}
              placeholder={
                selected.requiresReason
                  ? "Explain why this submission is rejected…"
                  : "Anything worth recording about this change…"
              }
            />
          </div>
        ) : null}

        <div className="flex justify-end gap-2 border-t border-slate-200 pt-3">
          <Button type="button" variant="outline" onClick={() => onOpenChange(false)} disabled={saving}>
            Cancel
          </Button>
          <Button type="button" onClick={handleConfirm} disabled={!canConfirm}>
            {saving ? "Saving…" : "Change status"}
          </Button>
        </div>
      </DialogContent>
    </Dialog>
  )
}
