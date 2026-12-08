// src/domains/formulation/features/formulas/components/unlock-composition-dialog.tsx
"use client"

import * as React from "react"
import { AlertTriangle } from "lucide-react"
import type { Variant } from "@/domains/formulation/features/variants/types"
import { Button } from "@/shared/ui/button"
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/shared/ui/dialog"
import { Label } from "@/shared/ui/label"
import { Textarea } from "@/shared/ui/textarea"
import { PremixImpactAlert } from "./premix-impact-alert"
import { FORMULA_STATUS_CODES } from "../types"
import type { Formula, FormulaStatusRef, SelectedFormula } from "../types"

interface UnlockCompositionDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  formula: Formula
  /** Formulas using this formula as a pre-mix — drives the §4.5 alert. */
  daughters: readonly Formula[]
  variantsById: Map<string, Variant>
  /** The loaded status reference rows — passed through to the pre-mix alert. */
  statuses: readonly FormulaStatusRef[]
  /**
   * A daughter code inside this dialog's §4.5 alert opens that formula in the
   * read-only side panel (MP-691 AC14; the PO's 2026-10-19 decision that a
   * daughter code clicked inside this modal closes it first). That decision is
   * NOT the "D3" named everywhere else in this feature — throughout the rest of
   * MP-691 `D3` is the BACKEND item, the pre-mix tree serving
   * `percentageTyped` / `qspLine` — so it is spelled out here rather than
   * labelled.
   *
   * OPTIONAL for the same reason the alert's own prop is: a caller with no panel
   * to open must not grow a dead button. When it is given, this dialog CLOSES
   * ITSELF FIRST — see the call site below.
   */
  onOpenFormula?: (formula: SelectedFormula) => void
  onConfirm: (reason: string) => Promise<void>
}

/**
 * §4.4 composition unlock. The reason is mandatory, the status reverts to
 * Development, and both an unlock and a status-change entry are recorded.
 * Rendered only for a locked formula whose user may unlock it (the
 * `SYSTEM_ADMINISTRATOR` role, see `lib/permissions.ts`) — the header owns that
 * gate.
 */
export function UnlockCompositionDialog({
  open, onOpenChange, formula, daughters, variantsById, statuses, onOpenFormula, onConfirm,
}: UnlockCompositionDialogProps) {
  const [reason, setReason] = React.useState("")
  const [saving, setSaving] = React.useState(false)

  React.useEffect(() => {
    if (!open) {
      setReason("")
      setSaving(false)
    }
  }, [open])

  const losesActiveFormula = formula.status === FORMULA_STATUS_CODES.VALIDATED_ACTIVE
  const canConfirm = reason.trim().length > 0 && !saving

  const handleConfirm = async () => {
    if (!canConfirm) return
    setSaving(true)
    try {
      await onConfirm(reason.trim())
      onOpenChange(false)
    } catch {
      // Keep the dialog open so the justification the user typed is not lost.
      setSaving(false)
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-h-[92vh] overflow-y-auto sm:max-w-[540px]">
        <DialogHeader>
          <DialogTitle>Unlock composition</DialogTitle>
          <DialogDescription>
            Unlocking reverts this formula to Development so its composition can be modified again.
            The action is recorded in the audit trail with your justification.
          </DialogDescription>
        </DialogHeader>

        {losesActiveFormula ? (
          <div className="flex items-start gap-2 rounded-md border border-red-300 bg-red-50 px-3.5 py-3">
            <AlertTriangle className="mt-0.5 h-4 w-4 shrink-0 text-red-600" aria-hidden />
            <p className="text-[12.5px] text-red-900">
              <strong>This formula is the active production reference.</strong> Unlocking it removes
              its Active status: the Variant will have <strong>no active formula</strong> until a new
              formula is validated and set to Active.
            </p>
          </div>
        ) : null}

        {formula.isPremix ? (
          <PremixImpactAlert
            daughters={daughters}
            variantsById={variantsById}
            statuses={statuses}
            // IT CLOSES THIS DIALOG, THEN OPENS THE PANEL (MP-691 AC14, PO
            // 2026-10-19 — see the prop's doc above for why not "D3").
            // The panel is rendered beside the grid, which a modal covers
            // entirely — so opening one without closing this would put it behind
            // the overlay. Closing costs nothing here: this alert is
            // informational and non-blocking, and the only input the dialog
            // holds is the reason, which it clears on every close anyway.
            onOpenFormula={
              onOpenFormula === undefined
                ? undefined
                : (selected) => {
                    onOpenChange(false)
                    onOpenFormula(selected)
                  }
            }
          />
        ) : null}

        <div className="space-y-1.5">
          <Label htmlFor="unlock-reason" className="text-[11px] font-bold uppercase tracking-wide text-slate-500">
            Reason <span className="text-red-500">(required)</span>
          </Label>
          <Textarea
            id="unlock-reason"
            value={reason}
            onChange={(e) => setReason(e.target.value)}
            rows={3}
            disabled={saving}
            placeholder="Why does this locked composition need to change?"
          />
        </div>

        <div className="flex justify-end gap-2 border-t border-slate-200 pt-3">
          <Button type="button" variant="outline" onClick={() => onOpenChange(false)} disabled={saving}>
            Cancel
          </Button>
          <Button type="button" onClick={handleConfirm} disabled={!canConfirm}>
            {saving ? "Unlocking…" : "Unlock composition"}
          </Button>
        </div>
      </DialogContent>
    </Dialog>
  )
}
