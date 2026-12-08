"use client"

import * as React from "react"
import type { Impurity } from "@/domains/impurities/types"
import type { CreateImpurityRequest } from "@/domains/impurities/api/impurities"
import { Input } from "@/shared/ui/input"
import { Label } from "@/shared/ui/label"
import { Textarea } from "@/shared/ui/textarea"
import { TagInput } from "@/shared/ui/tag-input"
import { useFormDialog } from "@/shared/hooks/use-form-dialog"
import { extractValidationErrors } from "@/shared/lib/form-utils"
import { DialogFormWrapper, FormFieldError } from "@/shared/components/dialog-form"

type ImpurityFormValues = CreateImpurityRequest

const EMPTY_FORM: ImpurityFormValues = {
  name: "",
  casNumbers: [],
  comment: "",
}

interface ImpurityFormDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  editingEntry: Impurity | null
  onSubmit: (data: CreateImpurityRequest) => Promise<void>
}

export function ImpurityFormDialog({
  open,
  onOpenChange,
  editingEntry,
  onSubmit,
}: ImpurityFormDialogProps) {
  const {
    formValues,
    formErrors,
    isSubmitting,
    isEdit,
    handleInputChange,
    setFormErrors,
    setIsSubmitting,
  } = useFormDialog<ImpurityFormValues>({
    defaultValues: EMPTY_FORM,
    editingEntry: editingEntry
      ? {
          name: editingEntry.name,
          casNumbers: editingEntry.casNumbers || [],
          comment: editingEntry.comment || "",
        }
      : null,
    open,
  })

  // CAS number validation (format: XXXXX-XX-X)
  const validateCasNumber = (cas: string): string | null => {
    const casPattern = /^\d{2,7}-\d{2}-\d$/
    if (!casPattern.test(cas)) {
      return "Invalid CAS format. Expected: XXXXX-XX-X"
    }
    return null
  }

  const handleSubmit = async () => {
    setIsSubmitting(true)
    try {
      // Pass form values directly - createEntry handles sanitization
      await onSubmit(formValues)
    } catch (error) {
      // Parse backend validation errors from RFC 9457 ProblemDetail
      const fieldErrors = extractValidationErrors(error)
      setFormErrors(fieldErrors as Partial<Record<keyof ImpurityFormValues, string>>)
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <DialogFormWrapper
      open={open}
      onOpenChange={onOpenChange}
      title={isEdit ? "Edit Impurity" : "New Impurity"}
      description={
        isEdit
          ? "Update the impurity entry details"
          : "Add a new impurity entry to the repository"
      }
      isSubmitting={isSubmitting}
      onSubmit={handleSubmit}
      onCancel={() => onOpenChange(false)}
      submitText={isEdit ? "Update" : "Create"}
    >
      {/* Name */}
      <div className="space-y-2">
        <Label htmlFor="name">
          Impurity Name <span className="text-destructive">*</span>
        </Label>
        <Input
          id="name"
          value={formValues.name}
          onChange={(e) => handleInputChange("name", e.target.value)}
          placeholder="ex: Lead, Mercury, Arsenic..."
          className={formErrors.name ? "border-destructive" : ""}
        />
        <FormFieldError error={formErrors.name} />
      </div>

      {/* CAS Numbers */}
      <div className="space-y-2">
        <Label htmlFor="casNumbers">CAS Numbers</Label>
        <TagInput
          value={formValues.casNumbers || []}
          onChange={(values) => handleInputChange("casNumbers", values)}
          placeholder="ex: 7439-92-1 (press Enter to add)"
          validate={validateCasNumber}
        />
        <p className="text-xs text-muted-foreground">
          Format: XXXXX-XX-X (e.g., 7439-92-1)
        </p>
        <FormFieldError error={formErrors.casNumbers} />
      </div>

      {/* Comment */}
      <div className="space-y-2">
        <Label htmlFor="comment">Comment</Label>
        <Textarea
          id="comment"
          value={formValues.comment || ""}
          onChange={(e) => handleInputChange("comment", e.target.value)}
          placeholder="Add notes or additional information..."
          className={`min-h-[80px] ${formErrors.comment ? "border-destructive" : ""}`}
        />
        <FormFieldError error={formErrors.comment} />
      </div>
    </DialogFormWrapper>
  )
}
