"use client"

import * as React from "react"
import { Button } from "@/shared/ui/button"
import {
  Dialog,
  DialogContent,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { Input } from "@/shared/ui/input"
import { Label } from "@/shared/ui/label"
import type {
  BrandContact,
  CreateContactRequest,
} from "@/domains/formulation/features/brand/types"

interface FormValues {
  firstName: string
  lastName: string
  role: string
  email: string
  phone: string
}

const EMPTY: FormValues = {
  firstName: "",
  lastName: "",
  role: "",
  email: "",
  phone: "",
}

interface FormErrors {
  firstName?: string
  lastName?: string
  email?: string
}

interface AddEditContactDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  editingContact: BrandContact | null
  onSubmit: (data: CreateContactRequest) => Promise<void>
}

export function AddEditContactDialog({
  open,
  onOpenChange,
  editingContact,
  onSubmit,
}: AddEditContactDialogProps) {
  const [values, setValues] = React.useState<FormValues>(EMPTY)
  const [errors, setErrors] = React.useState<FormErrors>({})
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  const isEdit = editingContact !== null

  React.useEffect(() => {
    if (open) {
      if (editingContact) {
        setValues({
          firstName: editingContact.firstName,
          lastName: editingContact.lastName,
          role: editingContact.role ?? "",
          email: editingContact.email ?? "",
          phone: editingContact.phone ?? "",
        })
      } else {
        setValues(EMPTY)
      }
      setErrors({})
    }
  }, [open, editingContact])

  const validate = (): boolean => {
    const e: FormErrors = {}
    if (!values.firstName.trim()) e.firstName = "Required"
    if (!values.lastName.trim()) e.lastName = "Required"
    if (values.email.trim() && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(values.email)) {
      e.email = "Invalid email format"
    }
    setErrors(e)
    return Object.keys(e).length === 0
  }

  const handleSubmit = async () => {
    if (!validate()) return
    setIsSubmitting(true)
    try {
      await onSubmit({
        firstName: values.firstName.trim(),
        lastName: values.lastName.trim(),
        role: values.role.trim() || undefined,
        email: values.email.trim() || undefined,
        phone: values.phone.trim() || undefined,
      })
      onOpenChange(false)
    } catch {
      // error handled upstream
    } finally {
      setIsSubmitting(false)
    }
  }

  const field = (key: keyof FormValues) => ({
    value: values[key],
    onChange: (e: React.ChangeEvent<HTMLInputElement>) => {
      setValues((p) => ({ ...p, [key]: e.target.value }))
      if (errors[key as keyof FormErrors]) setErrors((p) => ({ ...p, [key]: undefined }))
    },
  })

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-md">
        <DialogHeader>
          <DialogTitle>{isEdit ? "Edit Contact" : "Add Contact"}</DialogTitle>
        </DialogHeader>

        <div className="space-y-3 py-2">
          <div className="grid grid-cols-2 gap-3">
            <div className="space-y-1">
              <Label className="text-xs">
                First name <span className="text-destructive">*</span>
              </Label>
              <Input {...field("firstName")} className={errors.firstName ? "border-destructive" : ""} />
              {errors.firstName && <p className="text-xs text-destructive">{errors.firstName}</p>}
            </div>
            <div className="space-y-1">
              <Label className="text-xs">
                Last name <span className="text-destructive">*</span>
              </Label>
              <Input {...field("lastName")} className={errors.lastName ? "border-destructive" : ""} />
              {errors.lastName && <p className="text-xs text-destructive">{errors.lastName}</p>}
            </div>
          </div>

          <div className="space-y-1">
            <Label className="text-xs">Role / Title</Label>
            <Input {...field("role")} placeholder="e.g. Marketing Manager" />
          </div>

          <div className="space-y-1">
            <Label className="text-xs">Email</Label>
            <Input
              {...field("email")}
              type="email"
              placeholder="contact@company.com"
              className={errors.email ? "border-destructive" : ""}
            />
            {errors.email && <p className="text-xs text-destructive">{errors.email}</p>}
          </div>

          <div className="space-y-1">
            <Label className="text-xs">Phone</Label>
            <Input {...field("phone")} placeholder="+33 1 00 00 00 00" />
          </div>
        </div>

        <DialogFooter>
          <Button variant="outline" onClick={() => onOpenChange(false)} disabled={isSubmitting}>
            Cancel
          </Button>
          <Button onClick={handleSubmit} disabled={isSubmitting}>
            {isSubmitting ? "Saving…" : isEdit ? "Update" : "Add Contact"}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
