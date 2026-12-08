"use client"

import { DeleteConfirmationDialog } from "@/shared/components/dialogs/delete-confirmation-dialog"
import { EntityConfig, ReferenceDataItem } from "../../../types"

interface DeleteReferenceDataDialogProps {
  config: EntityConfig
  open: boolean
  onOpenChange: (open: boolean) => void
  itemToDelete: ReferenceDataItem | null
  isSubmitting: boolean
  onConfirm: () => Promise<void>
}

/**
 * Generic delete confirmation dialog for all reference data entities
 */
export function DeleteReferenceDataDialog({
  config,
  open,
  onOpenChange,
  itemToDelete,
  isSubmitting,
  onConfirm,
}: DeleteReferenceDataDialogProps) {
  return (
    <DeleteConfirmationDialog
      open={open}
      onOpenChange={onOpenChange}
      entry={itemToDelete}
      onConfirm={onConfirm}
      getEntityName={(item) =>
        String(item[config.nameField as keyof ReferenceDataItem] || "this item")
      }
      getEntityType={() => config.label}
    />
  )
}
