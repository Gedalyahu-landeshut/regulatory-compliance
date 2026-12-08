"use client"

import * as React from "react"
import { AlertTriangle } from "lucide-react"
import type { InciResponse } from "@/domains/inci/types"
import { Button } from "@/shared/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"

interface DeleteInciDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  entry: InciResponse | null
  onConfirm: () => Promise<void>
}

export function DeleteInciDialog({
  open,
  onOpenChange,
  entry,
  onConfirm,
}: DeleteInciDialogProps) {
  const [isDeleting, setIsDeleting] = React.useState(false)

  const handleConfirm = async () => {
    setIsDeleting(true)
    try {
      await onConfirm()
    } catch (error) {
      console.error("Error deleting entry:", error)
    } finally {
      setIsDeleting(false)
    }
  }

  if (!entry) return null

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-md">
        <DialogHeader>
          <div className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-full bg-destructive/10">
              <AlertTriangle className="h-5 w-5 text-destructive" aria-hidden />
            </div>
            <DialogTitle>Delete INCI</DialogTitle>
          </div>
          <DialogDescription className="pt-2">
            Are you sure you want to delete the INCI entry{" "}
            <span className="font-semibold text-slate-900">{entry.name}</span>?
          </DialogDescription>
        </DialogHeader>

        <div className="rounded-md border border-destructive/20 bg-destructive/5 p-3">
          <p className="text-sm text-slate-700">
            This action is irreversible. The entry will be permanently deleted from the repository.
          </p>
        </div>

        <DialogFooter>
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
