// src/domains/formulation/features/formulas/description/components/composition/phase-delete-warning-dialog.tsx
"use client"

import { Button } from "@/shared/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"

interface PhaseDeleteWarningDialogProps {
  open: boolean
  /** The phase about to disappear, which the message names (AC8). */
  phaseLabel: string
  /** What the user asked for, e.g. "Changing this line's phase". */
  action: string
  onConfirm: () => void
  onCancel: () => void
}

/**
 * AC8 — the confirmation for the two paths that are NOT a deletion: changing a
 * line's Phase cell, and dragging it into another phase, when that line is the
 * LAST one of a phase that HAS an operating procedure.
 *
 * THE DELETION PATH DOES NOT COME HERE. A row delete already opens the shared
 * `DeleteConfirmationDialog`, which takes the extra sentence through its
 * existing `warningMessage` prop — so there is one confirmation per gesture, not
 * two stacked dialogs.
 *
 * A `Dialog` rather than a toast because this is a destructive, blocking
 * confirmation, which is what this repo reserves a modal for.
 */
export function PhaseDeleteWarningDialog({
  open,
  phaseLabel,
  action,
  onConfirm,
  onCancel,
}: PhaseDeleteWarningDialogProps) {
  return (
    <Dialog
      open={open}
      onOpenChange={(next) => {
        // Escape, the backdrop and the X all mean "cancel": the pending gesture
        // has to be settled either way, or the caller's promise never resolves.
        if (!next) onCancel()
      }}
    >
      <DialogContent className="sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>Delete phase {phaseLabel} and its procedure?</DialogTitle>
          <DialogDescription>
            {action} leaves phase {phaseLabel} with no line, so that phase is deleted — and its
            operating procedure is deleted with it. This cannot be undone.
          </DialogDescription>
        </DialogHeader>
        <DialogFooter>
          <Button type="button" variant="outline" onClick={onCancel}>
            Cancel
          </Button>
          <Button type="button" variant="destructive" onClick={onConfirm}>
            Delete the phase
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
