"use client"

import { useState } from "react"

import type { SupplierSuggestion } from "@/domains/raw-materials/hooks/batches-stock/use-new-batch-form"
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

interface SupplierSuggestionDialogProps {
  suggestion: SupplierSuggestion
  onConfirm: (suggestion: NonNullable<SupplierSuggestion>) => Promise<void>
  onDismiss: () => void
}

/**
 * Non-blocking supplier-coherence suggestion shown after saving a batch (§5.3). Scenario 1:
 * chosen supplier differs from the site default. Scenario 2: the site had no default supplier.
 */
export function SupplierSuggestionDialog({
  suggestion,
  onConfirm,
  onDismiss,
}: SupplierSuggestionDialogProps) {
  const [working, setWorking] = useState(false)
  const open = suggestion !== null

  const message =
    suggestion?.scenario === 1
      ? `This supplier differs from the default supplier defined for this site (${suggestion.currentDefaultName}). Would you like to update the site's default supplier?`
      : suggestion?.scenario === 2
        ? `No default supplier is defined for ${suggestion.siteName}. Would you like to set ${suggestion.supplierName} as the default supplier for this site?`
        : ""

  const handleConfirm = async () => {
    if (!suggestion) return
    setWorking(true)
    try {
      await onConfirm(suggestion)
    } finally {
      setWorking(false)
    }
  }

  return (
    <AlertDialog open={open} onOpenChange={(o) => !o && onDismiss()}>
      <AlertDialogContent>
        <AlertDialogHeader>
          <AlertDialogTitle>Update site default supplier?</AlertDialogTitle>
          <AlertDialogDescription>{message}</AlertDialogDescription>
        </AlertDialogHeader>
        <AlertDialogFooter>
          <AlertDialogCancel disabled={working} onClick={onDismiss}>
            No, keep as is
          </AlertDialogCancel>
          <AlertDialogAction
            disabled={working}
            onClick={(e) => {
              e.preventDefault()
              handleConfirm()
            }}
          >
            Yes
          </AlertDialogAction>
        </AlertDialogFooter>
      </AlertDialogContent>
    </AlertDialog>
  )
}
