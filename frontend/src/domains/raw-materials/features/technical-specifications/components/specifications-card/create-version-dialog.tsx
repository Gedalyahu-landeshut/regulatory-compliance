"use client"

import { GitBranch } from "lucide-react"

import { Button } from "@/shared/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { Alert, AlertDescription } from "@/shared/ui/alert"

// ============================================================================
// Props
// ============================================================================

interface CreateVersionDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  currentVersionNumber: number
  onConfirm: () => void
}

// ============================================================================
// Component
// ============================================================================

export function CreateVersionDialog({
  open,
  onOpenChange,
  currentVersionNumber,
  onConfirm,
}: CreateVersionDialogProps) {
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-md">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <GitBranch className="h-5 w-5" />
            Create New Version
          </DialogTitle>
          <DialogDescription>
            A new version will be created by copying all current specification rows. The previous
            version becomes read-only.
          </DialogDescription>
        </DialogHeader>

        <Alert className="bg-slate-50 border-slate-200">
          <AlertDescription className="text-sm space-y-1">
            <div>
              <strong>Current version:</strong> V{currentVersionNumber}
            </div>
            <div>
              <strong>New version:</strong> V{currentVersionNumber + 1}
            </div>
          </AlertDescription>
        </Alert>

        <p className="text-sm text-slate-600">
          All {currentVersionNumber > 1 ? "current" : ""} specification rows will be copied to the
          new version. You can then modify it independently without affecting the history.
        </p>

        <DialogFooter>
          <Button variant="outline" onClick={() => onOpenChange(false)}>
            Cancel
          </Button>
          <Button onClick={onConfirm}>
            <GitBranch className="h-4 w-4 mr-2" />
            Create V{currentVersionNumber + 1}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
