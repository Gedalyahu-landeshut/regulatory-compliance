"use client"

import {
  AlertDialog, AlertDialogCancel, AlertDialogContent,
  AlertDialogDescription, AlertDialogFooter, AlertDialogHeader, AlertDialogTitle,
} from "@/shared/ui/alert-dialog"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"
import type { Variant } from "../types"

interface Props {
  open: boolean
  onOpenChange: (open: boolean) => void
  variant: Variant | null
  onConfirm: (v: Variant) => Promise<void>
}

export function DeleteVariantDialog({ open, onOpenChange, variant, onConfirm }: Props) {
  if (!variant) return null

  // The shared dialog only models a deletable entity. A variant with formulas
  // is non-deletable, so keep a minimal custom guard for that blocked state —
  // no Delete action is offered.
  //
  // This guard is a UX shortcut in front of a real server rule, not the rule
  // itself: `VariantService#delete` counts the variant's formulas and refuses
  // with a 409 (`ResourceInUseException`) while any remain, keeping
  // `fk_formula_variant … ON DELETE RESTRICT` (migration V028) only as the
  // backstop for the check-then-act race. Deleting past this dialog is
  // therefore refused cleanly; what the guard adds is an immediate,
  // non-destructive explanation with no round trip and no Delete button to
  // press by mistake.
  //
  // The count is the server's own, computed per variant at read time (MP-693
  // section E), so `0` means "has none" with no third "could not check" case to
  // fence off.
  if (variant.totalFormulas > 0) {
    return (
      <AlertDialog open={open} onOpenChange={onOpenChange}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Cannot delete this variant</AlertDialogTitle>
            <AlertDialogDescription>
              {`This Variant has ${variant.totalFormulas} formula(s). Delete or reassign them before deleting the Variant.`}
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Close</AlertDialogCancel>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    )
  }

  return (
    <DeleteConfirmationDialog
      open={open}
      onOpenChange={onOpenChange}
      entry={variant}
      getEntityType={() => "variant"}
      getEntityName={(v) => `${v.name} (${v.code})`}
      warningMessage="This action cannot be undone. This will permanently delete the variant."
      onConfirm={async () => { await onConfirm(variant) }}
    />
  )
}
