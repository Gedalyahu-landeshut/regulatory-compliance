"use client"

import React, { useState, useRef, useEffect } from "react"
import { Plus } from "lucide-react"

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
import { Badge } from "@/shared/ui/badge"
import { toast } from "sonner"

interface AddFunctionDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  onAdd: (name: string, type?: string) => Promise<void>
  isCreating?: boolean
  defaultType?: string
}

export function AddFunctionDialog({
  open,
  onOpenChange,
  onAdd,
  isCreating = false,
  defaultType,
}: AddFunctionDialogProps) {
  const [name, setName] = useState("")
  const [type, setType] = useState(defaultType || "")

  // Track previous open state to detect dialog opening (Pattern: Ref for transition detection)
  const prevOpenRef = useRef(open)

  // Reset form state when dialog opens (detect open transition)
  useEffect(() => {
    const wasOpen = prevOpenRef.current
    prevOpenRef.current = open

    // Only reset when transitioning from closed to open
    if (open && !wasOpen) {
      // eslint-disable-next-line react-hooks/set-state-in-effect -- Intentional: Resetting form state when dialog opens is a valid use case for syncing with external dialog state
      setName("")
      setType(defaultType || "")
    }
  }, [open, defaultType])

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()

    if (!name.trim()) {
      toast.error("Function name is required")
      return
    }

    try {
      await onAdd(name.trim(), type.trim() || undefined)
      // Reset form
      setName("")
      setType("")
      onOpenChange(false)
    } catch (error) {
      // Error is handled by the hook's toast
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[425px]">
        <DialogHeader>
          <DialogTitle>Add New Function</DialogTitle>
          <DialogDescription>
            Create a new substance function that can be assigned to substances
          </DialogDescription>
        </DialogHeader>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="function-name">Function Name *</Label>
            <Input
              id="function-name"
              placeholder="e.g., Emollient, Preservative, Fragrance"
              value={name}
              onChange={(e) => setName(e.target.value)}
              disabled={isCreating}
              required
            />
            <p className="text-xs text-muted-foreground">1-200 characters</p>
          </div>

          <div className="space-y-2">
            <Label htmlFor="function-type">Type</Label>
            {defaultType ? (
              <div className="flex items-center gap-2">
                <Badge variant="secondary">{defaultType}</Badge>
                <p className="text-xs text-muted-foreground">Pre-selected from category</p>
              </div>
            ) : (
              <>
                <Input
                  id="function-type"
                  placeholder="e.g., Protection, Conditioning, Hydration"
                  value={type}
                  onChange={(e) => setType(e.target.value)}
                  disabled={isCreating}
                />
                <p className="text-xs text-muted-foreground">0-50 characters (optional)</p>
              </>
            )}
          </div>

          <DialogFooter>
            <Button
              type="button"
              variant="outline"
              onClick={() => onOpenChange(false)}
              disabled={isCreating}
            >
              Cancel
            </Button>
            <Button type="submit" disabled={isCreating}>
              <Plus className="mr-2 h-4 w-4" />
              {isCreating ? "Creating..." : "Create Function"}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  )
}
