"use client"

import React, { useState } from "react"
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
import { toast } from "sonner"

interface AddClassificationDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  onAdd: (name: string) => Promise<void>
  isCreating?: boolean
}

export function AddClassificationDialog({
  open,
  onOpenChange,
  onAdd,
  isCreating = false,
}: AddClassificationDialogProps) {
  const [name, setName] = useState("")

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()

    if (!name.trim()) {
      toast.error("Classification name is required")
      return
    }

    try {
      await onAdd(name.trim())
      // Reset form
      setName("")
      onOpenChange(false)
    } catch (error) {
      // Error is handled by the hook's toast
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[425px]">
        <DialogHeader>
          <DialogTitle>Add New Classification</DialogTitle>
          <DialogDescription>
            Create a new classification category that can be assigned to substances
          </DialogDescription>
        </DialogHeader>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="classification-name">Classification Name *</Label>
            <Input
              id="classification-name"
              placeholder="e.g., Organic, Synthetic, Natural"
              value={name}
              onChange={(e) => setName(e.target.value)}
              disabled={isCreating}
              required
            />
            <p className="text-xs text-muted-foreground">1-200 characters</p>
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
              {isCreating ? "Creating..." : "Create Classification"}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  )
}
