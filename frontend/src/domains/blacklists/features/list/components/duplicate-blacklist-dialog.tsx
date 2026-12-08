"use client"

import * as React from "react"
import { Copy } from "lucide-react"
import { Button } from "@/shared/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { Input } from "@/shared/ui/input"
import { Label } from "@/shared/ui/label"
import type { BlacklistListItem } from "@/domains/blacklists/types"

interface DuplicateBlacklistDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  blacklist: BlacklistListItem | null
  onConfirm: (newName: string) => Promise<void>
}

/**
 * Dialog for duplicating an existing blacklist
 *
 * Asks user for a new name for the duplicated blacklist.
 * The duplicate will include all rules from the original.
 */
export function DuplicateBlacklistDialog({
  open,
  onOpenChange,
  blacklist,
  onConfirm,
}: DuplicateBlacklistDialogProps) {
  const [newName, setNewName] = React.useState("")
  const [error, setError] = React.useState("")
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  // Reset form when dialog opens/closes or blacklist changes
  React.useEffect(() => {
    if (open && blacklist) {
      setNewName(`${blacklist.name} (Copy)`)
      setError("")
    }
  }, [open, blacklist])

  const handleConfirm = async () => {
    if (!newName.trim()) {
      setError("Name is required")
      return
    }

    setIsSubmitting(true)
    try {
      await onConfirm(newName.trim())
      setNewName("")
      setError("")
      onOpenChange(false)
    } catch (err) {
      console.error("Error duplicating blacklist:", err)
      setError("Failed to duplicate blacklist")
    } finally {
      setIsSubmitting(false)
    }
  }

  if (!blacklist) return null

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-md">
        <DialogHeader>
          <div className="flex items-start gap-4">
            {/* Duplicate Icon */}
            <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-full bg-blue-100">
              <Copy className="h-6 w-6 text-blue-600" aria-hidden="true" />
            </div>

            <div className="flex-1 space-y-1">
              <DialogTitle>Duplicate Blacklist</DialogTitle>
              <DialogDescription className="text-left">
                Create a copy of{" "}
                <span className="font-semibold text-slate-900">
                  {blacklist.name}
                </span>{" "}
                with all its rules ({blacklist.rulesCount} rules).
              </DialogDescription>
            </div>
          </div>
        </DialogHeader>

        <div className="space-y-4 py-4">
          <div className="space-y-2">
            <Label htmlFor="duplicate-name">
              New Name <span className="text-destructive">*</span>
            </Label>
            <Input
              id="duplicate-name"
              value={newName}
              onChange={(e) => {
                setNewName(e.target.value)
                if (error) setError("")
              }}
              placeholder="Enter a name for the duplicate..."
              className={error ? "border-destructive" : ""}
              autoFocus
            />
            {error && <p className="text-xs text-destructive">{error}</p>}
          </div>
        </div>

        <DialogFooter className="gap-2 sm:gap-0">
          <Button
            type="button"
            variant="outline"
            onClick={() => onOpenChange(false)}
            disabled={isSubmitting}
          >
            Cancel
          </Button>
          <Button onClick={handleConfirm} disabled={isSubmitting}>
            {isSubmitting ? "Duplicating..." : "Duplicate"}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
