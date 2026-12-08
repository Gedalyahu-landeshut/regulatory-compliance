"use client"

import * as React from "react"
import type { InciResponse, CreateInciRequest } from "@/domains/inci/types"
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
import { Textarea } from "@/shared/ui/textarea"

type InciFormValues = CreateInciRequest

const EMPTY_FORM: InciFormValues = {
  name: "",
  annexReference: "",
  usMonograph: "",
  euInventorySource: "",
  usInventorySource: "",
  comment: "",
}

interface AddEditInciDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  editingEntry: InciResponse | null
  onSubmit: (data: CreateInciRequest) => Promise<void>
}

export function AddEditInciDialog({
  open,
  onOpenChange,
  editingEntry,
  onSubmit,
}: AddEditInciDialogProps) {
  const [formValues, setFormValues] = React.useState<InciFormValues>(EMPTY_FORM)
  const [formErrors, setFormErrors] = React.useState<Partial<Record<keyof InciFormValues, string>>>(
    {}
  )
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  const mode = editingEntry ? "edit" : "add"

  // Reset form when dialog opens/closes or editing entry changes
  React.useEffect(() => {
    if (open) {
      if (editingEntry) {
        setFormValues({
          name: editingEntry.name,
          annexReference: editingEntry.annexReference || "",
          usMonograph: editingEntry.usMonograph || "",
          euInventorySource: editingEntry.euInventorySource || "",
          usInventorySource: editingEntry.usInventorySource || "",
          comment: editingEntry.comment || "",
        })
      } else {
        setFormValues(EMPTY_FORM)
      }
      setFormErrors({})
    }
  }, [open, editingEntry])

  const validateForm = (): boolean => {
    const errors: Partial<Record<keyof InciFormValues, string>> = {}

    if (!formValues.name.trim()) {
      errors.name = "INCI name is required"
    }

    setFormErrors(errors)
    return Object.keys(errors).length === 0
  }

  const handleSubmit = async () => {
    if (!validateForm()) return

    setIsSubmitting(true)
    try {
      await onSubmit(formValues)
      setFormValues(EMPTY_FORM)
      setFormErrors({})
    } catch (error) {
      console.error("Error submitting form:", error)
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleInputChange = (field: keyof InciFormValues, value: string) => {
    setFormValues((prev) => ({ ...prev, [field]: value }))
    // Clear error for this field when user starts typing
    if (formErrors[field]) {
      setFormErrors((prev) => ({ ...prev, [field]: undefined }))
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-2xl">
        <DialogHeader>
          <DialogTitle>
            {mode === "edit" ? "Edit INCI" : "New INCI"}
          </DialogTitle>
          <DialogDescription>
            {mode === "edit"
              ? "Update the INCI entry details"
              : "Add a new INCI entry to the repository"}
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-4 py-4">
          {/* Name */}
          <div className="space-y-2">
            <Label htmlFor="name">
              INCI Name <span className="text-destructive">*</span>
            </Label>
            <Input
              id="name"
              value={formValues.name}
              onChange={(e) => handleInputChange("name", e.target.value)}
              placeholder="ex: Aqua, Glycerin, Parfum..."
              className={formErrors.name ? "border-destructive" : ""}
            />
            {formErrors.name && (
              <p className="text-xs text-destructive">{formErrors.name}</p>
            )}
          </div>

          {/* Annex Reference & US Monograph */}
          <div className="grid gap-4 md:grid-cols-2">
            <div className="space-y-2">
              <Label htmlFor="annexReference">Annex Reference</Label>
              <Input
                id="annexReference"
                value={formValues.annexReference || ""}
                onChange={(e) => handleInputChange("annexReference", e.target.value)}
                placeholder="ex: Annexe II Entry 3"
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="usMonograph">US Monograph</Label>
              <Input
                id="usMonograph"
                value={formValues.usMonograph || ""}
                onChange={(e) => handleInputChange("usMonograph", e.target.value)}
                placeholder="ex: USP Monograph"
              />
            </div>
          </div>

          {/* EU & US Inventory Sources */}
          <div className="grid gap-4 md:grid-cols-2">
            <div className="space-y-2">
              <Label htmlFor="euInventorySource">
                EU Inventory Source
              </Label>
              <Input
                id="euInventorySource"
                value={formValues.euInventorySource || ""}
                onChange={(e) => handleInputChange("euInventorySource", e.target.value)}
                placeholder="ex: CosIng Database"
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="usInventorySource">
                US Inventory Source
              </Label>
              <Input
                id="usInventorySource"
                value={formValues.usInventorySource || ""}
                onChange={(e) => handleInputChange("usInventorySource", e.target.value)}
                placeholder="ex: PCPC Dictionary"
              />
            </div>
          </div>

          {/* Comment */}
          <div className="space-y-2">
            <Label htmlFor="comment">Comment</Label>
            <Textarea
              id="comment"
              value={formValues.comment || ""}
              onChange={(e) => handleInputChange("comment", e.target.value)}
              placeholder="Add notes or additional information..."
              className="min-h-[80px]"
            />
          </div>
        </div>

        <DialogFooter>
          <Button
            type="button"
            variant="outline"
            onClick={() => onOpenChange(false)}
            disabled={isSubmitting}
          >
            Cancel
          </Button>
          <Button type="button" onClick={handleSubmit} disabled={isSubmitting}>
            {isSubmitting ? "Saving..." : mode === "edit" ? "Update" : "Create"}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
