"use client"

import * as React from "react"
import type { CompositionRow } from "@/domains/raw-materials/models"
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

interface DeleteCompositionDialogProps {
  isOpen: boolean
  rowToDelete: CompositionRow | null
  isDeleting: boolean
  onConfirm: () => Promise<void>
  onCancel: () => void
}

/**
 * Modal dialog for confirming deletion of composition entries (ingredients/allergens)
 */
export function DeleteCompositionDialog({
  isOpen,
  rowToDelete,
  isDeleting,
  onConfirm,
  onCancel,
}: DeleteCompositionDialogProps) {
  if (!rowToDelete) return null

  const itemType = rowToDelete.type === "ingredient" ? "Ingredient" : "Allergen"
  const itemName = rowToDelete.inciNameEu || "Unknown"

  return (
    <AlertDialog open={isOpen} onOpenChange={(open) => !open && onCancel()}>
      <AlertDialogContent>
        <AlertDialogHeader>
          <AlertDialogTitle>Delete {itemType}</AlertDialogTitle>
          <AlertDialogDescription>
            Are you sure you want to delete <strong>{itemName}</strong>? This action cannot be undone.
          </AlertDialogDescription>
        </AlertDialogHeader>
        <AlertDialogFooter>
          <AlertDialogCancel disabled={isDeleting}>Cancel</AlertDialogCancel>
          <AlertDialogAction onClick={onConfirm} disabled={isDeleting}>
            {isDeleting ? "Deleting..." : "Delete"}
          </AlertDialogAction>
        </AlertDialogFooter>
      </AlertDialogContent>
    </AlertDialog>
  )
}
