"use client"

import * as React from "react"
import type { FormulationResponse, CreateFormulationRequest } from "@/domains/formulation/types"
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

type FormulationFormValues = CreateFormulationRequest

const EMPTY_FORM: FormulationFormValues = {
  name: "",
  description: "",
}

interface AddEditFormulationDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  editingEntry: FormulationResponse | null
  onSubmit: (data: CreateFormulationRequest) => Promise<void>
}

export function AddEditFormulationDialog({
  open,
  onOpenChange,
  editingEntry,
  onSubmit,
}: AddEditFormulationDialogProps) {
  const [formValues, setFormValues] = React.useState<FormulationFormValues>(EMPTY_FORM)
  const [formErrors, setFormErrors] = React.useState<
    Partial<Record<keyof FormulationFormValues, string>>
  >({})
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  const mode = editingEntry ? "edit" : "add"

  // Reset form when dialog opens/closes or editing entry changes
  React.useEffect(() => {
    if (open) {
      if (editingEntry) {
        setFormValues({
          name: editingEntry.name,
          description: editingEntry.description || "",
        })
      } else {
        setFormValues(EMPTY_FORM)
      }
      setFormErrors({})
    }
  }, [open, editingEntry])

  const validateForm = (): boolean => {
    const errors: Partial<Record<keyof FormulationFormValues, string>> = {}

    if (!formValues.name.trim()) {
      errors.name = "Name is required"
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

  const handleInputChange = (field: keyof FormulationFormValues, value: string) => {
    setFormValues((prev) => ({ ...prev, [field]: value }))
    if (formErrors[field]) {
      setFormErrors((prev) => ({ ...prev, [field]: undefined }))
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-2xl">
        <DialogHeader>
          <DialogTitle>
            {mode === "edit" ? "Edit Formulation" : "New Formulation"}
          </DialogTitle>
          <DialogDescription>
            {mode === "edit"
              ? "Update the formulation details"
              : "Add a new formulation to the system"}
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-4 py-4">
          {/* Name */}
          <div className="space-y-2">
            <Label htmlFor="name">
              Name <span className="text-destructive">*</span>
            </Label>
            <Input
              id="name"
              value={formValues.name}
              onChange={(e) => handleInputChange("name", e.target.value)}
              placeholder="Enter name..."
              className={formErrors.name ? "border-destructive" : ""}
            />
            {formErrors.name && (
              <p className="text-xs text-destructive">{formErrors.name}</p>
            )}
          </div>

          {/* Description */}
          <div className="space-y-2">
            <Label htmlFor="description">Description</Label>
            <Textarea
              id="description"
              value={formValues.description || ""}
              onChange={(e) => handleInputChange("description", e.target.value)}
              placeholder="Add a description..."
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
