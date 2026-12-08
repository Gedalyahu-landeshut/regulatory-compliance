"use client"

import type { Impurity } from "@/domains/impurities/types"
import { Button } from "@/shared/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"

interface DeleteImpurityDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  entry: Impurity | null
  onConfirm: () => Promise<void>
}

export function DeleteImpurityDialog({
  open,
  onOpenChange,
  entry,
  onConfirm,
}: DeleteImpurityDialogProps) {
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-md">
        <DialogHeader>
          <DialogTitle>Delete Impurity</DialogTitle>
          <DialogDescription>
            Are you sure you want to delete <span className="font-medium">&quot;{entry?.name}&quot;</span>?
            This action cannot be undone.
          </DialogDescription>
        </DialogHeader>

        <DialogFooter>
          <Button
            type="button"
            variant="outline"
            onClick={() => onOpenChange(false)}
          >
            Cancel
          </Button>
          <Button
            type="button"
            variant="destructive"
            onClick={onConfirm}
          >
            Delete
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
