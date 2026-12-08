// src/domains/formulation/features/formulas/components/edit-formula-dialog.tsx
"use client"

import type { TeamMember } from "@/domains/formulation/features/projects/types"
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/shared/ui/dialog"
import { EditFormulaForm } from "./edit-formula-form"
import type { Formula, IndustrialSite, UpdateFormulaInput, UpdateFormulaResult } from "../types"

interface EditFormulaDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  formula: Formula
  sites: IndustrialSite[]
  teamMembers: TeamMember[]
  /** Derived from the status — freezes the Industrial Site field (§2.1). */
  locked: boolean
  /**
   * Returns the write's outcome. Anything other than `"updated"` keeps the dialog
   * open with the user's edits intact.
   */
  onSubmit: (input: UpdateFormulaInput) => Promise<UpdateFormulaResult>
}

export function EditFormulaDialog({
  open, onOpenChange, formula, sites, teamMembers, locked, onSubmit,
}: EditFormulaDialogProps) {
  // Remount the form on each open so it reloads the formula's current values.
  const formKey = open ? `open-${formula.id}` : "closed"

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-h-[92vh] overflow-y-auto sm:max-w-[520px]">
        <DialogHeader>
          <DialogTitle>Edit formula attributes</DialogTitle>
          <DialogDescription>
            Each modified attribute is recorded individually in the audit trail.
          </DialogDescription>
        </DialogHeader>
        <EditFormulaForm
          key={formKey}
          formula={formula}
          sites={sites}
          teamMembers={teamMembers}
          locked={locked}
          onCancel={() => onOpenChange(false)}
          onSubmit={async (input) => {
            const result = await onSubmit(input)
            if (result.outcome === "updated") {
              onOpenChange(false)
              return null
            }
            // A refused write leaves the dialog open with the edits intact, so
            // the user can undo the change that was rejected. A `code` refusal is
            // handed back for the form to render on that field; the other fields'
            // refusals were already toasted by the hook.
            return result.outcome === "refused" && result.field === "code"
              ? result.message
              : null
          }}
        />
      </DialogContent>
    </Dialog>
  )
}
