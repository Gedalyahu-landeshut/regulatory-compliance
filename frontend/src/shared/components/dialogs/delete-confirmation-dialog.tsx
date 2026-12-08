/**
 * Shared Delete Confirmation Dialog
 *
 * Business-agnostic confirmation dialog for delete operations.
 * Features enhanced variant with warning icon and loading states.
 */

"use client"

import * as React from "react"
import { AlertTriangle } from "lucide-react"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { Button } from "@/shared/ui/button"

export interface DeleteConfirmationDialogProps<T = any> {
  open: boolean
  onOpenChange: (open: boolean) => void
  entry: T | null
  onConfirm: () => Promise<void>

  // Customization
  title?: string
  getEntityName: (entry: T) => string
  getEntityType?: (entry: T) => string
  description?: string
  warningMessage?: string
}

export function DeleteConfirmationDialog<T>({
  open,
  onOpenChange,
  entry,
  onConfirm,
  title = "Confirm Deletion",
  getEntityName,
  getEntityType,
  description,
  warningMessage = "This action cannot be undone. This will permanently delete the entry from the system.",
}: DeleteConfirmationDialogProps<T>) {
  const [isDeleting, setIsDeleting] = React.useState(false)

  const handleConfirm = async () => {
    try {
      setIsDeleting(true)
      await onConfirm()
      onOpenChange(false)
    } catch (error) {
      console.error("Delete operation failed:", error)
      // Error handling is done in the onConfirm callback (toast notifications, etc.)
    } finally {
      setIsDeleting(false)
    }
  }

  if (!entry) return null

  const entityName = getEntityName(entry)
  const entityType = getEntityType?.(entry)

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-md">
        <DialogHeader>
          <div className="flex items-start gap-4">
            {/* Warning Icon */}
            <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-full bg-destructive/10">
              <AlertTriangle className="h-6 w-6 text-destructive" aria-hidden="true" />
            </div>

            <div className="flex-1 space-y-1">
              <DialogTitle>{title}</DialogTitle>
              <DialogDescription className="text-left">
                {description || (
                  <>
                    Are you sure you want to delete{" "}
                    {entityType ? (
                      <>
                        the {entityType}{" "}
                        <span className="font-semibold text-slate-900">{entityName}</span>
                      </>
                    ) : (
                      <span className="font-semibold text-slate-900">{entityName}</span>
                    )}
                    ?
                  </>
                )}
              </DialogDescription>
            </div>
          </div>
        </DialogHeader>

        {/* Warning Box */}
        <div className="rounded-lg border border-destructive/20 bg-destructive/5 p-3">
          <p className="text-sm text-slate-700">{warningMessage}</p>
        </div>

        <DialogFooter className="gap-2 sm:gap-0">
          <Button
            type="button"
            variant="outline"
            onClick={() => onOpenChange(false)}
            disabled={isDeleting}
          >
            Cancel
          </Button>
          <Button
            type="button"
            variant="destructive"
            onClick={handleConfirm}
            disabled={isDeleting}
          >
            {isDeleting ? "Deleting..." : "Delete"}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
