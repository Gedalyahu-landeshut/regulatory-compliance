"use client"

/**
 * Leave Group confirmation (MP-701)
 *
 * A blocking confirmation, so an `AlertDialog` rather than a toast — the same pattern the
 * Manufacturer card uses for its Remove action. Not `DeleteConfirmationDialog`: nothing is
 * deleted here, and the wording is fixed by the ticket.
 *
 * Leaving removes the membership and nothing else. If the group drops to zero members it becomes
 * inactive; it is never deleted.
 */

import * as React from "react"

import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from "@/shared/ui/alert-dialog"

interface LeaveGroupDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  /** The material's own code. Nullable — `rawMaterialCode` is optional on a raw material. */
  rawMaterialCode: string | null
  /** Its commercial name, the fallback label when it holds no code. */
  rawMaterialName: string | null
  groupCode: string
  onConfirm: () => Promise<void>
}

export function LeaveGroupDialog({
  open,
  onOpenChange,
  rawMaterialCode,
  rawMaterialName,
  groupCode,
  onConfirm,
}: LeaveGroupDialogProps) {
  const [leaving, setLeaving] = React.useState(false)

  // The `[RM Code]` of the ticket's sentence, resolved **here** rather than upstream: a raw material
  // may hold no code, and the fallbacks are display text for this one sentence. The same value
  // computed in the container would also be the one recorded on the membership, which is a code
  // column and must stay a code or nothing.
  const rawMaterialLabel = rawMaterialCode ?? rawMaterialName ?? "this raw material"

  const handleConfirm = React.useCallback(async () => {
    setLeaving(true)
    try {
      await onConfirm()
      onOpenChange(false)
    } catch {
      // Already surfaced by the hook; keep the dialog open so the user can retry.
    } finally {
      setLeaving(false)
    }
  }, [onConfirm, onOpenChange])

  return (
    <AlertDialog open={open} onOpenChange={onOpenChange}>
      <AlertDialogContent>
        <AlertDialogHeader>
          <AlertDialogTitle>Leave Multisourcing Group</AlertDialogTitle>
          <AlertDialogDescription>
            Leaving this group will remove {rawMaterialLabel} from the Multisourcing group{" "}
            {groupCode}. The raw material&apos;s pricing data will not be affected. Continue?
          </AlertDialogDescription>
        </AlertDialogHeader>
        <AlertDialogFooter>
          <AlertDialogCancel disabled={leaving}>Cancel</AlertDialogCancel>
          <AlertDialogAction
            onClick={(event) => {
              // Keep the dialog mounted while the request is in flight.
              event.preventDefault()
              handleConfirm()
            }}
            disabled={leaving}
          >
            {leaving ? "Leaving..." : "Leave Group"}
          </AlertDialogAction>
        </AlertDialogFooter>
      </AlertDialogContent>
    </AlertDialog>
  )
}
