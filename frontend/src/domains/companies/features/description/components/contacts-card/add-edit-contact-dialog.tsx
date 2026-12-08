"use client"

import * as React from "react"
import type {
  SiteResponse,
  ContactResponse,
  CreateContactRequest,
  UpdateContactRequest,
} from "@/domains/companies/types"
import { CONTACT_TITLES } from "@/domains/companies/types"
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
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"

interface ContactFormValues {
  siteId: string
  title: string
  lastName: string
  firstName: string
  jobTitle: string
  phoneNumber: string
  email: string
}

const EMPTY_FORM: ContactFormValues = {
  siteId: "",
  title: "",
  lastName: "",
  firstName: "",
  jobTitle: "",
  phoneNumber: "",
  email: "",
}

const NO_TITLE = "__none__"

interface AddEditContactDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  editingContact: ContactResponse | null
  sites: SiteResponse[]
  onSubmit: (data: CreateContactRequest | UpdateContactRequest) => Promise<void>
}

export function AddEditContactDialog({
  open,
  onOpenChange,
  editingContact,
  sites,
  onSubmit,
}: AddEditContactDialogProps) {
  const [form, setForm] = React.useState<ContactFormValues>(EMPTY_FORM)
  const [errors, setErrors] = React.useState<
    Partial<Record<keyof ContactFormValues, string>>
  >({})
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  const mode = editingContact ? "edit" : "add"

  React.useEffect(() => {
    if (open) {
      if (editingContact) {
        setForm({
          siteId: editingContact.siteId,
          title: editingContact.title || "",
          lastName: editingContact.lastName,
          firstName: editingContact.firstName || "",
          jobTitle: editingContact.jobTitle || "",
          phoneNumber: editingContact.phoneNumber || "",
          email: editingContact.email || "",
        })
      } else {
        setForm({
          ...EMPTY_FORM,
          siteId: sites.length === 1 ? sites[0].id : "",
        })
      }
      setErrors({})
    }
  }, [open, editingContact, sites])

  const validate = (): boolean => {
    const e: Partial<Record<keyof ContactFormValues, string>> = {}
    if (!form.siteId) e.siteId = "Site is required"
    if (!form.lastName.trim()) e.lastName = "Last name is required"
    setErrors(e)
    return Object.keys(e).length === 0
  }

  const handleSubmit = async () => {
    if (!validate()) return
    setIsSubmitting(true)
    try {
      const data: CreateContactRequest = {
        siteId: form.siteId,
        title: form.title || undefined,
        lastName: form.lastName.trim(),
        firstName: form.firstName.trim() || undefined,
        jobTitle: form.jobTitle.trim() || undefined,
        phoneNumber: form.phoneNumber.trim() || undefined,
        email: form.email.trim() || undefined,
      }
      await onSubmit(data)
    } catch {
      // handled by parent
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleChange = (field: keyof ContactFormValues, value: string) => {
    setForm((prev) => ({ ...prev, [field]: value }))
    if (errors[field]) setErrors((prev) => ({ ...prev, [field]: undefined }))
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>
            {mode === "edit" ? "Edit Contact" : "New Contact"}
          </DialogTitle>
          <DialogDescription>
            {mode === "edit" ? "Update contact details" : "Add a new contact"}
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-4 py-4">
          {/* Site */}
          <div className="space-y-2">
            <Label>
              Site <span className="text-destructive">*</span>
            </Label>
            <Select
              value={form.siteId}
              onValueChange={(val) => handleChange("siteId", val)}
            >
              <SelectTrigger
                className={errors.siteId ? "border-destructive" : ""}
              >
                <SelectValue placeholder="Select a site" />
              </SelectTrigger>
              <SelectContent>
                {sites.map((s) => (
                  <SelectItem key={s.id} value={s.id}>
                    {s.siteName || s.city} — {s.country}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
            {errors.siteId && (
              <p className="text-xs text-destructive">{errors.siteId}</p>
            )}
          </div>

          {/* Title + Last Name */}
          <div className="grid grid-cols-3 gap-4">
            <div className="space-y-2">
              <Label>Title</Label>
              <Select
                value={form.title || NO_TITLE}
                onValueChange={(val) =>
                  handleChange("title", val === NO_TITLE ? "" : val)
                }
              >
                <SelectTrigger>
                  <SelectValue placeholder="Title" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value={NO_TITLE}>None</SelectItem>
                  {CONTACT_TITLES.map((t) => (
                    <SelectItem key={t} value={t}>
                      {t}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
            <div className="col-span-2 space-y-2">
              <Label htmlFor="contact-last-name">
                Last Name <span className="text-destructive">*</span>
              </Label>
              <Input
                id="contact-last-name"
                value={form.lastName}
                onChange={(e) => handleChange("lastName", e.target.value)}
                placeholder="Last name"
                className={errors.lastName ? "border-destructive" : ""}
              />
              {errors.lastName && (
                <p className="text-xs text-destructive">{errors.lastName}</p>
              )}
            </div>
          </div>

          {/* First Name */}
          <div className="space-y-2">
            <Label htmlFor="contact-first-name">First Name</Label>
            <Input
              id="contact-first-name"
              value={form.firstName}
              onChange={(e) => handleChange("firstName", e.target.value)}
              placeholder="First name"
            />
          </div>

          {/* Job Title */}
          <div className="space-y-2">
            <Label htmlFor="contact-job">Job Title</Label>
            <Input
              id="contact-job"
              value={form.jobTitle}
              onChange={(e) => handleChange("jobTitle", e.target.value)}
              placeholder="e.g. Sales Director"
            />
          </div>

          {/* Phone + Email */}
          <div className="grid grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="contact-phone">Phone</Label>
              <Input
                id="contact-phone"
                value={form.phoneNumber}
                onChange={(e) => handleChange("phoneNumber", e.target.value)}
                placeholder="+1 234 567 890"
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="contact-email">Email</Label>
              <Input
                id="contact-email"
                value={form.email}
                onChange={(e) => handleChange("email", e.target.value)}
                placeholder="name@example.com"
              />
            </div>
          </div>
        </div>

        <DialogFooter>
          <Button
            variant="outline"
            onClick={() => onOpenChange(false)}
            disabled={isSubmitting}
          >
            Cancel
          </Button>
          <Button onClick={handleSubmit} disabled={isSubmitting}>
            {isSubmitting ? "Saving..." : mode === "edit" ? "Update" : "Create"}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
