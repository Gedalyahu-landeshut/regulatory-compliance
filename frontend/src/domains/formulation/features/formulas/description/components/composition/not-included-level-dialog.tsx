// src/domains/formulation/features/formulas/description/components/composition/not-included-level-dialog.tsx
"use client"

import * as React from "react"
import { Button } from "@/shared/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { Label } from "@/shared/ui/label"
import { RadioGroup, RadioGroupItem } from "@/shared/ui/radio-group"
// The option labels are the ONE declaration of the two levels' wording: the grid
// row and the (+) detail rows state the chosen value in these same words.
import { NOT_INCLUDED_LEVEL_LABELS } from "../../../types"
import type { NotIncludedLevel } from "../../../types"

interface NotIncludedLevelDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  /** Called with the chosen level. Only ever called with an answer. */
  onConfirm: (level: NotIncludedLevel) => void
}

/**
 * MP-691 §5.3's level question.
 *
 * Ticking "Not included" on a line of a formula that is ITSELF a pre-mix asks
 * WHERE the ingredient disappears, because there are two different answers and
 * the regulatory documents depend on which one it is. There are exactly two
 * choices and no third, and THE CHOICE IS REQUIRED: nothing is written until it
 * is made, and Cancel leaves the checkbox unticked (AC11). On a formula that is
 * not a pre-mix the question has no meaning and this dialog never opens.
 *
 * NOTHING IS PRESELECTED, and the confirm button is disabled until something is.
 * A default would answer a mandatory question on the formulator's behalf, which
 * is precisely what AC11 forbids. Radix's `RadioGroup` types `value` as a
 * `string`, so "no answer yet" is `value={level ?? ""}` with no item carrying
 * `""` — passing `undefined` would quietly make the group uncontrolled and the
 * confirm button would never enable.
 *
 * THE ANSWER IS RESET ON EVERY OPEN. A second tick, on another row, must ask
 * afresh rather than inherit what the previous row answered.
 *
 * It is NOT `DeleteConfirmationDialog`: that dialog confirms a destructive
 * action and offers no choice. This one collects a required answer, and it is
 * mounted by `CompositionTab` — the established place for a modal this grid
 * owns, beside the delete confirmation.
 */
export function NotIncludedLevelDialog({
  open,
  onOpenChange,
  onConfirm,
}: NotIncludedLevelDialogProps) {
  const [level, setLevel] = React.useState<NotIncludedLevel | null>(null)

  // Reset on open, during render rather than in an effect: React's documented
  // "adjust state when a prop changes" pattern, so the dialog never paints one
  // frame showing the previous row's answer.
  const [syncedOpen, setSyncedOpen] = React.useState(open)
  if (syncedOpen !== open) {
    setSyncedOpen(open)
    if (open) setLevel(null)
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>Where is this ingredient not included?</DialogTitle>
          <DialogDescription>
            This formula is a pre-mix, so the exclusion needs a level. The ingredient is weighed
            in the lab either way; the level decides which regulatory documents leave it out.
          </DialogDescription>
        </DialogHeader>

        <RadioGroup
          value={level ?? ""}
          onValueChange={(value) => setLevel(value as NotIncludedLevel)}
          className="gap-3 py-2"
        >
          <div className="flex items-start gap-3 rounded-md border border-slate-200 p-3">
            <RadioGroupItem value="THIS_PREMIX" id="not-included-level-this-premix" className="mt-0.5" />
            <Label htmlFor="not-included-level-this-premix" className="flex flex-col items-start gap-1">
              <span className="text-sm font-semibold text-slate-900">
                {NOT_INCLUDED_LEVEL_LABELS.THIS_PREMIX}
              </span>
              <span className="text-[12.5px] font-normal text-slate-600">
                The ingredient disappears at the pre-mix level.
              </span>
            </Label>
          </div>
          <div className="flex items-start gap-3 rounded-md border border-slate-200 p-3">
            <RadioGroupItem value="FINAL_FORMULA" id="not-included-level-final-formula" className="mt-0.5" />
            <Label htmlFor="not-included-level-final-formula" className="flex flex-col items-start gap-1">
              <span className="text-sm font-semibold text-slate-900">
                {NOT_INCLUDED_LEVEL_LABELS.FINAL_FORMULA}
              </span>
              <span className="text-[12.5px] font-normal text-slate-600">
                The ingredient disappears only in the formula that uses this pre-mix.
              </span>
            </Label>
          </div>
        </RadioGroup>

        <DialogFooter>
          <Button type="button" variant="outline" onClick={() => onOpenChange(false)}>
            Cancel
          </Button>
          <Button
            type="button"
            // Disabled until the mandatory question is answered (AC11).
            disabled={level === null}
            onClick={() => {
              if (level !== null) onConfirm(level)
            }}
          >
            Confirm
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
